package com.financetracker.features.role.service;

import com.financetracker.BaseIntegrationTest;
import com.financetracker.features.module.model.Module;
import com.financetracker.features.module.repository.ModuleRepository;
import com.financetracker.features.role.model.CreateRoleRequest;
import com.financetracker.features.role.model.Role;
import com.financetracker.features.role.model.RoleResponse;
import com.financetracker.features.role.model.UpdateRoleRequest;
import com.financetracker.features.role.repository.RoleRepository;
import com.financetracker.features.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@Transactional
class RoleServiceTest extends BaseIntegrationTest {

    @Autowired
    private RoleService roleService;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private ModuleRepository moduleRepository;
    
    @Autowired
    private UserRepository userRepository;

    private Module testModule;

    @BeforeEach
    void setUp() {
        testModule = new Module();
        testModule.setName("TEST_MODULE_SVC");
        testModule = moduleRepository.save(testModule);
    }

    @Test
    void testCreateRoleSuccess() {
        CreateRoleRequest request = new CreateRoleRequest();
        request.setName("TEST_ROLE_SVC");
        CreateRoleRequest.ModulePermissionsDto mpDto = new CreateRoleRequest.ModulePermissionsDto();
        mpDto.setModuleId(testModule.getId());
        mpDto.setPermissions(Set.of("READ", "CREATE"));
        request.setModules(List.of(mpDto));

        RoleResponse response = roleService.create(request);

        assertNotNull(response);
        assertEquals("TEST_ROLE_SVC", response.getName());
        assertEquals(1, response.getModules().size());
        
        Role savedRole = roleRepository.findById(response.getId()).orElseThrow();
        assertEquals("TEST_ROLE_SVC", savedRole.getName());
    }

    @Test
    void testCreateRoleInvalidModule() {
        CreateRoleRequest request = new CreateRoleRequest();
        request.setName("TEST_ROLE_SVC");
        CreateRoleRequest.ModulePermissionsDto mpDto = new CreateRoleRequest.ModulePermissionsDto();
        mpDto.setModuleId(9999); // invalid id
        mpDto.setPermissions(Set.of("READ"));
        request.setModules(List.of(mpDto));

        assertThrows(ResponseStatusException.class, () -> roleService.create(request));
    }
    
    @Test
    void testCreateRoleValidationFailed() {
        CreateRoleRequest request = new CreateRoleRequest();
        // missing name
        assertThrows(jakarta.validation.ConstraintViolationException.class, () -> roleService.create(request));
    }
    
    @Test
    void testDeleteAdminRole() {
        Role adminRole = new Role();
        adminRole.setName("Admin");
        adminRole = roleRepository.save(adminRole);
        
        UUID roleId = adminRole.getId();
        assertThrows(ResponseStatusException.class, () -> roleService.delete(roleId));
    }

    @Test
    void testUpdateRole() {
        Role role = new Role();
        role.setName("OLD_NAME_SVC");
        role = roleRepository.save(role);

        UpdateRoleRequest updateReq = new UpdateRoleRequest();
        updateReq.setId(role.getId());
        updateReq.setName("NEW_NAME_SVC");
        updateReq.setModules(List.of());
        
        RoleResponse response = roleService.update(role.getId(), updateReq);
        assertEquals("NEW_NAME_SVC", response.getName());
    }
}
