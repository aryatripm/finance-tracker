package com.financetracker.features.r2.controller;

import com.financetracker.features.file.model.FileUploadResponse;
import com.financetracker.features.r2.model.*;
import com.financetracker.features.r2.service.R2Service;
import com.financetracker.util.WebResponse;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.security.Principal;

@RestController
@RequestMapping("/api/v1/r2")
@RequiredArgsConstructor
public class R2Controller {

    private final R2Service r2Service;
    private final Logger logger = LoggerFactory.getLogger(R2Controller.class);

    @PreAuthorize("isAuthenticated()")
    @PostMapping(path = "/init-multipart", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Initialize R2 multipart upload")
    public WebResponse<InitMultipartResponse> initMultipartUpload(@Valid @RequestBody InitMultipartRequest request, Principal user) {
        InitMultipartResponse response = r2Service.initMultipartUpload(request, user);
        logger.info("R2 multipart upload initialized: {} by {}", response.getUploadId(), user.getName());
        return WebResponse.<InitMultipartResponse>builder().data(response).build();
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping(path = "/{uploadId}/presign-part", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Get presigned URL for an R2 multipart upload part")
    public WebResponse<PresignPartResponse> presignPart(@PathVariable String uploadId,
                                                        @Valid @RequestBody PresignPartRequest request,
                                                        Principal user) {
        PresignPartResponse response = r2Service.presignPart(uploadId, request.getPartNumber(), user);
        return WebResponse.<PresignPartResponse>builder().data(response).build();
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping(path = "/{uploadId}/complete", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Complete R2 multipart upload")
    public WebResponse<CompleteMultipartResponse> completeMultipartUpload(@PathVariable String uploadId,
                                                                         @Valid @RequestBody CompleteMultipartRequest request,
                                                                         Principal user) {
        CompleteMultipartResponse response = r2Service.completeMultipartUpload(uploadId, request, user);
        logger.info("R2 multipart upload completed: {} by {}", uploadId, user.getName());
        return WebResponse.<CompleteMultipartResponse>builder().data(response).build();
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping(path = "/{uploadId}/abort", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Abort an in-progress R2 multipart upload")
    public WebResponse<String> abortMultipartUpload(@PathVariable String uploadId, Principal user) {
        r2Service.abortMultipartUpload(uploadId, user);
        logger.info("R2 multipart upload aborted: {} by {}", uploadId, user.getName());
        return WebResponse.<String>builder().data("Aborted").build();
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping(path = "/{uploadId}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Get metadata of an R2 upload")
    public WebResponse<FileUploadResponse> get(@PathVariable String uploadId, Principal user) {
        FileUploadResponse response = r2Service.get(uploadId, user);
        return WebResponse.<FileUploadResponse>builder().data(response).build();
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping(path = "/{uploadId}/download-url", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Get presigned download URL for an R2 object")
    public WebResponse<String> getDownloadUrl(@PathVariable String uploadId, Principal user) {
        String downloadUrl = r2Service.generatePresignedDownloadUrl(uploadId, user);
        return WebResponse.<String>builder().data(downloadUrl).build();
    }

    @PreAuthorize("permitAll()")
    @GetMapping(path = "/preview/{uploadId}")
    @Operation(summary = "Preview or redirect to R2 public URL")
    public ResponseEntity<Void> previewImage(@PathVariable String uploadId) {
        String publicUrl = r2Service.getPublicPreviewUrl(uploadId);
        return ResponseEntity.status(HttpStatus.FOUND)
                .header(org.springframework.http.HttpHeaders.LOCATION, publicUrl)
                .build();
    }

    @PreAuthorize("isAuthenticated()")
    @DeleteMapping(path = "/{uploadId}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Delete an uploaded file from R2")
    public WebResponse<String> deleteUpload(@PathVariable String uploadId, Principal user) {
        r2Service.deleteUpload(uploadId, user);
        logger.info("R2 upload {} deleted by {}", uploadId, user.getName());
        return WebResponse.<String>builder().data("Deleted").build();
    }
}
