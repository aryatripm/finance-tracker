package com.financetracker.features.asset.model;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreateAssetRequest {
    @NotBlank
    private String name;

    @NotNull
    private AssetType type;

    private String symbol;

    @NotNull
    @DecimalMin(value = "0.00000001", message = "Quantity must be greater than 0")
    private BigDecimal quantity;

    @NotNull
    @DecimalMin(value = "0", message = "Purchase price must be greater than or equal to 0")
    private BigDecimal purchasePrice;

    /**
     * If not provided, defaults to purchasePrice (i.e. current value == cost at creation time).
     */
    private BigDecimal currentPrice;

    private String currency;

    private LocalDate purchaseDate;

    private String notes;
}
