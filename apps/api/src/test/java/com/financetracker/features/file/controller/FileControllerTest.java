package com.financetracker.features.file.controller;

import com.financetracker.BaseIntegrationTest;
import com.financetracker.features.file.model.InitUploadRequest;
import com.financetracker.features.file.repository.FileUploadRepository;
import com.financetracker.features.user.model.User;
import com.financetracker.features.user.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@Transactional
class FileControllerTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FileUploadRepository fileUploadRepository;
    
    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setup() {
        fileUploadRepository.deleteAll();
        userRepository.deleteAll();
        User testUser = User.builder().id(UUID.randomUUID()).username("testuser").email("test@example.com").build();
        userRepository.save(testUser);
        
        User otherUser = User.builder().id(UUID.randomUUID()).username("otheruser").email("other@example.com").build();
        userRepository.save(otherUser);
    }

    @Test
    @WithMockUser(username = "testuser")
    void initUpload_Success() throws Exception {
        InitUploadRequest request = InitUploadRequest.builder()
                .filename("test.png")
                .totalChunks(1)
                .totalSize(100L)
                .build();

        mockMvc.perform(post("/api/v1/files/init")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.uploadId", notNullValue()));
    }

    @Test
    @WithMockUser(username = "testuser")
    void initUpload_ValidationError() throws Exception {
        InitUploadRequest request = InitUploadRequest.builder().build(); // Missing required fields

        mockMvc.perform(post("/api/v1/files/init")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "testuser")
    void uploadChunk_Success() throws Exception {
        InitUploadRequest request = InitUploadRequest.builder()
                .filename("test.txt")
                .totalChunks(1)
                .totalSize(11L)
                .build();
                
        MvcResult result = mockMvc.perform(post("/api/v1/files/init")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andReturn();
                
        String jsonResponse = result.getResponse().getContentAsString();
        String uploadId = objectMapper.readTree(jsonResponse).get("data").get("uploadId").asText();
        
        MockMultipartFile file = new MockMultipartFile("file", "test.txt", "text/plain", "Hello World".getBytes());

        mockMvc.perform(multipart("/api/v1/files/{uploadId}/chunk", uploadId)
                .file(file)
                .param("index", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.completed", is(true)));
    }

    @Test
    void uploadChunk_Unauthorized() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "test.txt", "text/plain", "Hello World".getBytes());

        mockMvc.perform(multipart("/api/v1/files/some-id/chunk")
                .file(file)
                .param("index", "1"))
                .andExpect(status().isUnauthorized()); // Or 403 depending on security config
    }

    @Test
    @WithMockUser(username = "testuser")
    void getUploadStatus_Success() throws Exception {
        InitUploadRequest request = InitUploadRequest.builder()
                .filename("test.txt")
                .totalChunks(2)
                .totalSize(20L)
                .build();
                
        MvcResult result = mockMvc.perform(post("/api/v1/files/init")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andReturn();
                
        String jsonResponse = result.getResponse().getContentAsString();
        String uploadId = objectMapper.readTree(jsonResponse).get("data").get("uploadId").asText();

        mockMvc.perform(get("/api/v1/files/{uploadId}/status", uploadId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.completed", is(false)));
    }

    @Test
    @WithMockUser(username = "testuser")
    void deleteUpload_Success() throws Exception {
        InitUploadRequest request = InitUploadRequest.builder()
                .filename("test.txt")
                .totalChunks(1)
                .totalSize(10L)
                .build();
                
        MvcResult result = mockMvc.perform(post("/api/v1/files/init")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andReturn();
                
        String jsonResponse = result.getResponse().getContentAsString();
        String uploadId = objectMapper.readTree(jsonResponse).get("data").get("uploadId").asText();

        mockMvc.perform(delete("/api/v1/files/{uploadId}", uploadId))
                .andExpect(status().isOk());
    }
}
