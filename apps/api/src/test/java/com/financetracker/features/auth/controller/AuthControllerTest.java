package com.financetracker.features.auth.controller;

import com.financetracker.BaseIntegrationTest;
import com.financetracker.features.auth.model.ForgotPasswordRequest;
import com.financetracker.features.auth.model.LoginRequest;
import com.financetracker.features.auth.model.RegisterRequest;
import com.financetracker.features.auth.model.ResetPasswordRequest;
import com.financetracker.features.auth.service.EmailService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Transactional
class AuthControllerTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private EmailService emailService;

    @Test
    void registerSuccess() throws Exception {
        RegisterRequest request = RegisterRequest.builder()
                .username("newuser")
                .password("password123")
                .email("newuser@example.com")
                .build();

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.token").exists());
    }

    @Test
    void registerBadRequest_blankUsername() throws Exception {
        RegisterRequest request = RegisterRequest.builder()
                .username("")
                .password("password123")
                .build();

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void loginSuccess() throws Exception {
        // First register the user
        RegisterRequest registerRequest = RegisterRequest.builder()
                .username("loginuser")
                .password("password123")
                .email("loginuser@example.com")
                .build();

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isOk());

        // Sleep briefly to ensure the JWT issued-at timestamp is different
        // otherwise the generated token is identical to the registration one,
        // violating the token uniqueness constraint in the DB.
        Thread.sleep(1100);

        // Then login
        LoginRequest loginRequest = LoginRequest.builder()
                .username("loginuser")
                .password("password123")
                .build();

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.token").exists());
    }

    @Test
    void loginUnauthorized_wrongPassword() throws Exception {
        LoginRequest loginRequest = LoginRequest.builder()
                .username("nonexistentuser")
                .password("wrongpassword")
                .build();

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isNotFound()); 
    }

    @Test
    void registerBadRequest_duplicateEmailAndInvalidFormat() throws Exception {
        RegisterRequest first = RegisterRequest.builder()
                .username("firstemailuser")
                .password("password123")
                .email("Duplicate@Example.com")
                .build();

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(first)))
                .andExpect(status().isOk());

        RegisterRequest duplicateEmail = RegisterRequest.builder()
                .username("secondemailuser")
                .password("password123")
                .email("duplicate@example.com")
                .build();

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicateEmail)))
                .andExpect(status().isBadRequest());

        RegisterRequest invalidEmail = RegisterRequest.builder()
                .username("badmailuser")
                .password("password123")
                .email("not-an-email")
                .build();

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidEmail)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void forgotAndResetPasswordFlow_SuccessAndTokenSingleUse() throws Exception {
        RegisterRequest registerRequest = RegisterRequest.builder()
                .username("resetuser")
                .password("oldpassword123")
                .email("resetuser@example.com")
                .build();

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isOk());

        ForgotPasswordRequest forgotRequest = ForgotPasswordRequest.builder()
                .email("RESETUSER@example.com")
                .build();

        mockMvc.perform(post("/api/v1/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(forgotRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.message").exists());

        ArgumentCaptor<String> resetUrlCaptor = ArgumentCaptor.forClass(String.class);
        verify(emailService).sendPasswordResetEmail(
                eq("resetuser@example.com"),
                eq("resetuser"),
                resetUrlCaptor.capture(),
                anyLong()
        );

        String resetUrl = resetUrlCaptor.getValue();
        assertTrue(resetUrl.contains("/reset-password?token="));
        String token = resetUrl.substring(resetUrl.indexOf("token=") + "token=".length());

        ResetPasswordRequest resetRequest = ResetPasswordRequest.builder()
                .token(token)
                .newPassword("newpassword123")
                .confirmPassword("newpassword123")
                .build();

        mockMvc.perform(post("/api/v1/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(resetRequest)))
                .andExpect(status().isOk());

        // Reusing the same token must fail
        mockMvc.perform(post("/api/v1/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(resetRequest)))
                .andExpect(status().isBadRequest());

        Thread.sleep(1100);

        LoginRequest loginWithNewPassword = LoginRequest.builder()
                .username("resetuser")
                .password("newpassword123")
                .build();

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginWithNewPassword)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.token").exists());
    }
}
