package com.financetracker.features.transaction.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RecurringTransactionOccurrenceResponse {
    private Integer id;
    private Integer transactionId;
    private String date;
    private String description;
    private String amount;
    private String type;
    private TransactionCategoryResponse category;
    private Boolean isExists;
    private String status; // "EXISTING" atau "UPCOMING"
}

