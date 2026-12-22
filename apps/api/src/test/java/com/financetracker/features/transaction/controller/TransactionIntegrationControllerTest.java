package com.financetracker.features.transaction.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.financetracker.BaseIntegrationTest;
import com.financetracker.features.module.model.Module;
import com.financetracker.features.module.model.Permission;
import com.financetracker.features.module.repository.ModuleRepository;
import com.financetracker.features.role.model.Role;
import com.financetracker.features.role.model.RoleModulePermissions;
import com.financetracker.features.role.repository.RoleRepository;
import com.financetracker.features.transaction.model.TransactionIntegration;
import com.financetracker.features.transaction.model.UpdateTransactionIntegrationStatusRequest;
import com.financetracker.features.transaction.repository.TransactionIntegrationRepository;
import com.financetracker.features.user.model.User;
import com.financetracker.features.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Transactional
class TransactionIntegrationControllerTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private ModuleRepository moduleRepository;

    @Autowired
    private TransactionIntegrationRepository integrationRepository;

    private User userA;
    private User userB;
    private User basicUser;

    @BeforeEach
    void setUp() {
        Module transactionsModule = moduleRepository.findAll().stream()
                .filter(m -> "TRANSACTIONS".equalsIgnoreCase(m.getName()))
                .findFirst()
                .orElseGet(() -> moduleRepository.save(Module.builder().name("TRANSACTIONS").build()));

        Role financialRole = roleRepository.save(Role.builder()
                .name("FIN_TEST_" + UUID.randomUUID())
                .build());
        financialRole.setModulePermissions(new ArrayList<>(List.of(
                RoleModulePermissions.builder()
                        .role(financialRole)
                        .module(transactionsModule)
                        .permissions(Set.of(Permission.CREATE, Permission.READ, Permission.UPDATE, Permission.DELETE))
                        .build()
        )));
        roleRepository.save(financialRole);

        Role basicRole = roleRepository.save(Role.builder()
                .name("USER_BASIC_" + UUID.randomUUID())
                .build());

        userA = userRepository.save(User.builder()
                .id(UUID.randomUUID())
                .username("ctrl_int_a_" + UUID.randomUUID())
                .email("ctrl_int_a_" + UUID.randomUUID() + "@example.com")
                .password("password")
                .roles(Set.of(financialRole))
                .build());

        userB = userRepository.save(User.builder()
                .id(UUID.randomUUID())
                .username("ctrl_int_b_" + UUID.randomUUID())
                .email("ctrl_int_b_" + UUID.randomUUID() + "@example.com")
                .password("password")
                .roles(Set.of(financialRole))
                .build());

        basicUser = userRepository.save(User.builder()
                .id(UUID.randomUUID())
                .username("ctrl_basic_" + UUID.randomUUID())
                .email("ctrl_basic_" + UUID.randomUUID() + "@example.com")
                .password("password")
                .roles(Set.of(basicRole))
                .build());
    }

    @Test
    void list_isolatesUsers_andEnforcesPermissions() throws Exception {
        integrationRepository.save(TransactionIntegration.builder()
                .integrationName("BCA-EMAIL")
                .displayName("BCA Email Sync")
                .channel("EMAIL_FORWARD")
                .status("ACTIVE")
                .integrationDate(LocalDateTime.now())
                .user(userA)
                .build());

        integrationRepository.save(TransactionIntegration.builder()
                .integrationName("GMAIL-INTEGRATION")
                .displayName("Gmail Auto-Forwarding")
                .channel("EMAIL_FORWARD")
                .status("ACTIVE")
                .integrationDate(LocalDateTime.now())
                .user(userB)
                .build());

        mockMvc.perform(get("/api/v1/transactions/integrations/")
                        .with(user(userA)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].integrationName").value("BCA-EMAIL"));

        mockMvc.perform(get("/api/v1/transactions/integrations/")
                        .with(user(basicUser)))
                .andExpect(status().isForbidden());
    }

    @Test
    void updateStatus_andDelete_enforceOwnership() throws Exception {
        TransactionIntegration integration = integrationRepository.save(TransactionIntegration.builder()
                .integrationName("WEBHOOK-SHORTCUT")
                .displayName("iOS Shortcut & Webhook")
                .channel("WEBHOOK_SHORTCUT")
                .status("ACTIVE")
                .integrationDate(LocalDateTime.now())
                .user(userA)
                .build());

        mockMvc.perform(patch("/api/v1/transactions/integrations/" + integration.getId() + "/status")
                        .with(user(userB))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdateTransactionIntegrationStatusRequest("PAUSED"))))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/v1/transactions/integrations/" + integration.getId() + "/status")
                        .with(user(userA))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdateTransactionIntegrationStatusRequest("PAUSED"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PAUSED"));

        mockMvc.perform(delete("/api/v1/transactions/integrations/" + integration.getId())
                        .with(user(userB)))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/v1/transactions/integrations/" + integration.getId())
                        .with(user(userA)))
                .andExpect(status().isOk());
    }
}
