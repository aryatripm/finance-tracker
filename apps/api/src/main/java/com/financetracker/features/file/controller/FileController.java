package com.financetracker.features.file.controller;

import com.financetracker.features.file.model.FileUploadResponse;
import com.financetracker.features.file.model.InitUploadRequest;
import com.financetracker.features.file.model.InitUploadResponse;
import com.financetracker.features.file.model.UploadChunkResponse;
import com.financetracker.features.file.service.FileService;
import com.financetracker.features.module.model.ModuleResponse;
import com.financetracker.util.WebResponse;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.Resource;
import org.springframework.core.io.PathResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import java.nio.file.Files;
import java.security.Principal;

@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;
    private final Logger logger = LoggerFactory.getLogger(FileController.class);

    @PreAuthorize("isAuthenticated()")
    @PostMapping(path = "/init", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Initialize chunked upload")
    public WebResponse<InitUploadResponse> initUpload(@Valid @RequestBody InitUploadRequest request, Principal user) {
        InitUploadResponse response = fileService.initUpload(request, user);
        logger.info("Upload initialized: {} by {}", response.getUploadId(), user.getName());
        return WebResponse.<InitUploadResponse>builder().data(response).build();
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping(path = "/{uploadId}/chunk", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Upload a chunk for an existing upload")
    public WebResponse<UploadChunkResponse> uploadChunk(@PathVariable String uploadId,
                                                        @RequestParam("index") Integer index,
                                                        @RequestPart("file") MultipartFile file,
                                                        Principal user) throws Exception {
        UploadChunkResponse response = fileService.uploadChunk(uploadId, index, file, user);
        return WebResponse.<UploadChunkResponse>builder().data(response).build();
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping(path = "/{uploadId}/status", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Get status of an upload by uploadId")
    public WebResponse<UploadChunkResponse> getUploadStatus(@PathVariable String uploadId, Principal user) throws Exception {
        UploadChunkResponse status = fileService.getUploadStatus(uploadId, user);
        logger.info("Upload status requested for {} by {}: {}/{} completed={}", uploadId, user.getName(), status.getUploadedChunks(), "-", status.isCompleted());
        return WebResponse.<UploadChunkResponse>builder().data(status).build();
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping(path = "/download/{uploadId}")
    @CrossOrigin(exposedHeaders = {"Content-Disposition"})
    @Operation(summary = "Download assembled file for a completed upload")
    public ResponseEntity<Resource> downloadFile(@PathVariable String uploadId, Principal user) throws Exception {
        java.nio.file.Path path = fileService.getFilePathForDownload(uploadId, user);
        Resource resource = new PathResource(path);

        String filename = path.getFileName().toString();
        logger.info("File download requested for upload {} by {} -> {}", uploadId, user.getName(), filename);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .header(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS, "Content-Disposition")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }

    @PreAuthorize("permitAll()")
    @GetMapping(path = "/preview/{uploadId}")
    @Operation(summary = "Preview assembled image for a completed upload (inline)")
    public ResponseEntity<Resource> previewImage(@PathVariable String uploadId, Principal user) throws Exception {
        java.nio.file.Path path = fileService.getImagePathForPreview(uploadId, user);
        Resource resource = new PathResource(path);

        String filename = path.getFileName().toString();
        logger.info("Image preview requested for upload {} by {} -> {}", uploadId, user != null ? user.getName() : "anonymous", filename);

        String contentType = Files.probeContentType(path);
        MediaType mediaType = contentType != null ? MediaType.parseMediaType(contentType) : MediaType.IMAGE_PNG;

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .contentType(mediaType)
                .body(resource);
    }

    @PreAuthorize("isAuthenticated()")
    @DeleteMapping(path = "/{uploadId}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Delete an uploaded file by uploadId")
    public WebResponse<String> deleteUpload(@PathVariable String uploadId, Principal user) throws Exception {
        fileService.deleteUpload(uploadId, user);
        logger.info("Upload {} deleted by {}", uploadId, user.getName());
        return WebResponse.<String>builder().data("Deleted").build();
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping(path = "/{uploadId}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Get metadata of an upload by uploadId")
    public WebResponse<FileUploadResponse> get(@PathVariable String uploadId, Principal user) {
        FileUploadResponse response = fileService.get(uploadId, user);
        return WebResponse.<FileUploadResponse>builder().data(response).build();
    }

}
