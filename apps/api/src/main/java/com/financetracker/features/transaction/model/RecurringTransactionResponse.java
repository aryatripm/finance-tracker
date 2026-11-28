package com.financetracker.features.transaction.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RecurringTransactionResponse {
    private Integer id;
    private String name;
    private RecurrencePeriod period;
    private Integer frequency;
    private LocalDate startDate;
    private String amount;
    private String type;
    private TransactionCategoryResponse category;
}

