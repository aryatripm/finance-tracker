package com.financetracker.features.transaction.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
public class TransactionCount {
    private String description;
    private BigDecimal expense;
    private BigDecimal income;
}
