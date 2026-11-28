package com.financetracker.features.user.service;

import com.financetracker.BaseIntegrationTest;
import com.financetracker.features.auth.model.RegisterRequest;
import com.financetracker.features.role.model.Role;
import com.financetracker.features.role.repository.RoleRepository;
import com.financetracker.features.user.model.User;
import com.financetracker.features.user.model.UserResponse;
import com.financetracker.features.user.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

import org.springframework.transaction.annotation.Transactional;

@Transactional
class UserServiceTest extends BaseIntegrationTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @BeforeEach
    void setUp() {
        if (roleRepository.findByName("ADMIN").isEmpty()) {
            Role adminRole = new Role();
            adminRole.setId(UUID.randomUUID());
            adminRole.setName("ADMIN");
            roleRepository.save(adminRole);
        }
    }

    @Test
    void testRegisterUser_Success() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("newuser");
        request.setEmail("newuser@example.com");
        request.setPassword("password123");

        userService.register(request);

        User savedUser = userRepository.findByUsername("newuser").orElse(null);
        assertNotNull(savedUser);
        assertEquals("newuser@example.com", savedUser.getEmail());
        assertTrue(savedUser.getRoles().stream().anyMatch(r -> r.getName().equals("ADMIN")));
    }

    @Test
    void testRegisterUser_DuplicateUsername_ThrowsException() {
        User existingUser = new User();
        existingUser.setId(UUID.randomUUID());
        existingUser.setUsername("existinguser");
        existingUser.setEmail("existing@example.com");
        existingUser.setPassword("password");
        userRepository.save(existingUser);

        RegisterRequest request = new RegisterRequest();
        request.setUsername("existinguser");
        request.setEmail("new@example.com");
        request.setPassword("password123");

        assertThrows(ResponseStatusException.class, () -> userService.register(request));
    }

    @Test
    void testGetUser_Success() {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setPassword("password");
        userRepository.save(user);

        UserResponse response = userService.get("testuser");

        assertNotNull(response);
        assertEquals("testuser", response.getUsername());
    }

    @Test
    void testGetUser_NotFound_ThrowsException() {
        assertThrows(ResponseStatusException.class, () -> userService.get("nonexistent"));
    }

    @Test
    void testDeleteUser_Success() {
        User user = new User();
        UUID userId = UUID.randomUUID();
        user.setId(userId);
        user.setUsername("tobedeleted");
        user.setEmail("delete@example.com");
        user.setPassword("password");
        userRepository.save(user);

        userService.delete(userId);

        assertFalse(userRepository.findById(userId).isPresent());
    }
}
