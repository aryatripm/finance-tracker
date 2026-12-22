package com.financetracker.features.apikey.service;

import com.financetracker.features.apikey.model.ApiKey;
import com.financetracker.features.apikey.model.ApiKeyResponse;
import com.financetracker.features.apikey.model.CreateApiKeyRequest;
import com.financetracker.features.apikey.repository.ApiKeyRepository;
import com.financetracker.features.user.model.User;
import com.financetracker.features.user.repository.UserRepository;
import com.financetracker.util.QueryHelper;
import com.financetracker.util.ValidationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApiKeyServiceUnitTest {

    @Mock
    private ValidationService validationService;

    @Mock
    private ApiKeyRepository apiKeyRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private QueryHelper<ApiKey> queryHelper;

    @InjectMocks
    private ApiKeyService service;

    private User testUser;
    private UsernamePasswordAuthenticationToken auth;

    @BeforeEach
    void setUp() {
        testUser = User.builder().id(UUID.randomUUID()).username("alice").email("alice@example.com").build();
        auth = new UsernamePasswordAuthenticationToken("alice", null);
    }

    @Test
    void create_enforcesSingleActiveKeyPerUser() {
        CreateApiKeyRequest request = new CreateApiKeyRequest();
        request.setName("Integration");

        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(testUser));
        when(apiKeyRepository.existsByUserAndRevokedFalse(testUser)).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.create(request, auth));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(apiKeyRepository, never()).save(any());
    }

    @Test
    void rotate_revokesExistingKeyAndCreatesNewOne() {
        ApiKey existing = ApiKey.builder().id(1).apiKey("old-key").name("Old").revoked(false).user(testUser).build();
        CreateApiKeyRequest request = new CreateApiKeyRequest();
        request.setName("Rotated Key");

        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(testUser));
        when(apiKeyRepository.findByUserAndRevokedFalse(testUser)).thenReturn(Optional.of(existing));
        when(apiKeyRepository.save(any(ApiKey.class))).thenAnswer(inv -> inv.getArgument(0));

        ApiKeyResponse response = service.rotate(request, (Principal) auth);

        assertTrue(existing.isRevoked());
        assertEquals("Rotated Key", response.getName());
        assertNotNull(response.getApiKey());
        assertNotEquals("old-key", response.getApiKey());
        verify(apiKeyRepository, times(2)).save(any(ApiKey.class));
    }

    @Test
    void get_worksWithGenericPrincipalWithoutAuthenticationCast() {
        Principal genericPrincipal = () -> "alice";
        ApiKey active = ApiKey.builder().id(2).apiKey("active-123").name("Key").revoked(false).user(testUser).build();

        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(testUser));
        when(apiKeyRepository.findByUserAndRevokedFalse(testUser)).thenReturn(Optional.of(active));

        ApiKeyResponse response = service.get(genericPrincipal);
        assertEquals("active-123", response.getApiKey());
    }
}
