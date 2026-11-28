package com.financetracker.features.transaction.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransactionReportComparison {
    private Double incomeGrowthPercentage;
    private Double expenseGrowthPercentage;
    private Double netGrowthPercentage;
    private String previousMonthIncome;
    private String previousMonthExpense;
    private String previousMonthTotal;
}
