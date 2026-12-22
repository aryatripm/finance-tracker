package com.financetracker.features.transaction.service;

import com.financetracker.features.transaction.model.TransactionIntegrationLog;
import com.financetracker.features.transaction.model.TransactionIntegrationLogResponse;
import com.financetracker.features.transaction.repository.TransactionIntegrationLogRepository;
import com.financetracker.features.user.model.User;
import com.financetracker.features.user.repository.UserRepository;
import com.financetracker.util.QueryHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionIntegrationLogService {

    private final TransactionIntegrationLogRepository repository;
    private final QueryHelper<TransactionIntegrationLog> queryHelper;
    private final UserRepository userRepository;

    public Page<TransactionIntegrationLogResponse> list(int page, int size, String filter, String sort, Principal principal) {
        var user = userRepository.findByUsername(principal.getName()).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found")
        );

        Page<TransactionIntegrationLog> logs;
        Pageable pageable = PageRequest.of(page, size, queryHelper.buildSort(sort));
        Specification<TransactionIntegrationLog> spec = queryHelper.buildSpecification(filter, sort);

        spec = spec.and(
                (root, query, criteriaBuilder) ->
                        criteriaBuilder.equal(root.join("user").get("id"), user.getId())
        );

        try {
            logs = repository.findAll(spec, pageable);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }

        List<TransactionIntegrationLogResponse> responses = logs.getContent().stream()
                .map(this::toResponse)
                .toList();

        return new PageImpl<>(responses, pageable, logs.getTotalElements());
    }

    public TransactionIntegrationLog recordLog(
            User user,
            String sender,
            String content,
            String status,
            String integrationName,
            String source,
            Integer transactionId
    ) {
        return repository.save(
                TransactionIntegrationLog.builder()
                        .user(user)
                        .sender(sender)
                        .status(status)
                        .timestamp(LocalDateTime.now())
                        .content(content)
                        .integrationName(integrationName)
                        .source(source)
                        .transactionId(transactionId)
                        .build()
        );
    }

    private TransactionIntegrationLogResponse toResponse(TransactionIntegrationLog entity) {
        return TransactionIntegrationLogResponse.builder()
                .id(entity.getId())
                .timestamp(entity.getTimestamp())
                .sender(entity.getSender())
                .content(entity.getContent())
                .status(entity.getStatus())
                .integrationName(entity.getIntegrationName())
                .source(entity.getSource())
                .transactionId(entity.getTransactionId())
                .userId(entity.getUser() != null ? entity.getUser().getId().toString() : null)
                .build();
    }
}
