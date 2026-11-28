package com.financetracker.features.transaction.service;

import com.financetracker.features.transaction.model.Transaction;
import com.financetracker.features.transaction.model.TransactionResponse;
import com.financetracker.features.transaction.model.TransactionIntegration;
import com.financetracker.features.transaction.model.TransactionIntegrationResponse;
import com.financetracker.features.transaction.repository.TransactionIntegrationRepository;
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

import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionIntegrationService {

    private final TransactionIntegrationRepository repository;
    private final QueryHelper<TransactionIntegration> queryHelper;

    public Page<TransactionIntegrationResponse> list(int page, int size, String filter, String sort) {
        Page<TransactionIntegration> integrations;
        Pageable pageable = PageRequest.of(page, size, queryHelper.buildSort(sort));
        Specification<TransactionIntegration> spec = queryHelper.buildSpecification(filter, sort);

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

    private TransactionIntegrationResponse toResponse(TransactionIntegration entity) {
        return TransactionIntegrationResponse.builder()
                .id(entity.getId())
                .integrationName(entity.getIntegrationName())
                .status(entity.getStatus())
                .integrationDate(entity.getIntegrationDate())
                .userId(entity.getUser().getId().toString())
                .build();
    }
}
