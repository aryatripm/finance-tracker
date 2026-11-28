package com.financetracker.features.menu.service;

import com.financetracker.BaseIntegrationTest;
import com.financetracker.features.menu.model.CreateMenuRequest;
import com.financetracker.features.menu.model.Menu;
import com.financetracker.features.menu.model.MenuResponse;
import com.financetracker.features.menu.model.SidebarResponse;
import com.financetracker.features.menu.model.UpdateMenuRequest;
import com.financetracker.features.menu.repository.MenuRepository;
import com.financetracker.features.module.model.Module;
import com.financetracker.features.module.model.ModuleGroup;
import com.financetracker.features.module.model.Permission;
import com.financetracker.features.module.repository.ModuleGroupRepository;
import com.financetracker.features.module.repository.ModuleRepository;
import com.financetracker.features.role.model.Role;
import com.financetracker.features.role.model.RoleModulePermissions;
import com.financetracker.features.role.repository.RoleRepository;
import com.financetracker.features.user.model.User;
import com.financetracker.features.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@Transactional
class MenuServiceTest extends BaseIntegrationTest {

    @Autowired
    private MenuService menuService;

    @Autowired
    private MenuRepository menuRepository;

    @Autowired
    private ModuleRepository moduleRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private ModuleGroupRepository moduleGroupRepository;

    @Autowired
    private UserRepository userRepository;

    private ModuleGroup testModuleGroup;
    private Module testModule;
    private Role testRole;
    private User testUser;
    private Principal testPrincipal;

    @BeforeEach
    void setUp() {
        testModuleGroup = ModuleGroup.builder()
                .name("Test Group " + UUID.randomUUID().toString().substring(0, 8))
                .icon("Folder")
                .dashboardUrl("/test-dashboard")
                .build();
        testModuleGroup = moduleGroupRepository.save(testModuleGroup);

        testModule = Module.builder()
                .name("TEST_MODULE_" + UUID.randomUUID().toString().substring(0, 8))
                .moduleGroup(testModuleGroup)
                .build();
        testModule = moduleRepository.save(testModule);

        testRole = Role.builder()
                .name("TEST_ROLE_" + UUID.randomUUID().toString().substring(0, 8))
                .build();

        RoleModulePermissions rmp = RoleModulePermissions.builder()
                .role(testRole)
                .module(testModule)
                .permissions(Set.of(Permission.READ, Permission.CREATE))
                .build();

        testRole.setModulePermissions(new ArrayList<>(List.of(rmp)));
        testRole = roleRepository.save(testRole);

        testUser = User.builder()
                .id(UUID.randomUUID())
                .username("testuser_" + UUID.randomUUID().toString().substring(0, 8))
                .email(UUID.randomUUID().toString().substring(0, 8) + "@example.com")
                .password("password")
                .roles(Set.of(testRole))
                .build();
        testUser = userRepository.save(testUser);

        testPrincipal = new UsernamePasswordAuthenticationToken(testUser, null, testUser.getAuthorities());
    }

    @Test
    void testCreateMenu_Success() {
        CreateMenuRequest request = CreateMenuRequest.builder()
                .name("New Menu")
                .path("/new-menu")
                .icon("icon")
                .order(1)
                .moduleId(testModule.getId())
                .build();

        MenuResponse response = menuService.create(request);

        assertNotNull(response);
        assertNotNull(response.getId());
        assertEquals("New Menu", response.getName());
        assertEquals("/new-menu", response.getPath());
        assertEquals(1, response.getOrder());

        Menu savedMenu = menuRepository.findById(response.getId()).orElseThrow();
        assertEquals("New Menu", savedMenu.getName());
        assertNotNull(savedMenu.getModule());
        assertEquals(testModule.getId(), savedMenu.getModule().getId());
    }

    @Test
    void testCreateMenu_ValidationFailed() {
        CreateMenuRequest request = CreateMenuRequest.builder()
                .name("") // Blank name
                .build();

        assertThrows(jakarta.validation.ConstraintViolationException.class, () -> menuService.create(request));
    }

    @Test
    void testCreateMenu_ModuleNotFound() {
        CreateMenuRequest request = CreateMenuRequest.builder()
                .name("New Menu")
                .moduleId(999999)
                .build();

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> menuService.create(request));
        assertEquals(404, exception.getStatusCode().value());
    }

    @Test
    void testGetMenu_Success() {
        Menu menu = Menu.builder()
                .name("Test Menu")
                .menuOrder(1)
                .module(testModule)
                .build();
        menu = menuRepository.save(menu);

        MenuResponse response = menuService.get(menu.getId(), testPrincipal);

        assertNotNull(response);
        assertEquals(menu.getId(), response.getId());
        assertEquals("Test Menu", response.getName());
    }

    @Test
    void testGetMenu_GlobalMenu_Success() {
        // Global menu with module == null is accessible by all authenticated users
        Menu menu = Menu.builder()
                .name("Global Menu")
                .menuOrder(1)
                .module(null)
                .build();
        menu = menuRepository.save(menu);

        MenuResponse response = menuService.get(menu.getId(), testPrincipal);

        assertNotNull(response);
        assertEquals(menu.getId(), response.getId());
        assertEquals("Global Menu", response.getName());
    }

    @Test
    void testGetMenu_Forbidden() {
        Module otherModule = Module.builder()
                .name("OTHER_MODULE_" + UUID.randomUUID().toString().substring(0, 8))
                .build();
        otherModule = moduleRepository.save(otherModule);

        Menu menu = Menu.builder()
                .name("Restricted Menu")
                .menuOrder(1)
                .module(otherModule)
                .build();
        Menu savedMenu = menuRepository.save(menu);
        final Principal principal = testPrincipal;

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> menuService.get(savedMenu.getId(), principal));
        assertEquals(403, exception.getStatusCode().value());
    }

    @Test
    void testUpdateMenu_Success() {
        Menu menu = Menu.builder()
                .name("Test Menu")
                .menuOrder(1)
                .module(testModule)
                .build();
        menu = menuRepository.save(menu);

        UpdateMenuRequest request = UpdateMenuRequest.builder()
                .name("Updated Menu")
                .path("/updated")
                .icon("updated-icon")
                .order(2)
                .moduleId(testModule.getId())
                .build();

        MenuResponse response = menuService.update(menu.getId(), request);

        assertNotNull(response);
        assertEquals("Updated Menu", response.getName());
        assertEquals("/updated", response.getPath());
        assertEquals("updated-icon", response.getIcon());
        assertEquals(2, response.getOrder());
    }

    @Test
    void testDeleteMenu_Success() {
        Menu menu = Menu.builder()
                .name("Test Menu")
                .menuOrder(1)
                .module(testModule)
                .build();
        menu = menuRepository.save(menu);

        menuService.delete(menu.getId());

        assertTrue(menuRepository.findById(menu.getId()).isEmpty());
    }

    @Test
    void testListMenus_Success() {
        Menu menu = Menu.builder()
                .name("Test Menu")
                .menuOrder(1)
                .module(testModule)
                .build();
        menuRepository.save(menu);

        Page<MenuResponse> responses = menuService.list(0, 10, "", "id asc", testPrincipal);

        assertNotNull(responses);
        assertTrue(responses.getTotalElements() > 0);
    }

    @Test
    void testListParent_FiltersEmptyModuleGroups() {
        // ModuleGroup A has an accessible menu
        Menu menuA = Menu.builder()
                .name("Accessible Menu")
                .menuOrder(1)
                .module(testModule)
                .build();
        menuRepository.save(menuA);

        // ModuleGroup B has NO accessible menus for this user
        ModuleGroup emptyGroup = moduleGroupRepository.save(ModuleGroup.builder()
                .name("Empty Group " + UUID.randomUUID().toString().substring(0, 8))
                .icon("Empty")
                .build());

        Module restrictedModule = moduleRepository.save(Module.builder()
                .name("RESTRICTED_" + UUID.randomUUID().toString().substring(0, 8))
                .moduleGroup(emptyGroup)
                .build());

        Menu menuB = Menu.builder()
                .name("Inaccessible Menu")
                .menuOrder(2)
                .module(restrictedModule)
                .build();
        menuRepository.save(menuB);

        List<SidebarResponse> sidebars = menuService.listParent(testPrincipal);

        assertNotNull(sidebars);
        // Should contain testModuleGroup
        assertTrue(sidebars.stream().anyMatch(s -> s.getId().equals(testModuleGroup.getId())));
        // Should NOT contain emptyGroup
        assertFalse(sidebars.stream().anyMatch(s -> s.getId().equals(emptyGroup.getId())));
    }

    @Test
    void testCreateMenu_WithParent_Success() {
        Menu parentMenu = menuRepository.save(Menu.builder()
                .name("Parent Menu")
                .menuOrder(1)
                .module(testModule)
                .build());

        CreateMenuRequest request = CreateMenuRequest.builder()
                .name("Child Menu")
                .path("/child")
                .icon("child-icon")
                .order(1)
                .parentId(parentMenu.getId())
                .moduleId(testModule.getId())
                .build();

        MenuResponse response = menuService.create(request);

        assertNotNull(response);
        assertEquals("Child Menu", response.getName());
        assertNotNull(response.getParent());
        assertEquals(parentMenu.getId(), response.getParent().getId());
        assertEquals("Parent Menu", response.getParent().getName());
    }

    @Test
    void testListMenus_IncludesParent() {
        Menu parentMenu = menuRepository.save(Menu.builder()
                .name("Parent Menu")
                .menuOrder(1)
                .module(testModule)
                .build());

        Menu childMenu = menuRepository.save(Menu.builder()
                .name("Child Menu")
                .menuOrder(1)
                .parent(parentMenu)
                .module(testModule)
                .build());

        Page<MenuResponse> responses = menuService.list(0, 10, "", "id asc", testPrincipal);

        assertNotNull(responses);
        MenuResponse childResponse = responses.getContent().stream()
                .filter(m -> m.getId().equals(childMenu.getId()))
                .findFirst()
                .orElse(null);

        assertNotNull(childResponse);
        assertNotNull(childResponse.getParent());
        assertEquals(parentMenu.getId(), childResponse.getParent().getId());
        assertEquals("Parent Menu", childResponse.getParent().getName());
    }

    @Test
    void testUpdateMenu_WithParent_Success() {
        Menu parentMenu = menuRepository.save(Menu.builder()
                .name("Parent Menu")
                .menuOrder(1)
                .module(testModule)
                .build());

        Menu menu = menuRepository.save(Menu.builder()
                .name("Menu Before")
                .menuOrder(1)
                .module(testModule)
                .build());

        UpdateMenuRequest request = UpdateMenuRequest.builder()
                .name("Menu After")
                .parentId(parentMenu.getId())
                .moduleId(testModule.getId())
                .build();

        MenuResponse response = menuService.update(menu.getId(), request);

        assertNotNull(response);
        assertNotNull(response.getParent());
        assertEquals(parentMenu.getId(), response.getParent().getId());
        assertEquals("Parent Menu", response.getParent().getName());
    }
}
