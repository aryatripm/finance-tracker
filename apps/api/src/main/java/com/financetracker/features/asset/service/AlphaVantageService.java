package com.financetracker.features.asset.service;

import com.financetracker.features.asset.model.AssetType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Slf4j
@Service
public class AlphaVantageService {

    @Value("${application.stock-market-api}")
    private String apiKey;

    @Value("${application.stock-market-api-url}")
    private String baseUrl;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Fetch current price for supported asset types.
     * Supports STOCK (GLOBAL_QUOTE) and FOREX/CRYPTO (CURRENCY_EXCHANGE_RATE) when symbol is in "FROM/TO" form.
     * Returns null when price cannot be determined.
     */
    public BigDecimal fetchCurrentPrice(AssetType type, String symbol, String currency) {
        try {
            if (symbol == null || symbol.isBlank()) return null;

            return switch (type) {
//                case STOCK -> fetchStockPrice(symbol);
                case STOCK -> null; // disable stock price fetching for now, as it requires paid plan
                case FOREX, CRYPTO -> fetchCurrencyExchangeRate(symbol);
                default -> null;
            };
        } catch (Exception e) {
            log.warn("AlphaVantage fetch error for symbol {}: {}", symbol, e.getMessage());
            return null;
        }
    }

    private BigDecimal fetchStockPrice(String symbol) throws Exception {
        String encoded = URLEncoder.encode(symbol, StandardCharsets.UTF_8);
        String url = UriComponentsBuilder.fromUriString(baseUrl)
                .queryParam("function", "GLOBAL_QUOTE")
                .queryParam("symbol", encoded)
                .queryParam("apikey", apiKey)
                .toUriString();

        String resp = restTemplate.getForObject(url, String.class);
        if (resp == null) return null;
        JsonNode root = mapper.readTree(resp);
        JsonNode gq = root.path("Global Quote");
        String priceStr = gq.path("05. price").asText(null);
        if (priceStr == null || priceStr.isBlank()) return null;
        return new BigDecimal(priceStr).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal fetchCurrencyExchangeRate(String symbol) throws Exception {
        // expect symbol like "USD/IDR" or "BTC/USD". Accept dash too.
        String[] parts = symbol.split("[/\\-]");
        if (parts.length < 2) return null;
        String from = parts[0].trim();
        String to = parts[1].trim();

        String url = UriComponentsBuilder.fromUriString(baseUrl)
                .queryParam("function", "CURRENCY_EXCHANGE_RATE")
                .queryParam("from_currency", from)
                .queryParam("to_currency", to)
                .queryParam("apikey", apiKey)
                .toUriString();

        String resp = restTemplate.getForObject(url, String.class);
        if (resp == null) return null;
        JsonNode root = mapper.readTree(resp);
        JsonNode rateNode = root.path("Realtime Currency Exchange Rate");
        String rateStr = rateNode.path("5. Exchange Rate").asText(null);
        if (rateStr == null || rateStr.isBlank()) return null;
        return new BigDecimal(rateStr).setScale(2, RoundingMode.HALF_UP);
    }
}
