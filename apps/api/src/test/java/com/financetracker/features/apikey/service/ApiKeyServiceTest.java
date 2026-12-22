package com.financetracker.features.apikey.service;

import com.financetracker.BaseIntegrationTest;
import com.financetracker.features.apikey.model.ApiKeyResponse;
import com.financetracker.features.apikey.model.CreateApiKeyRequest;
import com.financetracker.features.role.model.Role;
import com.financetracker.features.role.repository.RoleRepository;
import com.financetracker.features.user.model.User;
import com.financetracker.features.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@Transactional
class ApiKeyServiceTest extends BaseIntegrationTest {

    @Autowired
    private ApiKeyService service;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    private User testUser;
    private UsernamePasswordAuthenticationToken auth;

    @BeforeEach
    void setUp() {
        Role role = roleRepository.save(Role.builder().name("API_KEY_TEST_" + UUID.randomUUID()).build());
        testUser = userRepository.save(User.builder()
                .id(UUID.randomUUID())
                .username("apikey_svc_" + UUID.randomUUID())
                .email("apikey_svc_" + UUID.randomUUID() + "@example.com")
                .password("password")
                .roles(Set.of(role))
                .build());
        auth = new UsernamePasswordAuthenticationToken(testUser.getUsername(), null);
    }

    @Test
    void createEnforcesSingleActiveKey_andRotateReplacesIt() {
        CreateApiKeyRequest req = new CreateApiKeyRequest();
        req.setName("Primary Key");

        ApiKeyResponse first = service.create(req, auth);
        assertNotNull(first.getApiKey());

        assertThrows(ResponseStatusException.class, () -> service.create(req, auth));

        CreateApiKeyRequest rotateReq = new CreateApiKeyRequest();
        rotateReq.setName("Rotated Key");
        ApiKeyResponse rotated = service.rotate(rotateReq, auth);

        assertNotNull(rotated.getApiKey());
        assertNotEquals(first.getApiKey(), rotated.getApiKey());
        assertEquals(rotated.getApiKey(), service.get(auth).getApiKey());
    }
}
