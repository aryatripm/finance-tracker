package com.financetracker.features.transaction.service;

import com.financetracker.BaseIntegrationTest;
import com.financetracker.features.role.model.Role;
import com.financetracker.features.role.repository.RoleRepository;
import com.financetracker.features.transaction.model.TransactionIntegration;
import com.financetracker.features.transaction.model.TransactionIntegrationResponse;
import com.financetracker.features.transaction.model.UpdateTransactionIntegrationStatusRequest;
import com.financetracker.features.transaction.repository.TransactionIntegrationRepository;
import com.financetracker.features.user.model.User;
import com.financetracker.features.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@Transactional
class TransactionIntegrationServiceTest extends BaseIntegrationTest {

    @Autowired
    private TransactionIntegrationService service;

    @Autowired
    private TransactionIntegrationRepository repository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    private User userA;
    private User userB;
    private Principal principalA;
    private Principal principalB;

    @BeforeEach
    void setUp() {
        Role role = roleRepository.save(Role.builder().name("TEST_INT_" + UUID.randomUUID()).build());

        userA = userRepository.save(User.builder()
                .id(UUID.randomUUID())
                .username("integration_a_" + UUID.randomUUID())
                .email("int_a_" + UUID.randomUUID() + "@example.com")
                .password("password")
                .roles(Set.of(role))
                .build());

        userB = userRepository.save(User.builder()
                .id(UUID.randomUUID())
                .username("integration_b_" + UUID.randomUUID())
                .email("int_b_" + UUID.randomUUID() + "@example.com")
                .password("password")
                .roles(Set.of(role))
                .build());

        principalA = new UsernamePasswordAuthenticationToken(userA.getUsername(), null);
        principalB = new UsernamePasswordAuthenticationToken(userB.getUsername(), null);
    }

    @Test
    void list_returnsOnlyAuthenticatedUsersIntegrations() {
        repository.save(TransactionIntegration.builder()
                .integrationName("BCA-EMAIL")
                .channel("EMAIL_FORWARD")
                .displayName("BCA Email Sync")
                .status("ACTIVE")
                .integrationDate(LocalDateTime.now())
                .user(userA)
                .build());

        repository.save(TransactionIntegration.builder()
                .integrationName("GMAIL-INTEGRATION")
                .channel("EMAIL_FORWARD")
                .displayName("Gmail Auto-Forwarding")
                .status("ACTIVE")
                .integrationDate(LocalDateTime.now())
                .user(userB)
                .build());

        Page<TransactionIntegrationResponse> userAPage = service.list(0, 10, "", "id desc", principalA);
        assertEquals(1, userAPage.getTotalElements());
        assertEquals(userA.getId().toString(), userAPage.getContent().get(0).getUserId());
        assertEquals("BCA-EMAIL", userAPage.getContent().get(0).getIntegrationName());

        Page<TransactionIntegrationResponse> userBPage = service.list(0, 10, "", "id desc", principalB);
        assertEquals(1, userBPage.getTotalElements());
        assertEquals(userB.getId().toString(), userBPage.getContent().get(0).getUserId());
        assertEquals("GMAIL-INTEGRATION", userBPage.getContent().get(0).getIntegrationName());
    }

    @Test
    void updateStatus_andDelete_enforceOwnership() {
        TransactionIntegration integration = repository.save(TransactionIntegration.builder()
                .integrationName("WEBHOOK-SHORTCUT")
                .channel("WEBHOOK_SHORTCUT")
                .displayName("iOS Shortcut & Webhook")
                .status("MANUAL-VERIFYING")
                .verificationUrl("https://mail.google.com/mail/example")
                .integrationDate(LocalDateTime.now())
                .user(userA)
                .build());

        ResponseStatusException forbiddenUpdate = assertThrows(ResponseStatusException.class, () ->
                service.updateStatus(integration.getId(), new UpdateTransactionIntegrationStatusRequest("PAUSED"), principalB)
        );
        assertEquals(HttpStatus.FORBIDDEN, forbiddenUpdate.getStatusCode());

        TransactionIntegrationResponse paused = service.updateStatus(
                integration.getId(),
                new UpdateTransactionIntegrationStatusRequest("PAUSED"),
                principalA
        );
        assertEquals("PAUSED", paused.getStatus());

        TransactionIntegrationResponse active = service.updateStatus(
                integration.getId(),
                new UpdateTransactionIntegrationStatusRequest("ACTIVE"),
                principalA
        );
        assertEquals("ACTIVE", active.getStatus());
        assertNull(active.getVerificationUrl());

        ResponseStatusException forbiddenDelete = assertThrows(ResponseStatusException.class, () ->
                service.delete(integration.getId(), principalB)
        );
        assertEquals(HttpStatus.FORBIDDEN, forbiddenDelete.getStatusCode());

        service.delete(integration.getId(), principalA);
        assertTrue(service.list(0, 10, "", "id desc", principalA).isEmpty());
    }
}
