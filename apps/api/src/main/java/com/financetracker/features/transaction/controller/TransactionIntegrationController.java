package com.financetracker.features.transaction.controller;

import com.financetracker.features.transaction.model.TransactionIntegrationResponse;
import com.financetracker.features.transaction.model.UpdateTransactionIntegrationStatusRequest;
import com.financetracker.features.transaction.service.TransactionIntegrationService;
import com.financetracker.util.PagingResponse;
import com.financetracker.util.WebResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/transactions/integrations")
@RequiredArgsConstructor
public class TransactionIntegrationController {

    private final TransactionIntegrationService transactionIntegrationService;

    @PreAuthorize("hasAuthority('TRANSACTIONS_READ') or hasRole('ADMIN')")
    @GetMapping(path = "/", produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<List<TransactionIntegrationResponse>> list(@RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
                                                                  @RequestParam(value = "size", required = false, defaultValue = "10") Integer size,
                                                                  @RequestParam(value = "filter", required = false, defaultValue = "") String filter,
                                                                  @RequestParam(value = "sort", required = false, defaultValue = "id desc") String sort,
                                                                  Principal principal) {
        Page<TransactionIntegrationResponse> responses = transactionIntegrationService.list(page, size, filter, sort, principal);
        return WebResponse.<List<TransactionIntegrationResponse>>builder()
                .data(responses.getContent())
                .paging(PagingResponse.builder()
                        .currentPage(responses.getNumber())
                        .totalPage(responses.getTotalPages())
                        .size(responses.getSize())
                        .totalItem(responses.getTotalElements())
                        .build())
                .build();
    }

    @PreAuthorize("hasAuthority('TRANSACTIONS_UPDATE') or hasRole('ADMIN')")
    @PatchMapping(path = "/{id}/status", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<TransactionIntegrationResponse> updateStatus(@PathVariable Integer id,
                                                                      @Valid @RequestBody UpdateTransactionIntegrationStatusRequest request,
                                                                      Principal principal) {
        TransactionIntegrationResponse response = transactionIntegrationService.updateStatus(id, request, principal);
        return WebResponse.<TransactionIntegrationResponse>builder()
                .data(response)
                .build();
    }

    @PreAuthorize("hasAuthority('TRANSACTIONS_DELETE') or hasRole('ADMIN')")
    @DeleteMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<String> delete(@PathVariable Integer id, Principal principal) {
        transactionIntegrationService.delete(id, principal);
        return WebResponse.<String>builder()
                .data("Transaction integration deleted")
                .build();
    }
}
