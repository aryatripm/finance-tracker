package com.financetracker.features.asset.marketdata;

import com.financetracker.features.asset.model.AssetType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Modular orchestrator that routes market quote lookups across registered {@link MarketDataProvider}s
 * with per-asset-type ordering, fallback chaining, and an in-memory TTL cache.
 */
@Slf4j
@Service
public class MarketDataRouterService {

    private final Map<String, MarketDataProvider> providersById;
    private final List<MarketDataProvider> defaultPriorityProviders;
    private final MarketDataProperties properties;
    private final Map<String, CachedQuote> quoteCache = new ConcurrentHashMap<>();

    public MarketDataRouterService(List<MarketDataProvider> providers, MarketDataProperties properties) {
        this.properties = properties;
        this.providersById = providers.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(
                        p -> normalizeId(p.providerId()),
                        Function.identity(),
                        (first, second) -> first.priority() <= second.priority() ? first : second
                ));
        this.defaultPriorityProviders = this.providersById.values().stream()
                .sorted(Comparator.comparingInt(MarketDataProvider::priority).thenComparing(MarketDataProvider::providerId))
                .toList();
    }

    /**
     * Resolves a market quote from cache or registered providers following the configured chain.
     */
    public Optional<MarketQuoteResult> resolveQuote(MarketQuoteRequest request, boolean forceRefresh) {
        if (!properties.isEnabled() || request == null || request.assetType() == null
                || request.symbol() == null || request.symbol().isBlank()) {
            return Optional.empty();
        }

        String cacheKey = buildCacheKey(request);
        long ttlSeconds = properties.getCacheTtlSeconds();

        if (!forceRefresh && ttlSeconds > 0) {
            CachedQuote cached = quoteCache.get(cacheKey);
            if (cached != null && Instant.now().isBefore(cached.expiresAt())) {
                return Optional.of(cached.result());
            }
        }

        for (MarketDataProvider provider : resolveProvidersFor(request.assetType())) {
            if (!provider.isEnabled() || !provider.supports(request.assetType(), request.symbol())) {
                continue;
            }
            try {
                Optional<MarketQuoteResult> result = provider.fetchQuote(request);
                if (result.isPresent() && result.get().price() != null) {
                    if (ttlSeconds > 0) {
                        quoteCache.put(cacheKey, new CachedQuote(result.get(), Instant.now().plusSeconds(ttlSeconds)));
                    }
                    return result;
                }
            } catch (Exception e) {
                log.warn("Provider '{}' failed for {} ({}): {}",
                        provider.providerId(), request.symbol(), request.assetType(), e.getMessage());
            }
        }

        return Optional.empty();
    }

    /**
     * Lists registered provider IDs ordered by configured priority.
     */
    public List<String> getRegisteredProviderIds() {
        return defaultPriorityProviders.stream()
                .map(MarketDataProvider::providerId)
                .toList();
    }

    public void clearCache() {
        quoteCache.clear();
    }

    List<MarketDataProvider> resolveProvidersFor(AssetType assetType) {
        List<String> route = properties.getRoutes() != null ? properties.getRoutes().get(assetType) : null;
        if (route != null && !route.isEmpty()) {
            return mapConfiguredOrder(route);
        }

        List<String> defaultOrder = properties.getDefaultOrder();
        if (defaultOrder != null && !defaultOrder.isEmpty()) {
            return mapConfiguredOrder(defaultOrder);
        }

        return defaultPriorityProviders;
    }

    private List<MarketDataProvider> mapConfiguredOrder(List<String> ids) {
        List<MarketDataProvider> resolved = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (String rawId : ids) {
            if (rawId == null || rawId.isBlank()) {
                continue;
            }
            String id = normalizeId(rawId);
            if (seen.add(id)) {
                MarketDataProvider provider = providersById.get(id);
                if (provider != null) {
                    resolved.add(provider);
                } else {
                    log.debug("Configured market data provider '{}' is not registered", rawId);
                }
            }
        }
        return resolved;
    }

    private String buildCacheKey(MarketQuoteRequest request) {
        String normalizedSymbol = request.symbol().trim().toUpperCase();
        String normalizedCurrency = request.currency() != null ? request.currency().trim().toUpperCase() : "";
        return request.assetType().name() + "|" + normalizedSymbol + "|" + normalizedCurrency;
    }

    private String normalizeId(String providerId) {
        return providerId == null ? "" : providerId.trim().toLowerCase();
    }

    private record CachedQuote(MarketQuoteResult result, Instant expiresAt) {
    }
}
