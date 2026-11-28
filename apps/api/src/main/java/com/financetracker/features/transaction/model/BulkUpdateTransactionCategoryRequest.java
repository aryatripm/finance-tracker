package com.financetracker.features.transaction.model;

import jakarta.validation.constraints.NotEmpty;
 
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Request DTO for bulk updating transaction categories.
 * - transactionIds: list of transaction ids to update (must not be empty)
 * - categoryId: target category id; if null, category will be cleared
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BulkUpdateTransactionCategoryRequest {

    @NotEmpty(message = "transactionIds must not be empty")
    private List<Integer> transactionIds;

    // categoryId may be null to clear category
    private Integer categoryId;
}


