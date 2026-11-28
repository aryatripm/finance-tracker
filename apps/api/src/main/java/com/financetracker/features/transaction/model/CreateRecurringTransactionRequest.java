package com.financetracker.features.transaction.model;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreateRecurringTransactionRequest {
    @NotNull
    private String name;
    @NotNull
    private RecurrencePeriod period;
    @NotNull
    private Integer frequency;
    @NotNull
    private LocalDate startDate;
}

