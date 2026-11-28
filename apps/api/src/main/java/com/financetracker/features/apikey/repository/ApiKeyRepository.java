package com.financetracker.features.apikey.repository;

import com.financetracker.features.apikey.model.ApiKey;
import com.financetracker.features.user.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface ApiKeyRepository extends JpaRepository<ApiKey, Integer>, JpaSpecificationExecutor<ApiKey> {
    Optional<ApiKey> findByApiKey(String apiKey);
    Optional<ApiKey> findByApiKeyIgnoreCase(String apiKey);
    boolean existsByUserAndRevokedFalse(User user);
    boolean existsByUser(User user);
    Optional<ApiKey> findByUserAndRevokedFalse(User user);
}
