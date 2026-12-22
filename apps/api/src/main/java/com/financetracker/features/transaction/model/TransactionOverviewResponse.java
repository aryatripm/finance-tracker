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
public class TransactionOverviewResponse {
    private Integer totalTodayTransactions;
    private String totalTodayIncome;
    private String totalTodayExpense;
    private Integer yesterdayTransactions;
    private String yesterdayIncome;
    private String yesterdayExpense;
    private List<TransactionCount> lastSevenDaysTransactionCount;
    private List<TransactionCount> lastFourWeeksTransactionCount;
    private List<TransactionCount> lastTwelveMonthsTransactionCount;
    private List<TransactionResponse> todayBigTransactions;
    private List<TransactionCount> todayBigTransactionCategories;
    private List<TransactionResponse> recentTransactions;
    private List<TransactionCategoryResponse> categories;
}
