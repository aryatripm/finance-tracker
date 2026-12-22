package com.financetracker.features.asset.marketdata;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.financetracker.features.asset.model.AssetType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class AlphaVantageMarketDataProviderTest {

    private MarketDataProperties properties;
    private RestTemplate restTemplate;
    private MockRestServiceServer mockServer;
    private AlphaVantageMarketDataProvider provider;

    @BeforeEach
    void setUp() {
        properties = new MarketDataProperties();
        restTemplate = new RestTemplate();
        mockServer = MockRestServiceServer.createServer(restTemplate);
        provider = new AlphaVantageMarketDataProvider(
                properties,
                restTemplate,
                new ObjectMapper(),
                "test-demo-key",
                "https://www.alphavantage.co/query"
        );
    }

    @Test
    void testFetchCurrencyExchangeRate_ParsesQuote() {
        String body = """
                {
                  "Realtime Currency Exchange Rate": {
                    "1. From_Currency Code": "BTC",
                    "3. To_Currency Code": "USD",
                    "5. Exchange Rate": "91234.5678"
                  }
                }
                """;

        mockServer.expect(requestTo(containsString("function=CURRENCY_EXCHANGE_RATE")))
                .andRespond(withSuccess(body, MediaType.APPLICATION_JSON));

        var result = provider.fetchQuote(new MarketQuoteRequest(AssetType.CRYPTO, "btc/usd", "USD"));

        mockServer.verify();
        assertTrue(result.isPresent());
        assertEquals(new BigDecimal("91234.57"), result.get().price());
        assertEquals("alphavantage", result.get().providerId());
        assertEquals("BTC/USD", result.get().normalizedSymbol());
    }

    @Test
    void testFetchQuote_HandlesRateLimitNoteGracefully() {
        String rateLimitBody = """
                {
                  "Note": "Thank you for using Alpha Vantage! Our standard API rate limit is 25 requests per day."
                }
                """;

        mockServer.expect(requestTo(containsString("function=CURRENCY_EXCHANGE_RATE")))
                .andRespond(withSuccess(rateLimitBody, MediaType.APPLICATION_JSON));

        var result = provider.fetchQuote(new MarketQuoteRequest(AssetType.FOREX, "USD/IDR", "IDR"));

        mockServer.verify();
        assertTrue(result.isEmpty());
    }

    @Test
    void testFetchStockQuote_WorksWhenStockEnabled() {
        properties.getAlphavantage().setStockEnabled(true);
        String stockBody = """
                {
                  "Global Quote": {
                    "01. symbol": "AAPL",
                    "05. price": "224.5100"
                  }
                }
                """;

        mockServer.expect(requestTo(containsString("function=GLOBAL_QUOTE")))
                .andRespond(withSuccess(stockBody, MediaType.APPLICATION_JSON));

        var result = provider.fetchQuote(new MarketQuoteRequest(AssetType.STOCK, "aapl", "USD"));

        mockServer.verify();
        assertTrue(result.isPresent());
        assertEquals(new BigDecimal("224.51"), result.get().price());
        assertEquals("AAPL", result.get().normalizedSymbol());
    }

    @Test
    void testProviderDisabledWhenApiKeyMissing() {
        var noKeyProvider = new AlphaVantageMarketDataProvider(
                properties,
                restTemplate,
                new ObjectMapper(),
                "",
                "https://www.alphavantage.co/query"
        );
        assertFalse(noKeyProvider.isEnabled());
        assertTrue(noKeyProvider.fetchQuote(new MarketQuoteRequest(AssetType.CRYPTO, "BTC/USD", "USD")).isEmpty());
    }
}
