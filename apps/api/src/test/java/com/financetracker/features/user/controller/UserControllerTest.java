package com.financetracker.features.user.controller;

import com.financetracker.BaseIntegrationTest;
import com.financetracker.features.user.model.User;
import com.financetracker.features.user.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.springframework.transaction.annotation.Transactional;

@Transactional
class UserControllerTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Test
    @WithMockUser(authorities = {"USERS_READ"})
    void testFindAllUsers_Success() throws Exception {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setPassword("password");
        userRepository.save(user);

        mockMvc.perform(get("/api/v1/users/")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(3)))
                .andExpect(jsonPath("$.data[*].username", hasItem("testuser")))
                .andExpect(jsonPath("$.data[*].email", hasItem("test@example.com")));
    }

    @Test
    @WithMockUser(roles = {"USER"}) // Users without USERS_READ or ADMIN role
    void testFindAllUsers_Forbidden() throws Exception {
        mockMvc.perform(get("/api/v1/users/")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = {"USERS_READ"})
    void testFindByUsername_Success() throws Exception {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername("john_doe");
        user.setEmail("john@example.com");
        user.setPassword("password");
        userRepository.save(user);

        mockMvc.perform(get("/api/v1/users/john_doe")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username", is("john_doe")))
                .andExpect(jsonPath("$.data.email", is("john@example.com")));
    }

    @Test
    @WithMockUser(authorities = {"USERS_READ"})
    void testFindByUsername_NotFound() throws Exception {
        mockMvc.perform(get("/api/v1/users/unknown_user")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest()); // Or whatever status your global exception handler returns
    }

    @Test
    @WithMockUser(authorities = {"USERS_DELETE"})
    void testDeleteUser_Success() throws Exception {
        User user = new User();
        UUID userId = UUID.randomUUID();
        user.setId(userId);
        user.setUsername("tobedeleted");
        user.setEmail("delete@example.com");
        user.setPassword("password");
        userRepository.save(user);

        mockMvc.perform(delete("/api/v1/users/" + userId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", is("OK")));
    }
}
