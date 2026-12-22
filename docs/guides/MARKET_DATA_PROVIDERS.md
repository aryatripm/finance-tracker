# Modular Market Data Providers Guide

Finance Tracker decouples asset valuation from any specific third-party market API through the `MarketDataProvider` SPI and `MarketDataRouterService`.

This lets you **replace**, **combine multiple APIs simultaneously** (per `AssetType` or in fallback chains), or **add a new API** without modifying `AssetService` or `AssetController`.

---

## How Routing Works

All registered Spring beans implementing `com.financetracker.features.asset.marketdata.MarketDataProvider` are auto-discovered by `MarketDataRouterService`:

1. `GET /api/v1/assets/` and `GET /api/v1/assets/{id}` **never make external HTTP calls**; they read directly from PostgreSQL for predictable latency and quota safety.
2. Triggering `POST /api/v1/assets/refresh-prices?force=true` (or clicking **Refresh Prices** in the Web Assets view) runs `MarketDataRouterService.resolveQuote(request, force)` for each symbol-bearing asset.
3. For each asset:
   - The router checks `application.market-data.routes.<ASSET_TYPE>`, then `application.market-data.default-order`, or falls back to ascending `provider.priority()`.
   - Providers are tried in order until one returns a non-empty `MarketQuoteResult`. If Provider #1 throws an error, times out, hits rate limits, or returns empty, the router automatically falls back to Provider #2.
   - Successful quotes are cached in memory for `cache-ttl-seconds` (default `300s`), bypassed when `force=true`.
   - Updated assets record both `price_provider` and `last_price_synced_at`.

---

## Configuration Examples

Configure routing in `apps/api/src/main/resources/application.properties` or via environment variables:

```properties
# Master switch & TTL cache
MARKET_DATA_ENABLED=true
MARKET_DATA_CACHE_TTL_SECONDS=300
MARKET_DATA_HTTP_TIMEOUT_MS=5000

# Default provider fallback order
MARKET_DATA_DEFAULT_ORDER=alphavantage

# Route CRYPTO to CoinGecko first, fallback to AlphaVantage
MARKET_DATA_ROUTES_CRYPTO=coingecko,alphavantage

# Route STOCK to Yahoo Finance / custom provider, FOREX to Frankfurter + AlphaVantage
MARKET_DATA_ROUTES_STOCK=yahoo,alphavantage
MARKET_DATA_ROUTES_FOREX=frankfurter,alphavantage

# AlphaVantage provider settings
ALPHA_VANTAGE_API_KEY=your_api_key
ALPHA_VANTAGE_ENABLED=true
ALPHA_VANTAGE_STOCK_ENABLED=false
```

---

## Adding a New Market Data Provider

Create a single `@Component` class under `com.financetracker.features.asset.marketdata`:

```java
package com.financetracker.features.asset.marketdata;

import com.financetracker.features.asset.model.AssetType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

@Component
public class CustomCryptoMarketDataProvider implements MarketDataProvider {

    @Override
    public String providerId() {
        return "custom-crypto";
    }

    @Override
    public int priority() {
        return 50; // Runs before alphavantage (priority = 100) by default
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    @Override
    public boolean supports(AssetType assetType, String symbol) {
        return assetType == AssetType.CRYPTO && symbol != null && !symbol.isBlank();
    }

    @Override
    public Optional<MarketQuoteResult> fetchQuote(MarketQuoteRequest request) {
        // Call third-party REST API using RestTemplate / HttpClient and map price
        BigDecimal price = fetchFromExternalApi(request.symbol());
        return Optional.ofNullable(price)
                .map(p -> new MarketQuoteResult(p, providerId(), request.symbol().trim().toUpperCase(), OffsetDateTime.now(ZoneOffset.UTC)));
    }
}
```

Once added, `MarketDataRouterService` automatically discovers `custom-crypto`, and you can use it immediately in `MARKET_DATA_ROUTES_CRYPTO=custom-crypto,alphavantage` or standalone via `MARKET_DATA_DEFAULT_ORDER=custom-crypto`.
