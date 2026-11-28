package com.financetracker.features.transaction.controller;

import com.financetracker.features.transaction.model.TransactionChartResponse;
import com.financetracker.features.transaction.model.TransactionCount;
import com.financetracker.features.transaction.model.TransactionReportResponse;
import com.financetracker.features.transaction.service.TransactionReportService;
import com.financetracker.util.WebResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/transactions/reports")
@RequiredArgsConstructor
public class TransactionReportController {

    private final TransactionReportService transactionReportService;

    @PreAuthorize("hasAuthority('TRANSACTIONS_READ') or hasRole('ADMIN')")
    @GetMapping(path = {"", "/"}, produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<TransactionReportResponse> get(@RequestParam(value = "month", required = false) Integer month,
                                                      @RequestParam(value = "year", required = false) Integer year,
                                                      Principal user) {
        TransactionReportResponse response = transactionReportService.get(month, year, user);
        return WebResponse.<TransactionReportResponse>builder().data(response).build();
    }

    @PreAuthorize("hasAuthority('TRANSACTIONS_READ') or hasRole('ADMIN')")
    @GetMapping(path = "/transactions", produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<List<TransactionChartResponse>> getTransactions(
            @RequestParam(value = "month", required = false) Integer month,
            @RequestParam(value = "year", required = false) Integer year,
            @RequestParam(value = "groupBy", required = false, defaultValue = "daily") String groupBy,
            @RequestParam(value = "monthsBack", required = false) Integer monthsBack,
            @RequestParam(value = "categoryIds", required = false) List<Integer> categoryIds,
            @RequestParam(value = "filter", required = false) String filter,
            Principal user) {
        List<TransactionChartResponse> response = transactionReportService.getTransactionsChart(
                month, year, groupBy, monthsBack, categoryIds, filter, user
        );
        return WebResponse.<List<TransactionChartResponse>>builder().data(response).build();
    }

    @PreAuthorize("hasAuthority('TRANSACTIONS_READ') or hasRole('ADMIN')")
    @GetMapping(path = "/categories", produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<List<TransactionCount>> getCategories(@RequestParam(value = "filter", required = false, defaultValue = "") String filter,
                                                             Principal user) {
        List<TransactionCount> response = transactionReportService.getCategoriesChart(filter, user);
        return WebResponse.<List<TransactionCount>>builder().data(response).build();
    }

}
