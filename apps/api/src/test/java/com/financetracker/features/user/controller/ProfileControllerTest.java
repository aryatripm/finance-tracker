package com.financetracker.features.user.controller;

import com.financetracker.BaseIntegrationTest;
import com.financetracker.features.auth.model.ChangePasswordRequest;
import com.financetracker.features.user.model.User;
import com.financetracker.features.user.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@Transactional
class ProfileControllerTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        if (!userRepository.existsByUsername("testuser")) {
            User user = new User();
            user.setId(UUID.randomUUID());
            user.setUsername("testuser");
            user.setPassword("password123");
            user.setEmail("testuser@example.com");
            userRepository.save(user);
        }
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"ADMIN"})
    void testCurrentSuccess() throws Exception {
        mockMvc.perform(get("/api/v1/profiles/current"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username", is("testuser")));
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"ADMIN"})
    void testListMenusSuccess() throws Exception {
        mockMvc.perform(get("/api/v1/profiles/menus"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void testCurrentUnauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/profiles/current"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"ADMIN"})
    void testChangePasswordValidationFailed() throws Exception {
        ChangePasswordRequest request = new ChangePasswordRequest();
        // empty request

        mockMvc.perform(patch("/api/v1/profiles/change-password")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
