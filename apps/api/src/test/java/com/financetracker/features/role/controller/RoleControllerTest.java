package com.financetracker.features.role.controller;

import com.financetracker.BaseIntegrationTest;
import com.financetracker.features.role.model.CreateRoleRequest;
import com.financetracker.features.role.model.Role;
import com.financetracker.features.role.repository.RoleRepository;
import com.financetracker.features.module.model.Module;
import com.financetracker.features.module.repository.ModuleRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@Transactional
class RoleControllerTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RoleRepository roleRepository;
    
    @Autowired
    private ModuleRepository moduleRepository;

    @Autowired
    private ObjectMapper objectMapper;
    
    private Module testModule;
    private Role existingRole;

    @BeforeEach
    void setUp() {
        testModule = new Module();
        testModule.setName("TEST_CONTROLLER_MODULE");
        testModule = moduleRepository.save(testModule);
        
        existingRole = new Role();
        existingRole.setName("EXISTING_ROLE");
        existingRole = roleRepository.save(existingRole);
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testCreateRoleSuccess() throws Exception {
        CreateRoleRequest request = new CreateRoleRequest();
        request.setName("NEW_TEST_ROLE");
        CreateRoleRequest.ModulePermissionsDto mp = new CreateRoleRequest.ModulePermissionsDto();
        mp.setModuleId(testModule.getId());
        mp.setPermissions(Set.of("READ"));
        request.setModules(List.of(mp));

        mockMvc.perform(post("/api/v1/roles/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name", is("NEW_TEST_ROLE")));
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testCreateRoleBadRequest() throws Exception {
        CreateRoleRequest request = new CreateRoleRequest();
        // Missing name

        mockMvc.perform(post("/api/v1/roles/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = {"USER"}) // Not admin, lacks authority
    void testCreateRoleForbidden() throws Exception {
        CreateRoleRequest request = new CreateRoleRequest();
        request.setName("FORBIDDEN_ROLE");

        mockMvc.perform(post("/api/v1/roles/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testGetRoleSuccess() throws Exception {
        mockMvc.perform(get("/api/v1/roles/" + existingRole.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name", is(existingRole.getName())));
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testListRolesSuccess() throws Exception {
        mockMvc.perform(get("/api/v1/roles/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testDeleteRoleSuccess() throws Exception {
        mockMvc.perform(delete("/api/v1/roles/" + existingRole.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", is("OK")));
    }
}
