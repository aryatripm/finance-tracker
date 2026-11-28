package com.financetracker.features.module.controller;

import com.financetracker.BaseIntegrationTest;
import com.financetracker.features.module.model.CreateModuleRequest;
import com.financetracker.features.module.model.Module;
import com.financetracker.features.module.model.ModuleGroup;
import com.financetracker.features.module.model.UpdateModuleRequest;
import com.financetracker.features.module.repository.ModuleGroupRepository;
import com.financetracker.features.module.repository.ModuleRepository;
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
class ModuleControllerTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ModuleRepository moduleRepository;

    @Autowired
    private ModuleGroupRepository moduleGroupRepository;

    @Test
    @WithMockUser(authorities = {"MODULES_CREATE"})
    void createSuccess() throws Exception {
        CreateModuleRequest request = new CreateModuleRequest("Module 1", null);

        mockMvc.perform(post("/api/v1/modules/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Module 1"));
    }

    @Test
    @WithMockUser(authorities = {"MODULES_CREATE"})
    void createBadRequest() throws Exception {
        CreateModuleRequest request = new CreateModuleRequest(); // Missing name

        mockMvc.perform(post("/api/v1/modules/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createUnauthorized() throws Exception {
        CreateModuleRequest request = new CreateModuleRequest("Module 1", null);

        mockMvc.perform(post("/api/v1/modules/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(authorities = {"WRONG_AUTHORITY"})
    void createForbidden() throws Exception {
        CreateModuleRequest request = new CreateModuleRequest("Module 1", null);

        mockMvc.perform(post("/api/v1/modules/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = {"MODULES_READ"})
    void getSuccess() throws Exception {
        Module module = new Module();
        module.setName("Module 2");
        moduleRepository.save(module);

        mockMvc.perform(get("/api/v1/modules/" + module.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Module 2"));
    }

    @Test
    @WithMockUser(authorities = {"MODULES_READ"})
    void getNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/modules/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(authorities = {"MODULES_READ"})
    void listSuccess() throws Exception {
        Module module = new Module();
        module.setName("Module 3");
        moduleRepository.save(module);

        mockMvc.perform(get("/api/v1/modules/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].name").exists());
    }

    @Test
    @WithMockUser(authorities = {"MODULES_UPDATE"})
    void updateSuccess() throws Exception {
        Module module = new Module();
        module.setName("Old Module");
        moduleRepository.save(module);

        UpdateModuleRequest request = new UpdateModuleRequest("New Module", null);

        mockMvc.perform(put("/api/v1/modules/" + module.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("New Module"));
    }

    @Test
    @WithMockUser(authorities = {"MODULES_DELETE"})
    void deleteSuccess() throws Exception {
        Module module = new Module();
        module.setName("Delete Module");
        moduleRepository.save(module);

        mockMvc.perform(delete("/api/v1/modules/" + module.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("Deleted"));
    }
}
