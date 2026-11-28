package com.financetracker.features.module.controller;

import com.financetracker.BaseIntegrationTest;
import com.financetracker.features.module.model.CreateModuleGroupRequest;
import com.financetracker.features.module.model.ModuleGroup;
import com.financetracker.features.module.model.UpdateModuleGroupRequest;
import com.financetracker.features.module.repository.ModuleGroupRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Transactional
class ModuleGroupControllerTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ModuleGroupRepository moduleGroupRepository;

    @Test
    @WithMockUser(authorities = {"MODULES_CREATE"})
    void createSuccess() throws Exception {
        CreateModuleGroupRequest request = new CreateModuleGroupRequest("Group 1", "icon-1", "/dashboard-1");

        mockMvc.perform(post("/api/v1/module-groups/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Group 1"))
                .andExpect(jsonPath("$.data.icon").value("icon-1"));
    }

    @Test
    @WithMockUser(authorities = {"MODULES_CREATE"})
    void createBadRequest() throws Exception {
        CreateModuleGroupRequest request = new CreateModuleGroupRequest(); // Missing name

        mockMvc.perform(post("/api/v1/module-groups/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createUnauthorized() throws Exception {
        CreateModuleGroupRequest request = new CreateModuleGroupRequest("Group 1", "icon-1", "/dashboard-1");

        mockMvc.perform(post("/api/v1/module-groups/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(authorities = {"WRONG_AUTHORITY"})
    void createForbidden() throws Exception {
        CreateModuleGroupRequest request = new CreateModuleGroupRequest("Group 1", "icon-1", "/dashboard-1");

        mockMvc.perform(post("/api/v1/module-groups/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = {"MODULES_READ"})
    void getSuccess() throws Exception {
        ModuleGroup group = new ModuleGroup();
        group.setName("Group 2");
        moduleGroupRepository.save(group);

        mockMvc.perform(get("/api/v1/module-groups/" + group.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Group 2"));
    }

    @Test
    @WithMockUser(authorities = {"MODULES_READ"})
    void getNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/module-groups/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(authorities = {"MODULES_READ"})
    void listSuccess() throws Exception {
        ModuleGroup group = new ModuleGroup();
        group.setName("Group 3");
        moduleGroupRepository.save(group);

        mockMvc.perform(get("/api/v1/module-groups/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].name").exists());
    }

    @Test
    @WithMockUser(authorities = {"MODULES_UPDATE"})
    void updateSuccess() throws Exception {
        ModuleGroup group = new ModuleGroup();
        group.setName("Old Group");
        moduleGroupRepository.save(group);

        UpdateModuleGroupRequest request = new UpdateModuleGroupRequest("New Group", "icon-new", "/dashboard-new");

        mockMvc.perform(put("/api/v1/module-groups/" + group.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("New Group"));
    }

    @Test
    @WithMockUser(authorities = {"MODULES_DELETE"})
    void deleteSuccess() throws Exception {
        ModuleGroup group = new ModuleGroup();
        group.setName("Delete Group");
        moduleGroupRepository.save(group);

        mockMvc.perform(delete("/api/v1/module-groups/" + group.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("Deleted"));
    }
}
