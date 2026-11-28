package com.financetracker.features.transaction.controller;

import com.financetracker.features.transaction.model.CreateTransactionCategoryRequest;
import com.financetracker.features.transaction.model.TransactionCategoryResponse;
import com.financetracker.features.transaction.model.UpdateTransactionCategoryRequest;
import com.financetracker.features.transaction.service.TransactionCategoryService;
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
@RequestMapping("/api/v1/transactions/categories")
@RequiredArgsConstructor
public class TransactionCategoryController {

    private final TransactionCategoryService transactionCategoryService;

    @PreAuthorize("hasAuthority('TRANSACTIONS_CREATE') or hasRole('ADMIN')")
    @PostMapping(path = "/", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<TransactionCategoryResponse> createCategory(@RequestBody CreateTransactionCategoryRequest request, Principal user) {
        TransactionCategoryResponse response = transactionCategoryService.create(request, user);
        return WebResponse.<TransactionCategoryResponse>builder().data(response).build();
    }

    @PreAuthorize("hasAuthority('TRANSACTIONS_READ') or hasRole('ADMIN')")
    @GetMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<TransactionCategoryResponse> getCategory(@PathVariable Integer id, Principal user) {
        TransactionCategoryResponse response = transactionCategoryService.get(id, user);
        return WebResponse.<TransactionCategoryResponse>builder().data(response).build();
    }

    @PreAuthorize("hasAuthority('TRANSACTIONS_READ') or hasRole('ADMIN')")
    @GetMapping(path = "/", produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<List<TransactionCategoryResponse>> listCategories(@RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
                                                                         @RequestParam(value = "size", required = false, defaultValue = "10") Integer size,
                                                                         @RequestParam(value = "filter", required = false, defaultValue = "") String filter,
                                                                         @RequestParam(value = "sort", required = false, defaultValue = "id") String sort,
                                                                         Principal user) {
        Page<TransactionCategoryResponse> responses = transactionCategoryService.list(page, size, filter, sort, user);
        return WebResponse.<List<TransactionCategoryResponse>>builder()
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
    public WebResponse<TransactionCategoryResponse> updateCategory(@PathVariable Integer id, @RequestBody UpdateTransactionCategoryRequest request, Principal user) {
        TransactionCategoryResponse response = transactionCategoryService.update(id, request, user);
        return WebResponse.<TransactionCategoryResponse>builder().data(response).build();
    }

    @PreAuthorize("hasAuthority('TRANSACTIONS_DELETE') or hasRole('ADMIN')")
    @DeleteMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<String> deleteCategory(@PathVariable Integer id, Principal user) {
        transactionCategoryService.delete(id, user);
        return WebResponse.<String>builder().data("Deleted").build();
    }

    @PreAuthorize("hasAuthority('TRANSACTIONS_READ') or hasRole('ADMIN')")
    @GetMapping(path = "/parents", produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<List<TransactionCategoryResponse>> listCategoriesParent(@RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
                                                                               @RequestParam(value = "size", required = false, defaultValue = "10") Integer size,
                                                                               @RequestParam(value = "filter", required = false, defaultValue = "") String filter,
                                                                               @RequestParam(value = "sort", required = false, defaultValue = "id") String sort,
                                                                               Principal user) {
        Page<TransactionCategoryResponse> responses = transactionCategoryService.listParent(page, size, filter, sort, user);
        return WebResponse.<List<TransactionCategoryResponse>>builder()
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
