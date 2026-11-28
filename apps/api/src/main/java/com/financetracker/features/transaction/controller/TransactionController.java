package com.financetracker.features.transaction.controller;

import com.financetracker.features.transaction.model.*;
import com.financetracker.features.transaction.service.TransactionService;
import com.financetracker.util.PagingResponse;
import com.financetracker.util.WebResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PreAuthorize("hasAuthority('TRANSACTIONS_CREATE') or hasRole('ADMIN')")
    @PostMapping(path = "/", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<TransactionResponse> createTransaction(@RequestBody CreateTransactionRequest request, Principal user) {
        TransactionResponse response = transactionService.create(request, user);
        return WebResponse.<TransactionResponse>builder().data(response).build();
    }

    @PreAuthorize("hasAuthority('TRANSACTIONS_CREATE') or hasRole('ADMIN')")
    @PostMapping(path = "/bulk", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<List<TransactionResponse>> createTransactionBulk(@RequestBody CreateBulkTransactionRequest request, Principal user) {
        List<TransactionResponse> response = transactionService.createBulk(request, user);
        return WebResponse.<List<TransactionResponse>>builder().data(response).build();
    }

    @PreAuthorize("hasAuthority('TRANSACTIONS_READ') or hasRole('ADMIN')")
    @GetMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<TransactionResponse> getTransaction(@PathVariable Integer id, Principal user) {
        TransactionResponse response = transactionService.get(id, user);
        return WebResponse.<TransactionResponse>builder().data(response).build();
    }

    @PreAuthorize("hasAuthority('TRANSACTIONS_READ') or hasRole('ADMIN')")
    @GetMapping(path = "/", produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<List<TransactionResponse>> listTransaction(@RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
                                                                  @RequestParam(value = "size", required = false, defaultValue = "10") Integer size,
                                                                  @RequestParam(value = "filter", required = false, defaultValue = "") String filter,
                                                                  @RequestParam(value = "sort", required = false, defaultValue = "id") String sort,
                                                                  Principal user) {
        Page<TransactionResponse> responses = transactionService.list(page, size, filter, sort, user);
        return WebResponse.<List<TransactionResponse>>builder()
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
    @PutMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<TransactionResponse> updateTransaction(@PathVariable Integer id, @RequestBody UpdateTransactionRequest request, Principal user) {
        TransactionResponse response = transactionService.update(id, request, user);
        return WebResponse.<TransactionResponse>builder().data(response).build();
    }

    @PreAuthorize("hasAuthority('TRANSACTIONS_DELETE') or hasRole('ADMIN')")
    @DeleteMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<String> deleteTransaction(@PathVariable Integer id, Principal user) {
        transactionService.delete(id, user);
        return WebResponse.<String>builder().data("Deleted").build();
    }

    @PreAuthorize("hasAuthority('TRANSACTIONS_READ') or hasRole('ADMIN')")
    @GetMapping(path = "/overview", produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<TransactionOverviewResponse> getTransactionOverview(Principal user) {
        TransactionOverviewResponse response = transactionService.getOverview(user);
        return WebResponse.<TransactionOverviewResponse>builder().data(response).build();
    }

    @PreAuthorize("hasAuthority('TRANSACTIONS_CREATE') or hasRole('ADMIN')")
    @PostMapping(path = "/import", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public WebResponse<List<ImportTransactionResponse>> importTransactions(@RequestParam("files") MultipartFile[] files, Principal user) {
        List<ImportTransactionResponse> responses = transactionService.importTransactions(files, user);
        return WebResponse.<List<ImportTransactionResponse>>builder().data(responses).build();
    }

    @PreAuthorize("hasAuthority('TRANSACTIONS_UPDATE') or hasRole('ADMIN')")
    @PutMapping(path = "/bulk/category", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<List<TransactionResponse>> bulkUpdateCategory(@Valid @RequestBody BulkUpdateTransactionCategoryRequest request, Principal user) {
        List<TransactionResponse> response = transactionService.bulkUpdateCategory(request, user);
        return WebResponse.<List<TransactionResponse>>builder().data(response).build();
    }
}
