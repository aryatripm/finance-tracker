package com.financetracker.features.asset.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AssetPriceRefreshResponse {
    private int totalEligible;
    private int updatedCount;
    private int unchangedCount;
    private int skippedCount;
    private List<String> providersUsed;
    private List<AssetResponse> updatedAssets;
}
