package com.financetracker.features.asset.service;

import com.financetracker.BaseIntegrationTest;
import com.financetracker.features.asset.model.AssetType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@Transactional
class AlphaVantageServiceTest extends BaseIntegrationTest {

    @Autowired
    private AlphaVantageService alphaVantageService;

    @Test
    void testFetchCurrentPriceNullSymbol() {
        var price = alphaVantageService.fetchCurrentPrice(AssetType.CRYPTO, null, "USD");
        assertNull(price);
    }

    @Test
    void testFetchCurrentPriceBlankSymbol() {
        var price = alphaVantageService.fetchCurrentPrice(AssetType.CRYPTO, "   ", "USD");
        assertNull(price);
    }

    @Test
    void testFetchCurrentPriceStockDisabled() {
        // According to implementation, STOCK is disabled and returns null
        var price = alphaVantageService.fetchCurrentPrice(AssetType.STOCK, "AAPL", "USD");
        assertNull(price);
    }

    @Test
    void testFetchCurrentPriceInvalidFormat() {
        var price = alphaVantageService.fetchCurrentPrice(AssetType.CRYPTO, "BTCUSD", "USD");
        assertNull(price);
    }
}
