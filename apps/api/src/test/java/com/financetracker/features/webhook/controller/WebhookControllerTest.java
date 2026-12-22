package com.financetracker.features.webhook.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.financetracker.BaseIntegrationTest;
import com.financetracker.features.apikey.model.ApiKey;
import com.financetracker.features.apikey.repository.ApiKeyRepository;
import com.financetracker.features.module.model.Module;
import com.financetracker.features.module.model.Permission;
import com.financetracker.features.module.repository.ModuleRepository;
import com.financetracker.features.role.model.Role;
import com.financetracker.features.role.model.RoleModulePermissions;
import com.financetracker.features.role.repository.RoleRepository;
import com.financetracker.features.user.model.User;
import com.financetracker.features.user.repository.UserRepository;
import com.financetracker.features.webhook.model.CreateTransactionWebhookRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Transactional
class WebhookControllerTest extends BaseIntegrationTest {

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
    private ApiKeyRepository apiKeyRepository;

    @Test
    void createTransactionFromEmail_unauthorized() throws Exception {
        mockMvc.perform(post("/api/v1/webhook/email-transaction")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void handleForwardEmail_unauthorized() throws Exception {
        mockMvc.perform(post("/api/v1/webhook/email-forward")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createTransactionFromEmail_withFinancialApiKey_succeedsAndValidatesInput() throws Exception {
        Module webhookModule = moduleRepository.findAll().stream()
                .filter(m -> "WEBHOOK".equalsIgnoreCase(m.getName()))
                .findFirst()
                .orElseGet(() -> moduleRepository.save(Module.builder().name("WEBHOOK").build()));

        Role financialRole = roleRepository.save(Role.builder()
                .name("FIN_WH_" + UUID.randomUUID())
                .build());
        financialRole.setModulePermissions(new ArrayList<>(List.of(
                RoleModulePermissions.builder()
                        .role(financialRole)
                        .module(webhookModule)
                        .permissions(Set.of(Permission.CREATE, Permission.READ, Permission.UPDATE, Permission.DELETE))
                        .build()
        )));
        roleRepository.save(financialRole);

        User finUser = userRepository.save(User.builder()
                .id(UUID.randomUUID())
                .username("fin_wh_" + UUID.randomUUID())
                .email("fin_wh_" + UUID.randomUUID() + "@example.com")
                .password("password")
                .roles(Set.of(financialRole))
                .build());

        String rawKey = "test-key-" + UUID.randomUUID();
        apiKeyRepository.save(ApiKey.builder()
                .apiKey(rawKey)
                .name("Integration Key")
                .revoked(false)
                .user(finUser)
                .build());

        CreateTransactionWebhookRequest validRequest = CreateTransactionWebhookRequest.builder()
                .date("2026-12-05")
                .description("Apple Pay Coffee")
                .amount("45000")
                .type("EXPENSE")
                .source("iOS Shortcut")
                .build();

        mockMvc.perform(post("/api/v1/webhook/email-transaction")
                        .header("X-API-KEY", rawKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("Transaction created successfully"));

        mockMvc.perform(post("/api/v1/webhook/email-transaction")
                        .header("X-API-KEY", rawKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }
}
