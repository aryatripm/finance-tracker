package com.financetracker.features.transaction.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DailyCashFlowResponse {
    private String date;
    private BigDecimal income;
    private BigDecimal expense;
    private BigDecimal net;
}
