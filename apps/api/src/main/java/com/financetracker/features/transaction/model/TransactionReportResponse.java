package com.financetracker.features.transaction.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransactionReportResponse {
    private List<String> daysOfWeek;
    private String daysOfMonth;
    private Integer month;
    private Integer year;
    private String totalIncome;
    private String totalExpense;
    private String total;
    private List<TransactionCategoryResponse> categories;
    private List<TransactionResponse> biggestTransaction;
    private List<TransactionResponse> biggestTransactions;
    private List<RecurringTransactionResponse> recurringTransactions;
    private List<DailyCashFlowResponse> dailyCashFlow;
    private TransactionReportComparison comparison;
    private TransactionReportSummaryCount summaryCounts;
    private TransactionReportAverage averages;
}
