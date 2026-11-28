package com.financetracker.features.module.service;

import com.financetracker.BaseIntegrationTest;
import com.financetracker.features.module.model.CreateModuleRequest;
import com.financetracker.features.module.model.Module;
import com.financetracker.features.module.model.ModuleGroup;
import com.financetracker.features.module.model.ModuleResponse;
import com.financetracker.features.module.model.UpdateModuleRequest;
import com.financetracker.features.module.repository.ModuleGroupRepository;
import com.financetracker.features.module.repository.ModuleRepository;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;

@Transactional
class ModuleServiceTest extends BaseIntegrationTest {

    @Autowired
    private ModuleService service;

    @Autowired
    private ModuleRepository moduleRepository;

    @Autowired
    private ModuleGroupRepository moduleGroupRepository;

    @Test
    void testCreateSuccess() {
        ModuleGroup group = new ModuleGroup();
        group.setName("Group A");
        moduleGroupRepository.save(group);

        CreateModuleRequest request = CreateModuleRequest.builder()
                .name("Module A")
                .moduleGroupId(group.getId())
                .build();

        ModuleResponse response = service.create(request);

        assertNotNull(response);
        assertNotNull(response.getId());
        assertEquals("Module A", response.getName());
        assertEquals(group.getId(), response.getModuleGroupId());

        assertTrue(moduleRepository.findById(response.getId()).isPresent());
    }

    @Test
    void testCreateFailedValidation() {
        CreateModuleRequest request = new CreateModuleRequest();

        assertThrows(ConstraintViolationException.class, () -> service.create(request));
    }

    @Test
    void testCreateGroupNotFound() {
        CreateModuleRequest request = CreateModuleRequest.builder()
                .name("Module A")
                .moduleGroupId(999999)
                .build();

        assertThrows(ResponseStatusException.class, () -> service.create(request));
    }

    @Test
    void testGetSuccess() {
        Module module = new Module();
        module.setName("Module B");
        moduleRepository.save(module);

        ModuleResponse response = service.get(module.getId());
        assertNotNull(response);
        assertEquals("Module B", response.getName());
    }

    @Test
    void testGetNotFound() {
        assertThrows(ResponseStatusException.class, () -> service.get(999999));
    }

    @Test
    void testListSuccess() {
        Module module = new Module();
        module.setName("Module List 1");
        moduleRepository.save(module);

        Page<ModuleResponse> responses = service.list(0, 10, "", "id");
        assertTrue(responses.getTotalElements() >= 1);
    }

    @Test
    void testUpdateSuccess() {
        Module module = new Module();
        module.setName("Old Module");
        moduleRepository.save(module);

        UpdateModuleRequest request = UpdateModuleRequest.builder()
                .name("New Module")
                .build();

        ModuleResponse response = service.update(module.getId(), request);

        assertEquals("New Module", response.getName());

        Module updatedModule = moduleRepository.findById(module.getId()).orElse(null);
        assertNotNull(updatedModule);
        assertEquals("New Module", updatedModule.getName());
    }

    @Test
    void testUpdateGroupSuccess() {
        ModuleGroup group = new ModuleGroup();
        group.setName("Group A");
        moduleGroupRepository.save(group);

        Module module = new Module();
        module.setName("Old Module");
        moduleRepository.save(module);

        UpdateModuleRequest request = UpdateModuleRequest.builder()
                .name("New Module")
                .moduleGroupId(group.getId())
                .build();

        service.update(module.getId(), request);

        Module updatedModule = moduleRepository.findById(module.getId()).orElse(null);
        assertNotNull(updatedModule);
        assertNotNull(updatedModule.getModuleGroup());
        assertEquals(group.getId(), updatedModule.getModuleGroup().getId());
    }

    @Test
    void testUpdateNotFound() {
        UpdateModuleRequest request = UpdateModuleRequest.builder()
                .name("New Module")
                .build();

        assertThrows(ResponseStatusException.class, () -> service.update(999999, request));
    }

    @Test
    void testDeleteSuccess() {
        Module module = new Module();
        module.setName("Delete Module");
        moduleRepository.save(module);

        service.delete(module.getId());

        assertFalse(moduleRepository.findById(module.getId()).isPresent());
    }

    @Test
    void testDeleteNotFound() {
        assertThrows(ResponseStatusException.class, () -> service.delete(999999));
    }
}
