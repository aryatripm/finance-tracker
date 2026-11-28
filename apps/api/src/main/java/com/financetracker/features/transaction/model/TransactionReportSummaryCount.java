package com.financetracker.features.transaction.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransactionReportSummaryCount {
    private Integer totalTransactions;
    private Integer incomeTransactions;
    private Integer expenseTransactions;
}
