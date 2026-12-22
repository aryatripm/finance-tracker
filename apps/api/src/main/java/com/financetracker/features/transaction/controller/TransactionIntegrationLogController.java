package com.financetracker.features.transaction.controller;

import com.financetracker.features.transaction.model.TransactionIntegrationLogResponse;
import com.financetracker.features.transaction.service.TransactionIntegrationLogService;
import com.financetracker.util.PagingResponse;
import com.financetracker.util.WebResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/transactions/integrations/logs")
@RequiredArgsConstructor
public class TransactionIntegrationLogController {

    private final TransactionIntegrationLogService transactionIntegrationLogService;

    @PreAuthorize("hasAuthority('TRANSACTIONS_READ') or hasRole('ADMIN')")
    @GetMapping(path = "/", produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<List<TransactionIntegrationLogResponse>> list(@RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
                                                                     @RequestParam(value = "size", required = false, defaultValue = "10") Integer size,
                                                                     @RequestParam(value = "filter", required = false, defaultValue = "") String filter,
                                                                     @RequestParam(value = "sort", required = false, defaultValue = "id desc") String sort,
                                                                     Principal principal) {
        Page<TransactionIntegrationLogResponse> responses = transactionIntegrationLogService.list(page, size, filter, sort, principal);
        return WebResponse.<List<TransactionIntegrationLogResponse>>builder()
                .data(responses.getContent())
                .paging(PagingResponse.builder()
                        .currentPage(responses.getNumber())
                        .totalPage(responses.getTotalPages())
                        .size(responses.getSize())
                        .totalItem(responses.getTotalElements())
                        .build())
                .build();
    }
}
