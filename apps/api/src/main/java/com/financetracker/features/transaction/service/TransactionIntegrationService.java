package com.financetracker.features.transaction.service;

import com.financetracker.features.transaction.model.TransactionIntegration;
import com.financetracker.features.transaction.model.TransactionIntegrationResponse;
import com.financetracker.features.transaction.model.UpdateTransactionIntegrationStatusRequest;
import com.financetracker.features.transaction.repository.TransactionIntegrationRepository;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class TransactionIntegrationService {

    private static final Set<String> ALLOWED_MANUAL_STATUSES = Set.of("ACTIVE", "PAUSED");

    private final TransactionIntegrationRepository repository;
    private final UserRepository userRepository;
    private final QueryHelper<TransactionIntegration> queryHelper;
    private final ValidationService validationService;

    public Page<TransactionIntegrationResponse> list(int page, int size, String filter, String sort, Principal principal) {
        User user = resolveUser(principal);

        Page<TransactionIntegration> integrations;
        Pageable pageable = PageRequest.of(page, size, queryHelper.buildSort(sort));
        Specification<TransactionIntegration> spec = queryHelper.buildSpecification(filter, sort);

        spec = spec.and(
                (root, query, criteriaBuilder) ->
                        criteriaBuilder.equal(root.join("user").get("id"), user.getId())
        );

        try {
            integrations = repository.findAll(spec, pageable);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }

        List<TransactionIntegrationResponse> responses = integrations.getContent().stream()
                .map(this::toResponse)
                .toList();

        return new PageImpl<>(responses, pageable, integrations.getTotalElements());
    }

    @Transactional
    public TransactionIntegrationResponse updateStatus(Integer id, UpdateTransactionIntegrationStatusRequest request, Principal principal) {
        validationService.validate(request);
        String normalizedStatus = request.getStatus().trim().toUpperCase();
        if (!ALLOWED_MANUAL_STATUSES.contains(normalizedStatus)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Status must be ACTIVE or PAUSED");
        }

        User user = resolveUser(principal);
        TransactionIntegration entity = findOwnedIntegration(id, user);

        entity.setStatus(normalizedStatus);
        if ("ACTIVE".equals(normalizedStatus)) {
            entity.setVerificationUrl(null);
            entity.setLastErrorMessage(null);
        }

        TransactionIntegration saved = repository.save(entity);
        return toResponse(saved);
    }

    @Transactional
    public void delete(Integer id, Principal principal) {
        User user = resolveUser(principal);
        TransactionIntegration entity = findOwnedIntegration(id, user);
        repository.delete(entity);
    }

    public boolean isIntegrationPaused(User user, String integrationName) {
        TransactionIntegration existing = repository.findByIntegrationNameAndUser_Id(integrationName, user.getId());
        return existing != null && "PAUSED".equalsIgnoreCase(existing.getStatus());
    }

    @Transactional
    public TransactionIntegration upsertIntegration(
            User user,
            String integrationName,
            String channel,
            String displayName,
            String status,
            String verificationUrl,
            String lastErrorMessage,
            boolean incrementSyncedCount
    ) {
        TransactionIntegration existing = repository.findByIntegrationNameAndUser_Id(integrationName, user.getId());
        LocalDateTime now = LocalDateTime.now();

        if (existing != null) {
            if (channel != null && !channel.isBlank()) {
                existing.setChannel(channel);
            }
            if (displayName != null && !displayName.isBlank()) {
                existing.setDisplayName(displayName);
            }
            existing.setStatus(status);
            existing.setVerificationUrl(verificationUrl);
            existing.setLastErrorMessage(lastErrorMessage);
            if (incrementSyncedCount) {
                int currentCount = existing.getSyncedCount() != null ? existing.getSyncedCount() : 0;
                existing.setSyncedCount(currentCount + 1);
                existing.setLastSyncedAt(now);
            }
            return repository.save(existing);
        }

        TransactionIntegration created = TransactionIntegration.builder()
                .user(user)
                .integrationName(integrationName)
                .channel(channel != null ? channel : "EMAIL_FORWARD")
                .displayName(displayName != null ? displayName : integrationName)
                .status(status)
                .verificationUrl(verificationUrl)
                .lastErrorMessage(lastErrorMessage)
                .integrationDate(now)
                .lastSyncedAt(incrementSyncedCount ? now : null)
                .syncedCount(incrementSyncedCount ? 1 : 0)
                .build();
        return repository.save(created);
    }

    private TransactionIntegration findOwnedIntegration(Integer id, User user) {
        TransactionIntegration entity = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction integration not found"));

        if (entity.getUser() == null || !entity.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have permission to access this integration");
        }
        return entity;
    }

    private User resolveUser(Principal principal) {
        if (principal == null || principal.getName() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");
        }
        return userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    private TransactionIntegrationResponse toResponse(TransactionIntegration entity) {
        return TransactionIntegrationResponse.builder()
                .id(entity.getId())
                .integrationName(entity.getIntegrationName())
                .channel(entity.getChannel())
                .displayName(entity.getDisplayName())
                .status(entity.getStatus())
                .verificationUrl(entity.getVerificationUrl())
                .lastErrorMessage(entity.getLastErrorMessage())
                .integrationDate(entity.getIntegrationDate())
                .lastSyncedAt(entity.getLastSyncedAt())
                .syncedCount(entity.getSyncedCount())
                .userId(entity.getUser() != null ? entity.getUser().getId().toString() : null)
                .build();
    }
}
