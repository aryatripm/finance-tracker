package com.financetracker.features.asset.marketdata;

import com.financetracker.features.asset.model.AssetType;

import java.util.Optional;

/**
 * Service Provider Interface (SPI) for pluggable third-party asset market data APIs.
 * Register new implementations as Spring {@code @Component} beans to participate in routing.
 */
public interface MarketDataProvider {

    /**
     * Unique lowercase provider identifier used in configuration routes (e.g. "alphavantage").
     */
    String providerId();

    /**
     * Default priority when no explicit route order is configured (lower runs first).
     */
    int priority();

    /**
     * Returns true when required credentials/toggles for this provider are active.
     */
    boolean isEnabled();

    /**
     * Returns true when this provider handles the given asset type and symbol format.
     */
    boolean supports(AssetType assetType, String symbol);

    /**
     * Fetches the latest quote from the external provider, returning empty if unavailable.
     */
    Optional<MarketQuoteResult> fetchQuote(MarketQuoteRequest request);
}
