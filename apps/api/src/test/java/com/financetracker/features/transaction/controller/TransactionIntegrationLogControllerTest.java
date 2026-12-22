package com.financetracker.features.transaction.controller;

import com.financetracker.BaseIntegrationTest;
import com.financetracker.features.module.model.Module;
import com.financetracker.features.module.model.Permission;
import com.financetracker.features.module.repository.ModuleRepository;
import com.financetracker.features.role.model.Role;
import com.financetracker.features.role.model.RoleModulePermissions;
import com.financetracker.features.role.repository.RoleRepository;
import com.financetracker.features.transaction.service.TransactionIntegrationLogService;
import com.financetracker.features.user.model.User;
import com.financetracker.features.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Transactional
class TransactionIntegrationLogControllerTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TransactionIntegrationLogService logService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private ModuleRepository moduleRepository;

    private User userA;
    private User userB;

    @BeforeEach
    void setUp() {
        Module transactionsModule = moduleRepository.findAll().stream()
                .filter(m -> "TRANSACTIONS".equalsIgnoreCase(m.getName()))
                .findFirst()
                .orElseGet(() -> moduleRepository.save(Module.builder().name("TRANSACTIONS").build()));

        Role financialRole = roleRepository.save(Role.builder().name("LOG_CTRL_" + UUID.randomUUID()).build());
        financialRole.setModulePermissions(new ArrayList<>(List.of(
                RoleModulePermissions.builder()
                        .role(financialRole)
                        .module(transactionsModule)
                        .permissions(Set.of(Permission.READ))
                        .build()
        )));
        roleRepository.save(financialRole);

        userA = userRepository.save(User.builder()
                .id(UUID.randomUUID())
                .username("log_ctrl_a_" + UUID.randomUUID())
                .email("log_ctrl_a_" + UUID.randomUUID() + "@example.com")
                .password("password")
                .roles(Set.of(financialRole))
                .build());

        userB = userRepository.save(User.builder()
                .id(UUID.randomUUID())
                .username("log_ctrl_b_" + UUID.randomUUID())
                .email("log_ctrl_b_" + UUID.randomUUID() + "@example.com")
                .password("password")
                .roles(Set.of(financialRole))
                .build());
    }

    @Test
    void listLogs_defaultsToNewestFirstAndIsolatesPerUser() throws Exception {
        logService.recordLog(userA, "bca@bca.co.id", "Older log", "SUCCESS", "BCA-EMAIL", "BCA_EMAIL", 1);
        logService.recordLog(userA, "bca@bca.co.id", "Newer log", "FAILED", "BCA-EMAIL", "BCA_EMAIL", null);
        logService.recordLog(userB, "bca@bca.co.id", "Other user log", "SUCCESS", "BCA-EMAIL", "BCA_EMAIL", 2);

        mockMvc.perform(get("/api/v1/transactions/integrations/logs/")
                        .with(user(userA)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].content").value("Newer log"))
                .andExpect(jsonPath("$.data[1].content").value("Older log"));
    }
}
