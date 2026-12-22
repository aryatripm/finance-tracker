package com.financetracker.features.asset.marketdata;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.financetracker.features.asset.model.AssetType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

/**
 * MarketDataProvider adapter backed by AlphaVantage REST endpoints.
 */
@Slf4j
@Component
public class AlphaVantageMarketDataProvider implements MarketDataProvider {

    public static final String PROVIDER_ID = "alphavantage";

    private final MarketDataProperties properties;
    private final RestTemplate restTemplate;
    private final ObjectMapper mapper;
    private final String apiKey;
    private final String baseUrl;

    @Autowired
    public AlphaVantageMarketDataProvider(
            MarketDataProperties properties,
            @Value("${application.stock-market-api:}") String apiKey,
            @Value("${application.stock-market-api-url:https://www.alphavantage.co/query}") String baseUrl
    ) {
        this(properties, createRestTemplate(properties.getHttpTimeoutMillis()), new ObjectMapper(), apiKey, baseUrl);
    }

    AlphaVantageMarketDataProvider(
            MarketDataProperties properties,
            RestTemplate restTemplate,
            ObjectMapper mapper,
            String apiKey,
            String baseUrl
    ) {
        this.properties = properties;
        this.restTemplate = restTemplate;
        this.mapper = mapper;
        this.apiKey = apiKey;
        this.baseUrl = baseUrl;
    }

    private static RestTemplate createRestTemplate(int timeoutMillis) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        int safeTimeout = Math.max(timeoutMillis, 500);
        factory.setConnectTimeout(safeTimeout);
        factory.setReadTimeout(safeTimeout);
        return new RestTemplate(factory);
    }

    @Override
    public String providerId() {
        return PROVIDER_ID;
    }

    @Override
    public int priority() {
        return 100;
    }

    @Override
    public boolean isEnabled() {
        return properties.getAlphavantage().isEnabled()
                && apiKey != null
                && !apiKey.isBlank();
    }

    @Override
    public boolean supports(AssetType assetType, String symbol) {
        if (assetType == null || symbol == null || symbol.isBlank()) {
            return false;
        }
        return switch (assetType) {
            case STOCK -> properties.getAlphavantage().isStockEnabled();
            case FOREX, CRYPTO -> parsePair(symbol).length == 2;
            default -> false;
        };
    }

    @Override
    public Optional<MarketQuoteResult> fetchQuote(MarketQuoteRequest request) {
        if (!isEnabled() || request == null || !supports(request.assetType(), request.symbol())) {
            return Optional.empty();
        }

        try {
            return switch (request.assetType()) {
                case STOCK -> fetchStockPrice(request.symbol());
                case FOREX, CRYPTO -> fetchCurrencyExchangeRate(request.symbol());
                default -> Optional.empty();
            };
        } catch (Exception e) {
            log.warn("AlphaVantage fetch error for symbol {}: {}", request.symbol(), e.getMessage());
            return Optional.empty();
        }
    }

    private Optional<MarketQuoteResult> fetchStockPrice(String rawSymbol) throws Exception {
        String normalizedSymbol = rawSymbol.trim().toUpperCase();
        String url = UriComponentsBuilder.fromUriString(baseUrl)
                .queryParam("function", "GLOBAL_QUOTE")
                .queryParam("symbol", normalizedSymbol)
                .queryParam("apikey", apiKey)
                .build()
                .encode()
                .toUriString();

        JsonNode root = executeJsonGet(url);
        if (root == null) {
            return Optional.empty();
        }

        String priceStr = root.path("Global Quote").path("05. price").asText(null);
        return parseQuoteResult(priceStr, normalizedSymbol);
    }

    private Optional<MarketQuoteResult> fetchCurrencyExchangeRate(String rawSymbol) throws Exception {
        String[] parts = parsePair(rawSymbol);
        if (parts.length != 2) {
            return Optional.empty();
        }

        String from = parts[0];
        String to = parts[1];
        String normalizedSymbol = from + "/" + to;

        String url = UriComponentsBuilder.fromUriString(baseUrl)
                .queryParam("function", "CURRENCY_EXCHANGE_RATE")
                .queryParam("from_currency", from)
                .queryParam("to_currency", to)
                .queryParam("apikey", apiKey)
                .build()
                .encode()
                .toUriString();

        JsonNode root = executeJsonGet(url);
        if (root == null) {
            return Optional.empty();
        }

        String rateStr = root.path("Realtime Currency Exchange Rate").path("5. Exchange Rate").asText(null);
        return parseQuoteResult(rateStr, normalizedSymbol);
    }

    private JsonNode executeJsonGet(String url) throws Exception {
        String resp = restTemplate.getForObject(url, String.class);
        if (resp == null || resp.isBlank()) {
            return null;
        }
        JsonNode root = mapper.readTree(resp);
        if (root.has("Note") || root.has("Information") || root.has("Error Message")) {
            String message = root.has("Note")
                    ? root.path("Note").asText()
                    : root.has("Information")
                    ? root.path("Information").asText()
                    : root.path("Error Message").asText();
            log.warn("AlphaVantage API returned notice/error: {}", message);
            return null;
        }
        return root;
    }

    private Optional<MarketQuoteResult> parseQuoteResult(String rawPrice, String normalizedSymbol) {
        if (rawPrice == null || rawPrice.isBlank()) {
            return Optional.empty();
        }
        BigDecimal price = new BigDecimal(rawPrice.trim()).setScale(2, RoundingMode.HALF_UP);
        return Optional.of(new MarketQuoteResult(
                price,
                PROVIDER_ID,
                normalizedSymbol,
                OffsetDateTime.now(ZoneOffset.UTC)
        ));
    }

    private String[] parsePair(String symbol) {
        String[] rawParts = symbol.trim().split("[/\\-]");
        if (rawParts.length < 2) {
            return new String[0];
        }
        String from = rawParts[0].trim().toUpperCase();
        String to = rawParts[1].trim().toUpperCase();
        if (from.isBlank() || to.isBlank()) {
            return new String[0];
        }
        return new String[]{from, to};
    }
}
