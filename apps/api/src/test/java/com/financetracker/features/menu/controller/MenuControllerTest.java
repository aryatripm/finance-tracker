package com.financetracker.features.menu.controller;

import com.financetracker.BaseIntegrationTest;
import com.financetracker.features.menu.model.Menu;
import com.financetracker.features.menu.repository.MenuRepository;
import com.financetracker.features.role.model.Role;
import com.financetracker.features.role.repository.RoleRepository;
import com.financetracker.features.user.model.User;
import com.financetracker.features.user.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Transactional
class MenuControllerTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MenuRepository menuRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    private Role testRole;
    private User testUser;
    private Menu testMenu;

    @BeforeEach
    void setUp() {
        testRole = roleRepository.findAll().stream()
                .filter(r -> "ADMIN".equals(r.getName()))
                .findFirst()
                .orElseGet(() -> {
                    Role r = new Role();
                    r.setName("ADMIN");
                    return roleRepository.save(r);
                });

        testUser = new User();
        testUser.setId(UUID.randomUUID());
        testUser.setUsername("testuser_" + UUID.randomUUID().toString().substring(0, 8));
        testUser.setEmail(UUID.randomUUID().toString().substring(0, 8) + "@example.com");
        testUser.setPassword("password");
        testUser.setRoles(java.util.Set.of(testRole));
        testUser = userRepository.save(testUser);

        testMenu = Menu.builder()
                .name("Test Menu")
                .path("/test")
                .icon("test-icon")
                .menuOrder(1)
                .build();
        testMenu = menuRepository.save(testMenu);
    }

    @Test
    void testCreateMenu_Success() throws Exception {
        String requestJson = """
                {
                  "name": "New Menu",
                  "path": "/new",
                  "icon": "new-icon",
                  "order": 2
                }
                """;

        mockMvc.perform(post("/api/v1/menus/")
                        .with(SecurityMockMvcRequestPostProcessors.user(testUser))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name", is("New Menu")))
                .andExpect(jsonPath("$.data.path", is("/new")))
                .andExpect(jsonPath("$.data.order", is(2)));
    }

    @Test
    void testCreateMenu_BadRequest_BlankName() throws Exception {
        String requestJson = """
                {
                  "name": ""
                }
                """;

        mockMvc.perform(post("/api/v1/menus/")
                        .with(SecurityMockMvcRequestPostProcessors.user(testUser))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testCreateMenu_Unauthorized() throws Exception {
        String requestJson = """
                {
                  "name": "New Menu"
                }
                """;

        mockMvc.perform(post("/api/v1/menus/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testGetMenu_Success() throws Exception {
        mockMvc.perform(get("/api/v1/menus/" + testMenu.getId())
                        .with(SecurityMockMvcRequestPostProcessors.user(testUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name", is("Test Menu")));
    }

    @Test
    void testGetMenu_NotFound() throws Exception {
        mockMvc.perform(get("/api/v1/menus/999999")
                        .with(SecurityMockMvcRequestPostProcessors.user(testUser)))
                .andExpect(status().isNotFound()); 
    }

    @Test
    void testListMenus_Success() throws Exception {
        mockMvc.perform(get("/api/v1/menus/")
                        .with(SecurityMockMvcRequestPostProcessors.user(testUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void testUpdateMenu_Success() throws Exception {
        String requestJson = """
                {
                  "name": "Updated Menu"
                }
                """;

        mockMvc.perform(put("/api/v1/menus/" + testMenu.getId())
                        .with(SecurityMockMvcRequestPostProcessors.user(testUser))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name", is("Updated Menu")));
    }

    @Test
    void testDeleteMenu_Success() throws Exception {
        mockMvc.perform(delete("/api/v1/menus/" + testMenu.getId())
                        .with(SecurityMockMvcRequestPostProcessors.user(testUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", is("Deleted")));
    }

    @Test
    void testListMenus_WithParent_ReturnsParentInJson() throws Exception {
        Menu childMenu = Menu.builder()
                .name("Child Menu")
                .path("/child")
                .icon("child-icon")
                .menuOrder(2)
                .parent(testMenu)
                .build();
        menuRepository.save(childMenu);

        mockMvc.perform(get("/api/v1/menus?size=100")
                        .with(SecurityMockMvcRequestPostProcessors.user(testUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[?(@.name == 'Child Menu')].parent.id", hasItem(testMenu.getId())))
                .andExpect(jsonPath("$.data[?(@.name == 'Child Menu')].parent.name", hasItem("Test Menu")));
    }

    @Test
    void testCreateMenu_WithParent_ReturnsParentInJson() throws Exception {
        String requestJson = String.format("""
                {
                  "name": "New Child Menu",
                  "path": "/new-child",
                  "icon": "child-icon",
                  "order": 3,
                  "parentId": %d
                }
                """, testMenu.getId());

        mockMvc.perform(post("/api/v1/menus")
                        .with(SecurityMockMvcRequestPostProcessors.user(testUser))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name", is("New Child Menu")))
                .andExpect(jsonPath("$.data.parent.id", is(testMenu.getId())))
                .andExpect(jsonPath("$.data.parent.name", is("Test Menu")));
    }
}
