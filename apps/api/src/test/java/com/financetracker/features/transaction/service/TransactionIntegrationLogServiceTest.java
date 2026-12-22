package com.financetracker.features.transaction.service;

import com.financetracker.BaseIntegrationTest;
import com.financetracker.features.role.model.Role;
import com.financetracker.features.role.repository.RoleRepository;
import com.financetracker.features.transaction.model.TransactionIntegrationLogResponse;
import com.financetracker.features.user.model.User;
import com.financetracker.features.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.transaction.annotation.Transactional;

import java.security.Principal;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@Transactional
class TransactionIntegrationLogServiceTest extends BaseIntegrationTest {

    @Autowired
    private TransactionIntegrationLogService service;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    private User userA;
    private User userB;
    private Principal principalA;

    @BeforeEach
    void setUp() {
        Role role = roleRepository.save(Role.builder().name("LOG_TEST_" + UUID.randomUUID()).build());
        userA = userRepository.save(User.builder()
                .id(UUID.randomUUID())
                .username("log_a_" + UUID.randomUUID())
                .email("log_a_" + UUID.randomUUID() + "@example.com")
                .password("password")
                .roles(Set.of(role))
                .build());
        userB = userRepository.save(User.builder()
                .id(UUID.randomUUID())
                .username("log_b_" + UUID.randomUUID())
                .email("log_b_" + UUID.randomUUID() + "@example.com")
                .password("password")
                .roles(Set.of(role))
                .build());
        principalA = new UsernamePasswordAuthenticationToken(userA.getUsername(), null);
    }

    @Test
    void list_ordersNewestFirstAndIsolatesUser() {
        service.recordLog(userA, "bca@bca.co.id", "First log", "SUCCESS", "BCA-EMAIL", "BCA_EMAIL", 10);
        service.recordLog(userA, "Webhook / iOS Shortcut", "Second log", "FAILED", "WEBHOOK-SHORTCUT", "WEBHOOK_SHORTCUT", null);
        service.recordLog(userB, "bca@bca.co.id", "User B log", "SUCCESS", "BCA-EMAIL", "BCA_EMAIL", 20);

        Page<TransactionIntegrationLogResponse> page = service.list(0, 10, "", "id desc", principalA);
        assertEquals(2, page.getTotalElements());
        assertEquals("Second log", page.getContent().get(0).getContent());
        assertEquals("WEBHOOK_SHORTCUT", page.getContent().get(0).getSource());
        assertEquals("First log", page.getContent().get(1).getContent());
        assertEquals(10, page.getContent().get(1).getTransactionId());
    }
}
