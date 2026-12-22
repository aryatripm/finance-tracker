package com.financetracker.features.auth.service;

import com.financetracker.BaseIntegrationTest;
import com.financetracker.features.auth.model.ForgotPasswordRequest;
import com.financetracker.features.auth.model.PasswordResetToken;
import com.financetracker.features.auth.model.RegisterRequest;
import com.financetracker.features.auth.model.ResetPasswordRequest;
import com.financetracker.features.auth.repository.PasswordResetTokenRepository;
import com.financetracker.features.user.model.User;
import com.financetracker.features.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HexFormat;

import static org.junit.jupiter.api.Assertions.*;

@Transactional
class AuthServiceTest extends BaseIntegrationTest {

    @Autowired
    private AuthService service;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordResetTokenRepository passwordResetTokenRepository;

    @Test
    void contextLoads() {
        assertNotNull(service);
    }

    @Test
    void testForgotPassword_UnknownEmailReturnsGenericMessageWithoutCreatingTokens() {
        long countBefore = passwordResetTokenRepository.count();

        var response = service.forgotPassword(ForgotPasswordRequest.builder()
                .email("does-not-exist@example.com")
                .build());

        assertNotNull(response.getMessage());
        assertEquals(countBefore, passwordResetTokenRepository.count());
    }

    @Test
    void testResetPassword_ExpiredTokenThrowsBadRequest() throws Exception {
        service.register(RegisterRequest.builder()
                .username("  Expired User  ")
                .email("ExpiredUser@Example.com")
                .password("password123")
                .build());

        User user = userRepository.findByUsername("expireduser").orElseThrow();
        String rawToken = "expired-raw-token";
        String tokenHash = HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-256").digest(rawToken.getBytes(StandardCharsets.UTF_8))
        );

        passwordResetTokenRepository.save(PasswordResetToken.builder()
                .user(user)
                .tokenHash(tokenHash)
                .expiresAt(OffsetDateTime.now(ZoneOffset.UTC).minusMinutes(5))
                .createdAt(OffsetDateTime.now(ZoneOffset.UTC).minusMinutes(35))
                .build());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                service.resetPassword(ResetPasswordRequest.builder()
                        .token(rawToken)
                        .newPassword("newpassword123")
                        .confirmPassword("newpassword123")
                        .build())
        );

        assertEquals(400, ex.getStatusCode().value());
    }
}
