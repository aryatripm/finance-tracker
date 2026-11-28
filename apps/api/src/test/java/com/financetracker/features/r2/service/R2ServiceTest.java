package com.financetracker.features.r2.service;

import com.financetracker.config.R2Properties;
import com.financetracker.features.file.model.FileUpload;
import com.financetracker.features.file.model.FileUploadResponse;
import com.financetracker.features.file.model.StorageType;
import com.financetracker.features.file.repository.FileUploadRepository;
import com.financetracker.features.r2.model.*;
import com.financetracker.features.user.model.User;
import com.financetracker.features.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedUploadPartRequest;
import software.amazon.awssdk.services.s3.presigner.model.UploadPartPresignRequest;

import java.net.URI;
import java.security.Principal;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class R2ServiceTest {

    @Mock
    private S3Client s3Client;

    @Mock
    private S3Presigner s3Presigner;

    @Mock
    private R2Properties r2Properties;

    @Mock
    private FileUploadRepository fileUploadRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private R2Service r2Service;

    private User testUser;
    private Principal testPrincipal;

    @BeforeEach
    void setup() {
        testUser = User.builder()
                .id(UUID.randomUUID())
                .username("testuser")
                .email("test@example.com")
                .build();
        testPrincipal = () -> "testuser";
    }

    @Test
    void initMultipartUpload_Success() {
        InitMultipartRequest request = InitMultipartRequest.builder()
                .filename("document.pdf")
                .totalChunks(3)
                .totalSize(15 * 1024 * 1024L)
                .contentType("application/pdf")
                .build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(r2Properties.getMaxFileSize()).thenReturn(500 * 1024 * 1024L);
        when(r2Properties.getBucketName()).thenReturn("my-bucket");

        CreateMultipartUploadResponse createResponse = CreateMultipartUploadResponse.builder()
                .uploadId("r2-upload-123")
                .build();
        when(s3Client.createMultipartUpload(any(CreateMultipartUploadRequest.class))).thenReturn(createResponse);

        InitMultipartResponse response = r2Service.initMultipartUpload(request, testPrincipal);

        assertNotNull(response);
        assertNotNull(response.getUploadId());
        assertEquals("r2-upload-123", response.getR2UploadId());
        assertTrue(response.getKey().startsWith("uploads/" + testUser.getId() + "/"));
        assertTrue(response.getKey().endsWith("document.pdf"));

        verify(fileUploadRepository, times(1)).save(any(FileUpload.class));
    }

    @Test
    void initMultipartUpload_FileSizeExceeded() {
        InitMultipartRequest request = InitMultipartRequest.builder()
                .filename("large.zip")
                .totalSize(600 * 1024 * 1024L)
                .build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(r2Properties.getMaxFileSize()).thenReturn(500 * 1024 * 1024L);

        assertThrows(ResponseStatusException.class, () -> r2Service.initMultipartUpload(request, testPrincipal));
        verify(s3Client, never()).createMultipartUpload(any(CreateMultipartUploadRequest.class));
    }

    @Test
    void initMultipartUpload_UserNotFound() {
        InitMultipartRequest request = InitMultipartRequest.builder()
                .filename("file.txt")
                .build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> r2Service.initMultipartUpload(request, testPrincipal));
    }

    @Test
    void presignPart_Success() throws Exception {
        String uploadId = UUID.randomUUID().toString();
        FileUpload upload = FileUpload.builder()
                .uploadId(uploadId)
                .filename("test.png")
                .storagePath("uploads/" + testUser.getId() + "/" + uploadId + "/test.png")
                .storageType(StorageType.R2)
                .r2UploadId("r2-123")
                .completed(false)
                .user(testUser)
                .build();

        when(fileUploadRepository.findByUploadId(uploadId)).thenReturn(Optional.of(upload));
        when(r2Properties.getBucketName()).thenReturn("my-bucket");
        when(r2Properties.getPresignedExpiryMinutes()).thenReturn(60);

        PresignedUploadPartRequest presignedRequest = mock(PresignedUploadPartRequest.class);
        when(presignedRequest.url()).thenReturn(URI.create("https://r2.example.com/part1").toURL());
        when(presignedRequest.expiration()).thenReturn(Instant.now().plusSeconds(3600));
        when(s3Presigner.presignUploadPart(any(UploadPartPresignRequest.class))).thenReturn(presignedRequest);

        PresignPartResponse response = r2Service.presignPart(uploadId, 1, testPrincipal);

        assertNotNull(response);
        assertEquals(uploadId, response.getUploadId());
        assertEquals(1, response.getPartNumber());
        assertEquals("https://r2.example.com/part1", response.getPresignedUrl());
        assertNotNull(response.getExpiresAt());
    }

    @Test
    void presignPart_Forbidden() {
        String uploadId = UUID.randomUUID().toString();
        FileUpload upload = FileUpload.builder()
                .uploadId(uploadId)
                .completed(false)
                .user(testUser)
                .build();

        when(fileUploadRepository.findByUploadId(uploadId)).thenReturn(Optional.of(upload));

        assertThrows(ResponseStatusException.class, () -> r2Service.presignPart(uploadId, 1, () -> "otheruser"));
    }

    @Test
    void presignPart_AlreadyCompleted() {
        String uploadId = UUID.randomUUID().toString();
        FileUpload upload = FileUpload.builder()
                .uploadId(uploadId)
                .completed(true)
                .user(testUser)
                .build();

        when(fileUploadRepository.findByUploadId(uploadId)).thenReturn(Optional.of(upload));

        assertThrows(ResponseStatusException.class, () -> r2Service.presignPart(uploadId, 1, testPrincipal));
    }

    @Test
    void completeMultipartUpload_Success() {
        String uploadId = UUID.randomUUID().toString();
        String key = "uploads/" + testUser.getId() + "/" + uploadId + "/test.mp4";
        FileUpload upload = FileUpload.builder()
                .uploadId(uploadId)
                .filename("test.mp4")
                .storagePath(key)
                .storageType(StorageType.R2)
                .r2UploadId("r2-123")
                .completed(false)
                .user(testUser)
                .build();

        when(fileUploadRepository.findByUploadId(uploadId)).thenReturn(Optional.of(upload));
        when(r2Properties.getBucketName()).thenReturn("my-bucket");
        when(r2Properties.getPublicUrl()).thenReturn("https://files.example.com");

        CompleteMultipartRequest request = CompleteMultipartRequest.builder()
                .parts(List.of(
                        PartETagDto.builder().partNumber(1).etag("etag-1").build(),
                        PartETagDto.builder().partNumber(2).etag("etag-2").build()
                ))
                .build();

        CompleteMultipartResponse response = r2Service.completeMultipartUpload(uploadId, request, testPrincipal);

        assertNotNull(response);
        assertTrue(response.isCompleted());
        assertEquals("https://files.example.com/" + key, response.getPublicUrl());
        assertTrue(upload.isCompleted());
        assertEquals(2, upload.getUploadedChunks());

        verify(s3Client, times(1)).completeMultipartUpload(any(CompleteMultipartUploadRequest.class));
        verify(fileUploadRepository, times(1)).save(upload);
    }

    @Test
    void abortMultipartUpload_Success() {
        String uploadId = UUID.randomUUID().toString();
        FileUpload upload = FileUpload.builder()
                .uploadId(uploadId)
                .storagePath("uploads/test.png")
                .storageType(StorageType.R2)
                .r2UploadId("r2-123")
                .completed(false)
                .user(testUser)
                .build();

        when(fileUploadRepository.findByUploadId(uploadId)).thenReturn(Optional.of(upload));
        when(r2Properties.getBucketName()).thenReturn("my-bucket");

        r2Service.abortMultipartUpload(uploadId, testPrincipal);

        verify(s3Client, times(1)).abortMultipartUpload(any(AbortMultipartUploadRequest.class));
        verify(fileUploadRepository, times(1)).delete(upload);
    }

    @Test
    void deleteUpload_Success() {
        String uploadId = UUID.randomUUID().toString();
        FileUpload upload = FileUpload.builder()
                .uploadId(uploadId)
                .storagePath("uploads/test.png")
                .storageType(StorageType.R2)
                .completed(true)
                .user(testUser)
                .build();

        when(fileUploadRepository.findByUploadId(uploadId)).thenReturn(Optional.of(upload));
        when(r2Properties.getBucketName()).thenReturn("my-bucket");

        r2Service.deleteUpload(uploadId, testPrincipal);

        verify(s3Client, times(1)).deleteObject(any(DeleteObjectRequest.class));
        verify(fileUploadRepository, times(1)).delete(upload);
    }

    @Test
    void getPublicPreviewUrl_Success() {
        String uploadId = UUID.randomUUID().toString();
        FileUpload upload = FileUpload.builder()
                .uploadId(uploadId)
                .storagePath("uploads/test.png")
                .storageType(StorageType.R2)
                .completed(true)
                .user(testUser)
                .build();

        when(fileUploadRepository.findByUploadId(uploadId)).thenReturn(Optional.of(upload));
        when(r2Properties.getPublicUrl()).thenReturn("https://files.example.com");

        String previewUrl = r2Service.getPublicPreviewUrl(uploadId);
        assertEquals("https://files.example.com/uploads/test.png", previewUrl);
    }

    @Test
    void getPublicPreviewUrl_NotCompleted() {
        String uploadId = UUID.randomUUID().toString();
        FileUpload upload = FileUpload.builder()
                .uploadId(uploadId)
                .completed(false)
                .build();

        when(fileUploadRepository.findByUploadId(uploadId)).thenReturn(Optional.of(upload));

        assertThrows(ResponseStatusException.class, () -> r2Service.getPublicPreviewUrl(uploadId));
    }

    @Test
    void generatePresignedDownloadUrl_Success() throws Exception {
        String uploadId = UUID.randomUUID().toString();
        FileUpload upload = FileUpload.builder()
                .uploadId(uploadId)
                .filename("test.png")
                .storagePath("uploads/test.png")
                .storageType(StorageType.R2)
                .completed(true)
                .user(testUser)
                .build();

        when(fileUploadRepository.findByUploadId(uploadId)).thenReturn(Optional.of(upload));
        when(r2Properties.getBucketName()).thenReturn("my-bucket");
        when(r2Properties.getPresignedExpiryMinutes()).thenReturn(60);

        PresignedGetObjectRequest presigned = mock(PresignedGetObjectRequest.class);
        when(presigned.url()).thenReturn(URI.create("https://r2.example.com/download").toURL());
        when(s3Presigner.presignGetObject(any(GetObjectPresignRequest.class))).thenReturn(presigned);

        String downloadUrl = r2Service.generatePresignedDownloadUrl(uploadId, testPrincipal);
        assertEquals("https://r2.example.com/download", downloadUrl);
    }
}
