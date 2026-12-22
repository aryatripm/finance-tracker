package com.financetracker.features.asset.marketdata;

import com.financetracker.features.asset.model.AssetType;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Configuration properties controlling modular market data routing, caching, and providers.
 */
@Component
@ConfigurationProperties(prefix = "application.market-data")
@Data
public class MarketDataProperties {

    private boolean enabled = true;
    private long cacheTtlSeconds = 300L;
    private int httpTimeoutMillis = 5000;
    private List<String> defaultOrder = new ArrayList<>();
    private Map<AssetType, List<String>> routes = new EnumMap<>(AssetType.class);
    private AlphaVantageProperties alphavantage = new AlphaVantageProperties();

    @Data
    public static class AlphaVantageProperties {
        private boolean enabled = true;
        private boolean stockEnabled = false;
    }
}
