package com.financetracker.features.file.service;

import com.financetracker.config.FileStorageProperties;
import com.financetracker.features.file.model.*;
import com.financetracker.features.file.repository.FileUploadRepository;
import com.financetracker.features.user.model.User;
import com.financetracker.features.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.security.Principal;
import java.util.Comparator;
import java.util.Optional;
import java.util.UUID;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@RequiredArgsConstructor
public class FileService {

    private final FileUploadRepository fileUploadRepository;
    private final UserRepository userRepository;
    private final FileStorageProperties properties;

    private final Logger logger = LoggerFactory.getLogger(FileService.class);

    @Transactional
    public InitUploadResponse initUpload(@Valid InitUploadRequest request, Principal principal) {
        String username = principal.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "User not found"));

        String uploadId = UUID.randomUUID().toString();

        FileUpload upload = FileUpload.builder()
                .uploadId(uploadId)
                .filename(request.getFilename())
                .totalChunks(request.getTotalChunks())
                .totalSize(request.getTotalSize())
                .uploadedChunks(0)
                .completed(false)
                .storageType(StorageType.LOCAL)
                .user(user)
                .build();

        fileUploadRepository.save(upload);

        // create temp directory for chunks
        Path chunksDir = Paths.get(properties.getTempDir(), uploadId, "chunks");
        try {
            Files.createDirectories(chunksDir);
            logger.info("Initialized upload {} for user {}. Chunks dir: {}", uploadId, username, chunksDir.toAbsolutePath());
        } catch (IOException e) {
            logger.error("Failed to create chunks dir for upload {}: {}", uploadId, e.getMessage(), e);
            throw new RuntimeException("Unable to initialize upload");
        }

        return InitUploadResponse.builder()
                .uploadId(uploadId)
                .chunkSize(properties.getChunkSize())
                .build();
    }

    /**
     * Delete an upload and its stored file. Validates ownership
     * and performs soft-delete of the FileUpload entity.
     */
    @Transactional
    public void deleteUpload(String uploadId, Principal principal) {
        FileUpload upload = fileUploadRepository.findByUploadId(uploadId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Upload session not found"));

        String username = principal.getName();
        if (!upload.getUser().getUsername().equals(username)) {
            throw new ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN, "Not permitted to delete this upload");
        }

        // delete physical storage file if present and local
        if (upload.getStorageType() == StorageType.LOCAL && upload.getStoragePath() != null) {
            Path path = Paths.get(upload.getStoragePath());
            try {
                Files.deleteIfExists(path);
                logger.info("Deleted stored file for upload {}: {}", uploadId, path.toAbsolutePath());
            } catch (IOException e) {
                logger.warn("Failed to delete stored file for upload {}: {}", uploadId, e.getMessage());
            }
        }

        // soft-delete the upload entity
        fileUploadRepository.delete(upload);
        logger.info("FileUpload record soft-deleted: {}", uploadId);
    }

    @Transactional
    public UploadChunkResponse uploadChunk(String uploadId, Integer chunkIndex, MultipartFile chunk, Principal principal) throws IOException {
        FileUpload upload = fileUploadRepository.findByUploadId(uploadId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Upload session not found"));

        String username = principal.getName();
        if (!upload.getUser().getUsername().equals(username)) {
            // use java.nio.file.AccessDeniedException handler from ErrorController
            throw new java.nio.file.AccessDeniedException("Not permitted to modify this upload");
        }

        if (upload.isCompleted()) {
            logger.warn("Attempt to upload chunk to already completed upload {} by {}", uploadId, username);
            throw new IllegalArgumentException("Upload already completed");
        }

        Path chunksDir = Paths.get(properties.getTempDir(), uploadId, "chunks");
        if (!Files.exists(chunksDir)) {
            Files.createDirectories(chunksDir);
        }

        Path chunkPath = chunksDir.resolve(String.format("chunk_%05d.part", chunkIndex));

        // Write chunk to temp file
        try (InputStream is = chunk.getInputStream();
             BufferedOutputStream os = new BufferedOutputStream(Files.newOutputStream(chunkPath, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING))) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = is.read(buffer)) != -1) {
                os.write(buffer, 0, read);
            }
        } catch (IOException e) {
            logger.error("Failed to save chunk {} for upload {}: {}", chunkIndex, uploadId, e.getMessage(), e);
            throw e;
        }

        // update uploadedChunks count if this chunk is new
        // simple strategy: count files in chunk dir
        try {
            long uploaded = Files.list(chunksDir).count();
            upload.setUploadedChunks((int) uploaded);
            fileUploadRepository.save(upload);
            logger.info("Received chunk {} for upload {} (uploaded {}/{})", chunkIndex, uploadId, uploaded, upload.getTotalChunks());
        } catch (IOException e) {
            logger.error("Failed to update uploaded chunks count for {}: {}", uploadId, e.getMessage(), e);
        }

        boolean completed = upload.getUploadedChunks() != null && upload.getUploadedChunks().equals(upload.getTotalChunks());
        if (completed) {
            assembleChunks(upload);
            upload.setCompleted(true);
            fileUploadRepository.save(upload);
            logger.info("Upload {} completed and assembled", uploadId);
        }

        return UploadChunkResponse.builder()
                .uploadedChunks(upload.getUploadedChunks())
                .completed(completed)
                .storagePath(upload.getStoragePath())
                .build();
    }

    private void assembleChunks(FileUpload upload) {
        Path chunksDir = Paths.get(properties.getTempDir(), upload.getUploadId(), "chunks");
        Path storageDir = Paths.get(properties.getStorageDir());
        try {
            Files.createDirectories(storageDir);
        } catch (IOException e) {
            logger.error("Failed to create storage dir {}: {}", storageDir, e.getMessage(), e);
            throw new RuntimeException("Unable to finalize upload");
        }

        String safeFilename = upload.getUploadId() + "_" + upload.getFilename().replaceAll("[^a-zA-Z0-9._-]", "_");
        Path finalPath = storageDir.resolve(safeFilename);

        try (BufferedOutputStream os = new BufferedOutputStream(Files.newOutputStream(finalPath, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING))) {
            // list chunk files in order
            Files.list(chunksDir)
                    .sorted(Comparator.comparing(Path::getFileName))
                    .forEach(p -> {
                        try (InputStream is = Files.newInputStream(p, StandardOpenOption.READ)) {
                            byte[] buffer = new byte[8192];
                            int r;
                            while ((r = is.read(buffer)) != -1) {
                                os.write(buffer, 0, r);
                            }
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    });
        } catch (RuntimeException | IOException e) {
            logger.error("Failed to assemble chunks for upload {}: {}", upload.getUploadId(), e.getMessage(), e);
            throw new RuntimeException("Failed to assemble upload");
        }

        // cleanup chunk dir
        try {
            // delete chunk files and parent
            Files.walk(chunksDir.getParent())
                    .sorted(Comparator.reverseOrder())
                    .forEach(p -> {
                        try {
                            Files.deleteIfExists(p);
                        } catch (IOException ignored) {
                        }
                    });
        } catch (IOException e) {
            logger.warn("Failed to fully cleanup temp files for upload {}: {}", upload.getUploadId(), e.getMessage());
        }

        upload.setStoragePath(finalPath.toAbsolutePath().toString());
    }

    public Optional<FileUpload> findByUploadId(String uploadId) {
        return fileUploadRepository.findByUploadId(uploadId);
    }

    /**
     * Return upload status for client checks. Validates ownership.
     */
    public UploadChunkResponse getUploadStatus(String uploadId, Principal principal) {
        FileUpload upload = fileUploadRepository.findByUploadId(uploadId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Upload session not found"));

        String username = principal.getName();
        if (!upload.getUser().getUsername().equals(username)) {
            throw new ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN, "Not permitted to access this upload");
        }

        return UploadChunkResponse.builder()
                .uploadedChunks(upload.getUploadedChunks())
                .completed(upload.isCompleted())
                .storagePath(upload.getStoragePath())
                .build();
    }

    /**
     * Returns a Path to the assembled file for download. Validates ownership and completion state.
     */
    public Path getFilePathForDownload(String uploadId, Principal principal) {
        FileUpload upload = fileUploadRepository.findByUploadId(uploadId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Upload session not found"));

        String username = principal.getName();
        if (!upload.getUser().getUsername().equals(username)) {
            throw new ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN, "Not permitted to download this file");
        }

        if (!upload.isCompleted() || upload.getStoragePath() == null) {
            throw new ResponseStatusException(NOT_FOUND, "File not available for download");
        }

        Path path = Paths.get(upload.getStoragePath());
        if (!Files.exists(path)) {
            throw new ResponseStatusException(NOT_FOUND, "Stored file not found");
        }
        return path;
    }

    /**
     * Return the Path for previewing an image. Validates ownership and that the stored file is an image.
     */
    public Path getImagePathForPreview(String uploadId, Principal principal) {
        FileUpload upload = fileUploadRepository.findByUploadId(uploadId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Upload session not found"));

        if (principal == null) {
            throw new ResponseStatusException(org.springframework.http.HttpStatus.UNAUTHORIZED, "Authentication required to preview this file");
        }

        String username = principal.getName();
        if (!upload.getUser().getUsername().equals(username)) {
            throw new ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN, "Not permitted to preview this file");
        }

        if (!upload.isCompleted() || upload.getStoragePath() == null) {
            throw new ResponseStatusException(NOT_FOUND, "File not available for preview");
        }

        Path path = Paths.get(upload.getStoragePath());
        if (!Files.exists(path)) {
            throw new ResponseStatusException(NOT_FOUND, "Stored file not found");
        }

        try {
            String contentType = Files.probeContentType(path);
            if (contentType == null || !contentType.startsWith("image/")) {
                throw new ResponseStatusException(org.springframework.http.HttpStatus.UNSUPPORTED_MEDIA_TYPE, "File is not an image");
            }
        } catch (IOException e) {
            logger.error("Failed to determine content type for {}: {}", path, e.getMessage());
            throw new ResponseStatusException(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR, "Unable to determine file type");
        }

        return path;
    }

    public FileUploadResponse get(String uploadId, Principal principal) {
        FileUpload upload = fileUploadRepository.findByUploadId(uploadId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Upload session not found"));

        String username = principal.getName();
        if (!upload.getUser().getUsername().equals(username)) {
            throw new ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN, "Not permitted to access this upload");
        }

        return FileUploadResponse.builder()
                .uploadId(upload.getUploadId())
                .filename(upload.getFilename())
                .totalSize(upload.getTotalSize())
                .totalChunks(upload.getTotalChunks())
                .uploadedChunks(upload.getUploadedChunks())
                .completed(upload.isCompleted())
                .storageType(upload.getStorageType())
                .build();
    }
}
