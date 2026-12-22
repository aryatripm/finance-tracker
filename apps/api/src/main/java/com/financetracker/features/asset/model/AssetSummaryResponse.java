package com.financetracker.features.asset.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AssetSummaryResponse {
    private BigDecimal totalCost;
    private BigDecimal totalValue;
    private BigDecimal totalProfitLoss;
    private BigDecimal totalProfitLossPercentage;
    private List<String> currencies;
    private boolean hasMixedCurrencies;
    private List<AssetTypeBreakdown> breakdown;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AssetTypeBreakdown {
        private AssetType type;
        private Integer count;
        private BigDecimal totalCost;
        private BigDecimal totalValue;
        private BigDecimal profitLoss;
    }
}