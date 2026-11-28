package com.financetracker.features.transaction.model;

import com.financetracker.features.user.model.UserResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransactionResponse {
    private Integer id;
    private String description;
    private String amount;
    private String type;
    private String date;
    private TransactionCategoryResponse category;
    private RecurringTransactionResponse recurring;
    private UserResponse user;
}
