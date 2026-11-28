package com.financetracker.features.transaction.controller;

import com.financetracker.features.transaction.model.*;
import com.financetracker.features.transaction.service.RecurringTransactionService;
import com.financetracker.util.PagingResponse;
import com.financetracker.util.WebResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/transactions/recurring")
@RequiredArgsConstructor
public class RecurringTransactionController {

    private final RecurringTransactionService recurringTransactionService;

    @PreAuthorize("hasAuthority('TRANSACTIONS_CREATE') or hasRole('ADMIN')")
    @PostMapping(path = "/", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<RecurringTransactionResponse> create(@RequestBody CreateRecurringTransactionRequest request, Principal user) {
        RecurringTransactionResponse response = recurringTransactionService.create(request, user);
        return WebResponse.<RecurringTransactionResponse>builder().data(response).build();
    }

    @PreAuthorize("hasAuthority('TRANSACTIONS_READ') or hasRole('ADMIN')")
    @GetMapping(path = "/", produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<List<RecurringTransactionResponse>> list(@RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
                                                                @RequestParam(value = "size", required = false, defaultValue = "10") Integer size,
                                                                @RequestParam(value = "filter", required = false, defaultValue = "") String filter,
                                                                @RequestParam(value = "sort", required = false, defaultValue = "id") String sort,
                                                                Principal user) {
        Page<RecurringTransactionResponse> responses = recurringTransactionService.list(page, size, filter, sort, user);
        return WebResponse.<List<RecurringTransactionResponse>>builder()
                .data(responses.getContent())
                .paging(PagingResponse.builder()
                        .currentPage(responses.getNumber())
                        .totalPage(responses.getTotalPages())
                        .size(responses.getSize())
                        .totalItem(responses.getTotalElements())
                        .build())
                .build();
    }

    @PreAuthorize("hasAuthority('TRANSACTIONS_READ') or hasRole('ADMIN')")
    @GetMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<RecurringTransactionResponse> get(@PathVariable Integer id, Principal user) {
        RecurringTransactionResponse response = recurringTransactionService.get(id, user);
        return WebResponse.<RecurringTransactionResponse>builder().data(response).build();
    }

    @PreAuthorize("hasAuthority('TRANSACTIONS_UPDATE') or hasRole('ADMIN')")
    @PutMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<RecurringTransactionResponse> update(@PathVariable Integer id, @RequestBody UpdateRecurringTransactionRequest request, Principal user) {
        RecurringTransactionResponse response = recurringTransactionService.update(id, request, user);
        return WebResponse.<RecurringTransactionResponse>builder().data(response).build();
    }

    @PreAuthorize("hasAuthority('TRANSACTIONS_DELETE') or hasRole('ADMIN')")
    @DeleteMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<String> delete(@PathVariable Integer id, Principal user) {
        recurringTransactionService.delete(id, user);
        return WebResponse.<String>builder().data("Deleted").build();
    }

    @PreAuthorize("hasAuthority('TRANSACTIONS_READ') or hasRole('ADMIN')")
    @GetMapping(path = "/occurrences", produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<List<RecurringTransactionOccurrenceResponse>> preview(@RequestParam(name = "startDate") String startDate, @RequestParam(name = "endDate") String endDate, Principal user) {
        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);
        List<RecurringTransactionOccurrenceResponse> responses = recurringTransactionService.generateOccurrences(start, end, user);
        return WebResponse.<List<RecurringTransactionOccurrenceResponse>>builder().data(responses).build();
    }
}
