package com.financetracker.features.asset.service;

import com.financetracker.features.asset.marketdata.MarketDataRouterService;
import com.financetracker.features.asset.marketdata.MarketQuoteRequest;
import com.financetracker.features.asset.marketdata.MarketQuoteResult;
import com.financetracker.features.asset.model.AssetType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * Facade preserved for compatibility; routes quote lookups through {@link MarketDataRouterService}.
 */
@Service
@RequiredArgsConstructor
public class AlphaVantageService {

    private final MarketDataRouterService marketDataRouterService;

    public BigDecimal fetchCurrentPrice(AssetType type, String symbol, String currency) {
        return marketDataRouterService
                .resolveQuote(new MarketQuoteRequest(type, symbol, currency), false)
                .map(MarketQuoteResult::price)
                .orElse(null);
    }
}
