package com.financetracker.features.asset.marketdata;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record MarketQuoteResult(
        BigDecimal price,
        String providerId,
        String normalizedSymbol,
        OffsetDateTime fetchedAt
) {
}
