package com.financetracker.features.transaction.model;

import com.financetracker.features.user.model.UserResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransactionCategoryResponse {
    private Integer id;
    private String name;
    private String icon;
    private TransactionCategoryResponse parent;
    private List<TransactionCategoryResponse> children;
    private UserResponse user;
    private String budget;
    private String usedBudget;
    private String remainingBudget;
    private Double allocationPercentage;
}
