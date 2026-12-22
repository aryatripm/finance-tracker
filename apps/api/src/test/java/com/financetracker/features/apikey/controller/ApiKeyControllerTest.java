package com.financetracker.features.apikey.controller;

import com.financetracker.BaseIntegrationTest;
import com.financetracker.features.apikey.model.CreateApiKeyRequest;
import com.financetracker.features.auth.model.RegisterRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Transactional
class ApiKeyControllerTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String getValidToken(String username) throws Exception {
        RegisterRequest registerRequest = RegisterRequest.builder()
                .username(username)
                .password("password123")
                .email(username + "@example.com")
                .build();

        MvcResult result = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isOk())
                .andReturn();

        String responseString = result.getResponse().getContentAsString();
        return objectMapper.readTree(responseString).path("data").path("token").asText();
    }

    @Test
    void createApiKeySuccess() throws Exception {
        String token = getValidToken("apikeyuser");
        
        CreateApiKeyRequest request = new CreateApiKeyRequest();
        request.setName("my-api-key");

        mockMvc.perform(post("/api/v1/api-keys/")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.apiKey").exists())
                .andExpect(jsonPath("$.data.name").value("my-api-key"));
    }

    @Test
    void createApiKeyUnauthorized() throws Exception {
        CreateApiKeyRequest request = new CreateApiKeyRequest();
        request.setName("my-api-key");

        // No token provided
        mockMvc.perform(post("/api/v1/api-keys/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void listApiKeysSuccess() throws Exception {
        String token = getValidToken("listapikeyuser");

        // Create one first
        CreateApiKeyRequest request = new CreateApiKeyRequest();
        request.setName("my-api-key-2");

        mockMvc.perform(post("/api/v1/api-keys/")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        // Then list
        mockMvc.perform(get("/api/v1/api-keys/")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].name").value("my-api-key-2"));

        // Rotate key
        CreateApiKeyRequest rotateReq = new CreateApiKeyRequest();
        rotateReq.setName("rotated-key");
        mockMvc.perform(post("/api/v1/api-keys/rotate")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(rotateReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("rotated-key"))
                .andExpect(jsonPath("$.data.apiKey").exists());
    }
}
