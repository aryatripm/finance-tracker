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
public class CreateTransactionRequest {
    @NotNull
    private String description;
    private String amount;
    @NotNull
    private String type;
    private LocalDate date;
    private Integer categoryId;
    private Integer recurringId;
}
