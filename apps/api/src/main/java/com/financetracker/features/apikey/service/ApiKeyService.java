package com.financetracker.features.apikey.service;

import com.financetracker.features.apikey.model.ApiKeyResponse;
import com.financetracker.features.apikey.model.ApiKey;
import com.financetracker.features.apikey.model.CreateApiKeyRequest;
import com.financetracker.features.apikey.repository.ApiKeyRepository;
import com.financetracker.features.user.model.User;
import com.financetracker.features.user.repository.UserRepository;
import com.financetracker.util.QueryHelper;
import com.financetracker.util.ValidationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.financetracker.features.audit.aspect.Audited;
import com.financetracker.features.audit.model.AuditAction;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@RequiredArgsConstructor
public class ApiKeyService {

    private final ValidationService validationService;
    private final ApiKeyRepository apiKeyRepository;
    private final UserRepository userRepository;
    private final QueryHelper<ApiKey> queryHelper;

    private final SecureRandom secureRandom = new SecureRandom();

    private String generateKey() {
        byte[] bytes = new byte[16];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    @Audited(entityName = "API_KEY", action = AuditAction.CREATE)
    @Transactional
    public ApiKeyResponse create(CreateApiKeyRequest request, Authentication authentication) {
        validationService.validate(request);

        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "User not found"));

        if (apiKeyRepository.existsByUserAndRevokedFalse(user)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User already has an active API key");
        }

        return toApiKeyResponse(saveNewApiKey(user, request.getName()));
    }

    @Audited(entityName = "API_KEY", action = AuditAction.UPDATE)
    @Transactional
    public ApiKeyResponse rotate(CreateApiKeyRequest request, Principal principal) {
        validationService.validate(request);

        User user = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "User not found"));

        apiKeyRepository.findByUserAndRevokedFalse(user).ifPresent(existing -> {
            existing.setRevoked(true);
            apiKeyRepository.save(existing);
        });

        return toApiKeyResponse(saveNewApiKey(user, request.getName()));
    }

    private ApiKey saveNewApiKey(User user, String name) {
        String key = generateKey();
        ApiKey apiKey = ApiKey.builder()
                .apiKey(key)
                .name(name.trim())
                .revoked(false)
                .user(user)
                .build();
        return apiKeyRepository.save(apiKey);
    }

    public ApiKeyResponse get(Principal principal) {
        User currentUser = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "User not found"));

        ApiKey apiKey = apiKeyRepository.findByUserAndRevokedFalse(currentUser)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Api Key not found"));

        return toApiKeyResponse(apiKey);
    }

    public Page<ApiKeyResponse> list(int page, int size, String filter, String sort, Principal principal) {
        var user = userRepository.findByUsername(principal.getName()).orElseThrow(
                () -> new ResponseStatusException(NOT_FOUND, "User not found")
        );

        Page<ApiKey> apiKey;
        Pageable pageable = PageRequest.of(page, size, queryHelper.buildSort(sort));
        Specification<ApiKey> spec = queryHelper.buildSpecification(filter, sort);
        spec = spec.and(
                (root, query, criteriaBuilder) ->
                        criteriaBuilder.equal(root.join("user").get("id"), user.getId())
        );
        try {
            apiKey = apiKeyRepository.findAll(spec, pageable);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
        List<ApiKeyResponse> apiKeyResponses = apiKey.getContent().stream()
                .map(this::toApiKeyResponse)
                .toList();
        return new PageImpl<>(apiKeyResponses, pageable, apiKey.getTotalElements());
    }

    @Audited(entityName = "API_KEY", action = AuditAction.UPDATE)
    @Transactional
    public void revoke(String apiKeyValue, Principal principal) {
        ApiKey apiKey = apiKeyRepository.findByApiKey(apiKeyValue)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Api Key not found"));

        User currentUser = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "User not found"));

        if (!apiKey.getUser().getId().equals(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have permission to access this api key");
        }

        apiKey.setRevoked(true);
        apiKeyRepository.save(apiKey);
    }

    public Optional<ApiKey> findByKey(String key) {
        return apiKeyRepository.findByApiKey(key);
    }

    public Optional<ApiKey> findByKeyIgnoreCase(String key) {
        return apiKeyRepository.findByApiKeyIgnoreCase(key);
    }

    private ApiKeyResponse toApiKeyResponse(ApiKey apiKey) {
        return ApiKeyResponse.builder()
                .id(apiKey.getId())
                .apiKey(apiKey.getApiKey())
                .name(apiKey.getName())
                .revoked(apiKey.isRevoked())
                .build();
    }
}
