package com.financetracker.features.transaction.model;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdateTransactionCategoryRequest {
    @NotNull
    private String name;
    private String icon;
    private Integer parentId;

    @Digits(integer = 19, fraction = 2, message = "Budget must have at most 2 decimal places")
    @DecimalMin(value = "0.00", inclusive = true, message = "Budget must be greater than or equal to 0")
    private BigDecimal budget;
}
