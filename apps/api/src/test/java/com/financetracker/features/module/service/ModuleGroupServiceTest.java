package com.financetracker.features.module.service;

import com.financetracker.BaseIntegrationTest;
import com.financetracker.features.module.model.CreateModuleGroupRequest;
import com.financetracker.features.module.model.ModuleGroup;
import com.financetracker.features.module.model.ModuleGroupResponse;
import com.financetracker.features.module.model.UpdateModuleGroupRequest;
import com.financetracker.features.module.repository.ModuleGroupRepository;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;

@Transactional
class ModuleGroupServiceTest extends BaseIntegrationTest {

    @Autowired
    private ModuleGroupService service;

    @Autowired
    private ModuleGroupRepository repository;

    @Test
    void testCreateSuccess() {
        CreateModuleGroupRequest request = CreateModuleGroupRequest.builder()
                .name("Group A")
                .icon("icon-a")
                .dashboardUrl("/dashboard-a")
                .build();

        ModuleGroupResponse response = service.create(request);

        assertNotNull(response);
        assertNotNull(response.getId());
        assertEquals("Group A", response.getName());
        assertEquals("icon-a", response.getIcon());
        assertEquals("/dashboard-a", response.getDashboardUrl());

        assertTrue(repository.findById(response.getId()).isPresent());
    }

    @Test
    void testCreateFailedValidation() {
        CreateModuleGroupRequest request = new CreateModuleGroupRequest(); // Missing name

        assertThrows(ConstraintViolationException.class, () -> service.create(request));
    }

    @Test
    void testGetSuccess() {
        ModuleGroup group = new ModuleGroup();
        group.setName("Group B");
        repository.save(group);

        ModuleGroupResponse response = service.get(group.getId());
        assertNotNull(response);
        assertEquals("Group B", response.getName());
    }

    @Test
    void testGetNotFound() {
        assertThrows(ResponseStatusException.class, () -> service.get(999999));
    }

    @Test
    void testListSuccess() {
        ModuleGroup group1 = new ModuleGroup();
        group1.setName("Group List 1");
        repository.save(group1);
        
        ModuleGroup group2 = new ModuleGroup();
        group2.setName("Group List 2");
        repository.save(group2);

        Page<ModuleGroupResponse> responses = service.list(0, 10, "", "id");
        assertTrue(responses.getTotalElements() >= 2);
    }

    @Test
    void testUpdateSuccess() {
        ModuleGroup group = new ModuleGroup();
        group.setName("Old Group");
        repository.save(group);

        UpdateModuleGroupRequest request = UpdateModuleGroupRequest.builder()
                .name("New Group")
                .icon("new-icon")
                .build();

        ModuleGroupResponse response = service.update(group.getId(), request);

        assertEquals("New Group", response.getName());
        assertEquals("new-icon", response.getIcon());

        ModuleGroup updatedGroup = repository.findById(group.getId()).orElse(null);
        assertNotNull(updatedGroup);
        assertEquals("New Group", updatedGroup.getName());
        assertEquals("new-icon", updatedGroup.getIcon());
    }

    @Test
    void testUpdateNotFound() {
        UpdateModuleGroupRequest request = UpdateModuleGroupRequest.builder()
                .name("New Group")
                .build();

        assertThrows(ResponseStatusException.class, () -> service.update(999999, request));
    }

    @Test
    void testDeleteSuccess() {
        ModuleGroup group = new ModuleGroup();
        group.setName("Delete Group");
        repository.save(group);

        service.delete(group.getId());

        assertFalse(repository.findById(group.getId()).isPresent());
    }

    @Test
    void testDeleteNotFound() {
        assertThrows(ResponseStatusException.class, () -> service.delete(999999));
    }
}
