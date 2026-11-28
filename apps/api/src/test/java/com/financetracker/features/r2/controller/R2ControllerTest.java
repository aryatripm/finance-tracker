package com.financetracker.features.r2.controller;

import com.financetracker.features.file.model.FileUploadResponse;
import com.financetracker.features.file.model.StorageType;
import com.financetracker.features.r2.model.*;
import com.financetracker.features.r2.service.R2Service;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.security.Principal;
import java.time.Instant;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class R2ControllerTest {

    private MockMvc mockMvc;

    @Mock
    private R2Service r2Service;

    @InjectMocks
    private R2Controller r2Controller;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private final Principal mockPrincipal = () -> "testuser";

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(r2Controller).build();
    }

    @Test
    void initMultipartUpload_Success() throws Exception {
        InitMultipartRequest request = InitMultipartRequest.builder()
                .filename("video.mp4")
                .totalChunks(5)
                .totalSize(50 * 1024 * 1024L)
                .build();

        InitMultipartResponse response = InitMultipartResponse.builder()
                .uploadId("upload-123")
                .r2UploadId("r2-upload-456")
                .key("uploads/uid/upload-123/video.mp4")
                .chunkSize(5242880L)
                .build();

        when(r2Service.initMultipartUpload(any(InitMultipartRequest.class), any())).thenReturn(response);

        mockMvc.perform(post("/api/v1/r2/init-multipart")
                .principal(mockPrincipal)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.uploadId", is("upload-123")))
                .andExpect(jsonPath("$.data.r2UploadId", is("r2-upload-456")));
    }

    @Test
    void initMultipartUpload_ValidationFailure() throws Exception {
        InitMultipartRequest request = InitMultipartRequest.builder()
                .filename("") // Blank filename
                .build();

        mockMvc.perform(post("/api/v1/r2/init-multipart")
                .principal(mockPrincipal)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void presignPart_Success() throws Exception {
        PresignPartRequest request = PresignPartRequest.builder()
                .partNumber(1)
                .build();

        PresignPartResponse response = PresignPartResponse.builder()
                .uploadId("upload-123")
                .partNumber(1)
                .presignedUrl("https://r2.example.com/part1")
                .expiresAt(Instant.now().plusSeconds(3600))
                .build();

        when(r2Service.presignPart(eq("upload-123"), eq(1), any())).thenReturn(response);

        mockMvc.perform(post("/api/v1/r2/upload-123/presign-part")
                .principal(mockPrincipal)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.presignedUrl", is("https://r2.example.com/part1")));
    }

    @Test
    void completeMultipartUpload_Success() throws Exception {
        CompleteMultipartRequest request = CompleteMultipartRequest.builder()
                .parts(List.of(PartETagDto.builder().partNumber(1).etag("etag-1").build()))
                .build();

        CompleteMultipartResponse response = CompleteMultipartResponse.builder()
                .uploadId("upload-123")
                .filename("video.mp4")
                .storagePath("uploads/video.mp4")
                .publicUrl("https://files.example.com/uploads/video.mp4")
                .completed(true)
                .build();

        when(r2Service.completeMultipartUpload(eq("upload-123"), any(CompleteMultipartRequest.class), any())).thenReturn(response);

        mockMvc.perform(post("/api/v1/r2/upload-123/complete")
                .principal(mockPrincipal)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.completed", is(true)))
                .andExpect(jsonPath("$.data.publicUrl", is("https://files.example.com/uploads/video.mp4")));
    }

    @Test
    void abortMultipartUpload_Success() throws Exception {
        mockMvc.perform(post("/api/v1/r2/upload-123/abort")
                .principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", is("Aborted")));

        verify(r2Service, times(1)).abortMultipartUpload(eq("upload-123"), any());
    }

    @Test
    void getMetadata_Success() throws Exception {
        FileUploadResponse response = FileUploadResponse.builder()
                .uploadId("upload-123")
                .filename("test.pdf")
                .completed(true)
                .storageType(StorageType.R2)
                .url("https://files.example.com/uploads/test.pdf")
                .build();

        when(r2Service.get(eq("upload-123"), any())).thenReturn(response);

        mockMvc.perform(get("/api/v1/r2/upload-123")
                .principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.uploadId", is("upload-123")))
                .andExpect(jsonPath("$.data.storageType", is("R2")))
                .andExpect(jsonPath("$.data.url", is("https://files.example.com/uploads/test.pdf")));
    }

    @Test
    void getDownloadUrl_Success() throws Exception {
        when(r2Service.generatePresignedDownloadUrl(eq("upload-123"), any())).thenReturn("https://r2.example.com/download");

        mockMvc.perform(get("/api/v1/r2/upload-123/download-url")
                .principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", is("https://r2.example.com/download")));
    }

    @Test
    void previewImage_Redirect() throws Exception {
        when(r2Service.getPublicPreviewUrl("upload-123")).thenReturn("https://files.example.com/uploads/pic.png");

        mockMvc.perform(get("/api/v1/r2/preview/upload-123"))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", "https://files.example.com/uploads/pic.png"));
    }

    @Test
    void deleteUpload_Success() throws Exception {
        mockMvc.perform(delete("/api/v1/r2/upload-123")
                .principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", is("Deleted")));

        verify(r2Service, times(1)).deleteUpload(eq("upload-123"), any());
    }
}
