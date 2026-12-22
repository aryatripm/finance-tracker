package com.financetracker.features.asset.marketdata;

import com.financetracker.features.asset.model.AssetType;

public record MarketQuoteRequest(
        AssetType assetType,
        String symbol,
        String currency
) {
}
