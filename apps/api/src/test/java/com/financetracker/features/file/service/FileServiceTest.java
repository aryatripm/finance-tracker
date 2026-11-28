package com.financetracker.features.file.service;

import com.financetracker.BaseIntegrationTest;
import com.financetracker.config.FileStorageProperties;
import com.financetracker.features.file.model.*;
import com.financetracker.features.file.repository.FileUploadRepository;
import com.financetracker.features.user.model.User;
import com.financetracker.features.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.Principal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@Transactional
class FileServiceTest extends BaseIntegrationTest {

    @Autowired
    private FileService fileService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FileUploadRepository fileUploadRepository;

    @Autowired
    private FileStorageProperties properties;

    private User testUser;
    private User otherUser;

    @BeforeEach
    void setup() {
        userRepository.deleteAll();
        fileUploadRepository.deleteAll();
        
        testUser = User.builder().id(UUID.randomUUID()).username("testuser").email("test@example.com").build();
        userRepository.save(testUser);

        otherUser = User.builder().id(UUID.randomUUID()).username("otheruser").email("other@example.com").build();
        userRepository.save(otherUser);
    }

    private Principal mockPrincipal(String username) {
        return () -> username;
    }

    @Test
    void initUpload_Success() {
        InitUploadRequest request = InitUploadRequest.builder().filename("test.txt").totalChunks(1).totalSize(1024L).build();
        InitUploadResponse response = fileService.initUpload(request, mockPrincipal(testUser.getUsername()));

        assertNotNull(response);
        assertNotNull(response.getUploadId());
        
        FileUpload upload = fileUploadRepository.findByUploadId(response.getUploadId()).orElse(null);
        assertNotNull(upload);
        assertEquals("test.txt", upload.getFilename());
        assertEquals(testUser.getId(), upload.getUser().getId());
    }

    @Test
    void initUpload_UserNotFound() {
        InitUploadRequest request = InitUploadRequest.builder().filename("test.txt").totalChunks(1).totalSize(1024L).build();
        assertThrows(ResponseStatusException.class, () -> fileService.initUpload(request, mockPrincipal("nonexistent")));
    }

    @Test
    void uploadChunk_Success() throws IOException {
        InitUploadRequest request = InitUploadRequest.builder().filename("test.txt").totalChunks(1).totalSize(11L).build();
        InitUploadResponse initResponse = fileService.initUpload(request, mockPrincipal(testUser.getUsername()));
        
        MockMultipartFile file = new MockMultipartFile("file", "test.txt", "text/plain", "Hello World".getBytes());
        UploadChunkResponse response = fileService.uploadChunk(initResponse.getUploadId(), 1, file, mockPrincipal(testUser.getUsername()));
        
        assertTrue(response.isCompleted());
        assertEquals(1, response.getUploadedChunks());
        assertNotNull(response.getStoragePath());
        assertTrue(Files.exists(Paths.get(response.getStoragePath())));
    }

    @Test
    void uploadChunk_Forbidden() throws IOException {
        InitUploadRequest request = InitUploadRequest.builder().filename("test.txt").totalChunks(1).totalSize(11L).build();
        InitUploadResponse initResponse = fileService.initUpload(request, mockPrincipal(testUser.getUsername()));
        
        MockMultipartFile file = new MockMultipartFile("file", "test.txt", "text/plain", "Hello World".getBytes());
        assertThrows(java.nio.file.AccessDeniedException.class, () -> 
            fileService.uploadChunk(initResponse.getUploadId(), 1, file, mockPrincipal(otherUser.getUsername()))
        );
    }

    @Test
    void getUploadStatus_Success() {
        InitUploadRequest request = InitUploadRequest.builder().filename("test.txt").totalChunks(2).totalSize(1024L).build();
        InitUploadResponse initResponse = fileService.initUpload(request, mockPrincipal(testUser.getUsername()));
        
        UploadChunkResponse status = fileService.getUploadStatus(initResponse.getUploadId(), mockPrincipal(testUser.getUsername()));
        assertFalse(status.isCompleted());
        assertEquals(0, status.getUploadedChunks());
    }

    @Test
    void deleteUpload_Success() {
        InitUploadRequest request = InitUploadRequest.builder().filename("test.txt").totalChunks(1).totalSize(1024L).build();
        InitUploadResponse initResponse = fileService.initUpload(request, mockPrincipal(testUser.getUsername()));
        
        fileService.deleteUpload(initResponse.getUploadId(), mockPrincipal(testUser.getUsername()));
        
        assertTrue(fileUploadRepository.findByUploadId(initResponse.getUploadId()).isEmpty());
    }
}
