package com.financetracker.features.asset.marketdata;

import com.financetracker.features.asset.model.AssetType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class MarketDataRouterServiceUnitTest {

    @Test
    void testResolveQuote_FallsBackToSecondProviderWhenFirstFailsOrReturnsEmpty() {
        MarketDataProvider failingPrimary = new StubProvider("primary", 1, true, true, req -> {
            throw new RuntimeException("Upstream timeout");
        });
        MarketDataProvider fallbackSecondary = new StubProvider("secondary", 2, true, true, req ->
                Optional.of(new MarketQuoteResult(new BigDecimal("95000.00"), "secondary", req.symbol(), OffsetDateTime.now(ZoneOffset.UTC)))
        );

        MarketDataProperties props = new MarketDataProperties();
        props.setRoutes(Map.of(AssetType.CRYPTO, List.of("primary", "secondary")));

        MarketDataRouterService router = new MarketDataRouterService(List.of(fallbackSecondary, failingPrimary), props);

        var result = router.resolveQuote(new MarketQuoteRequest(AssetType.CRYPTO, "BTC/USD", "USD"), false);

        assertTrue(result.isPresent());
        assertEquals("secondary", result.get().providerId());
        assertEquals(new BigDecimal("95000.00"), result.get().price());
    }

    @Test
    void testResolveQuote_UsesPerAssetTypeRoutesSimultaneously() {
        MarketDataProvider alpha = new StubProvider("alphavantage", 10, true, true, req ->
                Optional.of(new MarketQuoteResult(new BigDecimal("16200.00"), "alphavantage", req.symbol(), OffsetDateTime.now(ZoneOffset.UTC)))
        );
        MarketDataProvider coin = new StubProvider("coingecko", 20, true, true, req ->
                Optional.of(new MarketQuoteResult(new BigDecimal("99000.00"), "coingecko", req.symbol(), OffsetDateTime.now(ZoneOffset.UTC)))
        );

        MarketDataProperties props = new MarketDataProperties();
        props.setRoutes(Map.of(
                AssetType.CRYPTO, List.of("coingecko"),
                AssetType.FOREX, List.of("alphavantage")
        ));

        MarketDataRouterService router = new MarketDataRouterService(List.of(alpha, coin), props);

        var cryptoQuote = router.resolveQuote(new MarketQuoteRequest(AssetType.CRYPTO, "BTC/USD", "USD"), false);
        var forexQuote = router.resolveQuote(new MarketQuoteRequest(AssetType.FOREX, "USD/IDR", "IDR"), false);

        assertEquals("coingecko", cryptoQuote.orElseThrow().providerId());
        assertEquals("alphavantage", forexQuote.orElseThrow().providerId());
    }

    @Test
    void testResolveQuote_UsesTtlCacheAndSupportsForceRefresh() {
        AtomicInteger callCount = new AtomicInteger(0);
        MarketDataProvider countingProvider = new StubProvider("custom", 1, true, true, req -> {
            int count = callCount.incrementAndGet();
            BigDecimal price = count == 1 ? new BigDecimal("100.00") : new BigDecimal("125.00");
            return Optional.of(new MarketQuoteResult(price, "custom", req.symbol(), OffsetDateTime.now(ZoneOffset.UTC)));
        });

        MarketDataProperties props = new MarketDataProperties();
        props.setCacheTtlSeconds(300);

        MarketDataRouterService router = new MarketDataRouterService(List.of(countingProvider), props);
        MarketQuoteRequest req = new MarketQuoteRequest(AssetType.FOREX, "USD/IDR", "IDR");

        var first = router.resolveQuote(req, false).orElseThrow();
        var secondCached = router.resolveQuote(req, false).orElseThrow();
        var thirdForced = router.resolveQuote(req, true).orElseThrow();

        assertEquals(new BigDecimal("100.00"), first.price());
        assertEquals(new BigDecimal("100.00"), secondCached.price());
        assertEquals(new BigDecimal("125.00"), thirdForced.price());
        assertEquals(2, callCount.get());
    }

    private record StubProvider(
            String providerId,
            int priority,
            boolean isEnabled,
            boolean supported,
            java.util.function.Function<MarketQuoteRequest, Optional<MarketQuoteResult>> fn
    ) implements MarketDataProvider {
        @Override
        public boolean supports(AssetType assetType, String symbol) {
            return supported;
        }

        @Override
        public Optional<MarketQuoteResult> fetchQuote(MarketQuoteRequest request) {
            return fn.apply(request);
        }
    }
}
