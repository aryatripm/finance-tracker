package com.financetracker.features.r2.service;

import com.financetracker.config.R2Properties;
import com.financetracker.features.file.model.FileUpload;
import com.financetracker.features.file.model.FileUploadResponse;
import com.financetracker.features.file.model.StorageType;
import com.financetracker.features.file.repository.FileUploadRepository;
import com.financetracker.features.r2.model.*;
import com.financetracker.features.user.model.User;
import com.financetracker.features.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedUploadPartRequest;
import software.amazon.awssdk.services.s3.presigner.model.UploadPartPresignRequest;

import java.security.Principal;
import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.FORBIDDEN;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@RequiredArgsConstructor
public class R2Service {

    private final S3Client s3Client;
    private final S3Presigner s3Presigner;
    private final R2Properties r2Properties;
    private final FileUploadRepository fileUploadRepository;
    private final UserRepository userRepository;

    private final Logger logger = LoggerFactory.getLogger(R2Service.class);

    private static final long DEFAULT_MIN_CHUNK_SIZE = 5 * 1024 * 1024L; // 5MB S3 part min

    @Transactional
    public InitMultipartResponse initMultipartUpload(@Valid InitMultipartRequest request, Principal principal) {
        String username = principal.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "User not found"));

        if (request.getTotalSize() != null && request.getTotalSize() > r2Properties.getMaxFileSize()) {
            throw new ResponseStatusException(BAD_REQUEST,
                    String.format("File size (%d bytes) exceeds maximum allowed size (%d bytes)",
                            request.getTotalSize(), r2Properties.getMaxFileSize()));
        }

        String uploadId = UUID.randomUUID().toString();
        String safeFilename = request.getFilename().replaceAll("[^a-zA-Z0-9._-]", "_");
        String objectKey = String.format("uploads/%s/%s/%s", user.getId(), uploadId, safeFilename);

        String contentType = request.getContentType();
        if (contentType == null || contentType.isBlank()) {
            contentType = "application/octet-stream";
        }

        logger.info("Initiating R2 multipart upload for user {} (uploadId: {}, key: {})", username, uploadId, objectKey);

        String r2UploadId;
        try {
            CreateMultipartUploadRequest createRequest = CreateMultipartUploadRequest.builder()
                    .bucket(r2Properties.getBucketName())
                    .key(objectKey)
                    .contentType(contentType)
                    .build();

            CreateMultipartUploadResponse createResponse = s3Client.createMultipartUpload(createRequest);
            r2UploadId = createResponse.uploadId();
        } catch (Exception e) {
            logger.error("Failed to initiate R2 multipart upload for key {}: {}", objectKey, e.getMessage(), e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to initiate R2 multipart upload: " + e.getMessage());
        }

        FileUpload fileUpload = FileUpload.builder()
                .uploadId(uploadId)
                .filename(request.getFilename())
                .totalChunks(request.getTotalChunks())
                .totalSize(request.getTotalSize())
                .uploadedChunks(0)
                .completed(false)
                .storagePath(objectKey)
                .storageType(StorageType.R2)
                .r2UploadId(r2UploadId)
                .user(user)
                .build();

        fileUploadRepository.save(fileUpload);

        return InitMultipartResponse.builder()
                .uploadId(uploadId)
                .r2UploadId(r2UploadId)
                .key(objectKey)
                .chunkSize(DEFAULT_MIN_CHUNK_SIZE)
                .build();
    }

    public PresignPartResponse presignPart(String uploadId, Integer partNumber, Principal principal) {
        FileUpload upload = fileUploadRepository.findByUploadId(uploadId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Upload session not found"));

        validateOwnership(upload, principal);

        if (upload.isCompleted()) {
            throw new ResponseStatusException(BAD_REQUEST, "Upload already completed");
        }

        if (partNumber == null || partNumber < 1 || partNumber > 10000) {
            throw new ResponseStatusException(BAD_REQUEST, "Part number must be between 1 and 10000");
        }

        try {
            UploadPartRequest uploadPartRequest = UploadPartRequest.builder()
                    .bucket(r2Properties.getBucketName())
                    .key(upload.getStoragePath())
                    .uploadId(upload.getR2UploadId())
                    .partNumber(partNumber)
                    .build();

            UploadPartPresignRequest presignRequest = UploadPartPresignRequest.builder()
                    .signatureDuration(Duration.ofMinutes(r2Properties.getPresignedExpiryMinutes()))
                    .uploadPartRequest(uploadPartRequest)
                    .build();

            PresignedUploadPartRequest presigned = s3Presigner.presignUploadPart(presignRequest);

            return PresignPartResponse.builder()
                    .uploadId(uploadId)
                    .partNumber(partNumber)
                    .presignedUrl(presigned.url().toString())
                    .expiresAt(presigned.expiration())
                    .build();
        } catch (Exception e) {
            logger.error("Failed to generate presigned part URL for upload {} part {}: {}", uploadId, partNumber, e.getMessage(), e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to generate presigned URL: " + e.getMessage());
        }
    }

    @Transactional
    public CompleteMultipartResponse completeMultipartUpload(String uploadId, @Valid CompleteMultipartRequest request, Principal principal) {
        FileUpload upload = fileUploadRepository.findByUploadId(uploadId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Upload session not found"));

        validateOwnership(upload, principal);

        if (upload.isCompleted()) {
            throw new ResponseStatusException(BAD_REQUEST, "Upload already completed");
        }

        List<CompletedPart> completedParts = request.getParts().stream()
                .sorted(Comparator.comparing(PartETagDto::getPartNumber))
                .map(p -> CompletedPart.builder()
                        .partNumber(p.getPartNumber())
                        .eTag(p.getEtag())
                        .build())
                .toList();

        try {
            CompletedMultipartUpload completedMultipartUpload = CompletedMultipartUpload.builder()
                    .parts(completedParts)
                    .build();

            CompleteMultipartUploadRequest completeRequest = CompleteMultipartUploadRequest.builder()
                    .bucket(r2Properties.getBucketName())
                    .key(upload.getStoragePath())
                    .uploadId(upload.getR2UploadId())
                    .multipartUpload(completedMultipartUpload)
                    .build();

            s3Client.completeMultipartUpload(completeRequest);
            logger.info("Successfully completed R2 multipart upload for uploadId {}", uploadId);
        } catch (Exception e) {
            logger.error("Failed to complete R2 multipart upload for {}: {}", uploadId, e.getMessage(), e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to complete R2 multipart upload: " + e.getMessage());
        }

        upload.setCompleted(true);
        upload.setUploadedChunks(completedParts.size());
        fileUploadRepository.save(upload);

        String publicUrl = getPublicUrl(upload.getStoragePath());

        return CompleteMultipartResponse.builder()
                .uploadId(upload.getUploadId())
                .filename(upload.getFilename())
                .storagePath(upload.getStoragePath())
                .publicUrl(publicUrl)
                .completed(true)
                .build();
    }

    @Transactional
    public void abortMultipartUpload(String uploadId, Principal principal) {
        FileUpload upload = fileUploadRepository.findByUploadId(uploadId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Upload session not found"));

        validateOwnership(upload, principal);

        if (!upload.isCompleted() && upload.getR2UploadId() != null) {
            try {
                AbortMultipartUploadRequest abortRequest = AbortMultipartUploadRequest.builder()
                        .bucket(r2Properties.getBucketName())
                        .key(upload.getStoragePath())
                        .uploadId(upload.getR2UploadId())
                        .build();

                s3Client.abortMultipartUpload(abortRequest);
                logger.info("Aborted R2 multipart upload {}", uploadId);
            } catch (Exception e) {
                logger.warn("Failed to abort R2 multipart upload {}: {}", uploadId, e.getMessage());
            }
        }

        fileUploadRepository.delete(upload);
    }

    @Transactional
    public void deleteUpload(String uploadId, Principal principal) {
        FileUpload upload = fileUploadRepository.findByUploadId(uploadId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Upload session not found"));

        validateOwnership(upload, principal);

        if (upload.getStorageType() == StorageType.R2 && upload.getStoragePath() != null) {
            try {
                if (upload.isCompleted()) {
                    DeleteObjectRequest deleteRequest = DeleteObjectRequest.builder()
                            .bucket(r2Properties.getBucketName())
                            .key(upload.getStoragePath())
                            .build();
                    s3Client.deleteObject(deleteRequest);
                    logger.info("Deleted R2 object {} for upload {}", upload.getStoragePath(), uploadId);
                } else if (upload.getR2UploadId() != null) {
                    AbortMultipartUploadRequest abortRequest = AbortMultipartUploadRequest.builder()
                            .bucket(r2Properties.getBucketName())
                            .key(upload.getStoragePath())
                            .uploadId(upload.getR2UploadId())
                            .build();
                    s3Client.abortMultipartUpload(abortRequest);
                    logger.info("Aborted incomplete R2 multipart upload {}", uploadId);
                }
            } catch (Exception e) {
                logger.warn("Failed to delete R2 object for upload {}: {}", uploadId, e.getMessage());
            }
        }

        fileUploadRepository.delete(upload);
        logger.info("FileUpload record soft-deleted: {}", uploadId);
    }

    public FileUploadResponse get(String uploadId, Principal principal) {
        FileUpload upload = fileUploadRepository.findByUploadId(uploadId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Upload session not found"));

        validateOwnership(upload, principal);

        String url = upload.getStorageType() == StorageType.R2 ? getPublicUrl(upload.getStoragePath()) : null;

        return FileUploadResponse.builder()
                .uploadId(upload.getUploadId())
                .filename(upload.getFilename())
                .totalSize(upload.getTotalSize())
                .totalChunks(upload.getTotalChunks())
                .uploadedChunks(upload.getUploadedChunks())
                .completed(upload.isCompleted())
                .storageType(upload.getStorageType())
                .url(url)
                .build();
    }

    public String getPublicUrl(String storagePath) {
        if (storagePath == null || storagePath.isBlank()) {
            return null;
        }

        String base = r2Properties.getPublicUrl();
        if (base == null || base.isBlank()) {
            // fallback: if publicUrl not set, construct endpoint URL if present
            base = r2Properties.getEndpoint();
            if (base != null && !base.isBlank()) {
                return String.format("%s/%s/%s", trimSlash(base), r2Properties.getBucketName(), storagePath);
            }
            return storagePath;
        }

        return String.format("%s/%s", trimSlash(base), storagePath.startsWith("/") ? storagePath.substring(1) : storagePath);
    }

    public String getPublicPreviewUrl(String uploadId) {
        FileUpload upload = fileUploadRepository.findByUploadId(uploadId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Upload session not found"));

        if (!upload.isCompleted() || upload.getStoragePath() == null) {
            throw new ResponseStatusException(NOT_FOUND, "File not available for preview");
        }

        return getPublicUrl(upload.getStoragePath());
    }

    public String generatePresignedDownloadUrl(String uploadId, Principal principal) {
        FileUpload upload = fileUploadRepository.findByUploadId(uploadId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Upload session not found"));

        validateOwnership(upload, principal);

        if (!upload.isCompleted()) {
            throw new ResponseStatusException(BAD_REQUEST, "File is not completed yet");
        }

        try {
            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                    .bucket(r2Properties.getBucketName())
                    .key(upload.getStoragePath())
                    .responseContentDisposition("attachment; filename=\"" + upload.getFilename() + "\"")
                    .build();

            GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                    .signatureDuration(Duration.ofMinutes(r2Properties.getPresignedExpiryMinutes()))
                    .getObjectRequest(getObjectRequest)
                    .build();

            PresignedGetObjectRequest presigned = s3Presigner.presignGetObject(presignRequest);
            return presigned.url().toString();
        } catch (Exception e) {
            logger.error("Failed to generate presigned download URL for {}: {}", uploadId, e.getMessage(), e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to generate download URL: " + e.getMessage());
        }
    }

    private void validateOwnership(FileUpload upload, Principal principal) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required");
        }
        String username = principal.getName();
        if (upload.getUser() == null || !upload.getUser().getUsername().equals(username)) {
            throw new ResponseStatusException(FORBIDDEN, "Not permitted to access this upload");
        }
    }

    private String trimSlash(String str) {
        if (str.endsWith("/")) {
            return str.substring(0, str.length() - 1);
        }
        return str;
    }
}
