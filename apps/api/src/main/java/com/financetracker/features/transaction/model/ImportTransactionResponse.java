package com.financetracker.features.transaction.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ImportTransactionResponse {
    private TransactionResponse transaction;
    private Boolean isDuplicate;
    private TransactionResponse existingTransaction;
}
