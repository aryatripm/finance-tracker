package com.financetracker.features.asset.model;

import jakarta.validation.constraints.DecimalMin;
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
public class UpdateAssetRequest {
    private String name;
    private AssetType type;
    private String symbol;

    @DecimalMin(value = "0.00000001", message = "Quantity must be greater than 0")
    private BigDecimal quantity;

    @DecimalMin(value = "0", message = "Purchase price must be greater than or equal to 0")
    private BigDecimal purchasePrice;

    @DecimalMin(value = "0", message = "Current price must be greater than or equal to 0")
    private BigDecimal currentPrice;

    private String currency;
    private LocalDate purchaseDate;
    private String notes;
}
