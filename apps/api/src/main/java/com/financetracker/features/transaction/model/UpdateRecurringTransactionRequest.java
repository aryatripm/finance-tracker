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
public class UpdateRecurringTransactionRequest {
    private String name;
    private RecurrencePeriod period;
    private Integer frequency;
    private LocalDate startDate;
}

