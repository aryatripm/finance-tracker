package com.financetracker.features.asset.service;

import com.financetracker.features.asset.marketdata.MarketDataRouterService;
import com.financetracker.features.asset.marketdata.MarketQuoteRequest;
import com.financetracker.features.asset.marketdata.MarketQuoteResult;
import com.financetracker.features.asset.model.*;
import com.financetracker.features.asset.repository.AssetRepository;
import com.financetracker.features.user.repository.UserRepository;
import com.financetracker.util.QueryHelper;
import com.financetracker.util.ValidationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.financetracker.features.audit.aspect.Audited;
import com.financetracker.features.audit.model.AuditAction;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.Principal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.*;
import java.util.stream.Collectors;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Slf4j
@Service
@RequiredArgsConstructor
public class AssetService {

    private final ValidationService validationService;
    private final AssetRepository assetRepository;
    private final UserRepository userRepository;
    private final QueryHelper<Asset> queryHelper;
    private final MarketDataRouterService marketDataRouterService;

    @Audited(entityName = "ASSET", action = AuditAction.CREATE)
    public AssetResponse create(CreateAssetRequest request, Principal principal) {
        validationService.validate(request);

        var user = userRepository.findByUsername(principal.getName()).orElseThrow(
                () -> new ResponseStatusException(NOT_FOUND, "User not found")
        );

        Asset asset = Asset.builder()
                .name(request.getName())
                .type(request.getType())
                .symbol(request.getSymbol())
                .quantity(request.getQuantity())
                .purchasePrice(request.getPurchasePrice())
                .currentPrice(request.getCurrentPrice() != null ? request.getCurrentPrice() : request.getPurchasePrice())
                .currency(request.getCurrency() != null && !request.getCurrency().isBlank() ? request.getCurrency() : "IDR")
                .purchaseDate(request.getPurchaseDate())
                .notes(request.getNotes())
                .priceProvider("manual")
                .lastPriceSyncedAt(OffsetDateTime.now(ZoneOffset.UTC))
                .user(user)
                .build();

        assetRepository.save(asset);
        log.info("Asset created: {} ({}) by user {}", asset.getName(), asset.getType(), user.getUsername());

        return toAssetResponse(asset);
    }

    public AssetResponse get(Integer id, Principal principal) {
        var user = userRepository.findByUsername(principal.getName()).orElseThrow(
                () -> new ResponseStatusException(NOT_FOUND, "User not found")
        );

        Asset asset = assetRepository.findByIdAndUser_Id(id, user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Asset not found"));

        return toAssetResponse(asset);
    }

    public Page<AssetResponse> list(int page, int size, String filter, String sort, Principal principal) {
        var user = userRepository.findByUsername(principal.getName()).orElseThrow(
                () -> new ResponseStatusException(NOT_FOUND, "User not found")
        );

        Page<Asset> assets;
        Pageable pageable = PageRequest.of(page, size, queryHelper.buildSort(sort));
        Specification<Asset> spec = queryHelper.buildSpecification(filter, sort);
        spec = spec.and(
                (root, query, criteriaBuilder) ->
                        criteriaBuilder.equal(root.join("user").get("id"), user.getId())
        );

        try {
            assets = assetRepository.findAll(spec, pageable);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }

        List<AssetResponse> responses = assets.getContent().stream()
                .map(this::toAssetResponse)
                .toList();
        return new PageImpl<>(responses, pageable, assets.getTotalElements());
    }

    @Audited(entityName = "ASSET", action = AuditAction.UPDATE)
    @Transactional
    public AssetResponse update(Integer id, UpdateAssetRequest request, Principal principal) {
        validationService.validate(request);

        var user = userRepository.findByUsername(principal.getName()).orElseThrow(
                () -> new ResponseStatusException(NOT_FOUND, "User not found")
        );

        Asset asset = assetRepository.findByIdAndUser_Id(id, user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Asset not found"));

        if (request.getName() != null && !request.getName().isBlank()) asset.setName(request.getName());
        if (request.getType() != null) asset.setType(request.getType());
        if (request.getSymbol() != null) asset.setSymbol(request.getSymbol());
        if (request.getQuantity() != null) asset.setQuantity(request.getQuantity());
        if (request.getPurchasePrice() != null) asset.setPurchasePrice(request.getPurchasePrice());
        if (request.getCurrentPrice() != null) {
            asset.setCurrentPrice(request.getCurrentPrice());
            asset.setPriceProvider("manual");
            asset.setLastPriceSyncedAt(OffsetDateTime.now(ZoneOffset.UTC));
        }
        if (request.getCurrency() != null && !request.getCurrency().isBlank()) asset.setCurrency(request.getCurrency());
        if (request.getPurchaseDate() != null) asset.setPurchaseDate(request.getPurchaseDate());
        if (request.getNotes() != null) asset.setNotes(request.getNotes());

        assetRepository.save(asset);
        log.info("Asset updated: {}", asset.getId());

        return toAssetResponse(asset);
    }

    @Audited(entityName = "ASSET", action = AuditAction.DELETE)
    public void delete(Integer id, Principal principal) {
        var user = userRepository.findByUsername(principal.getName()).orElseThrow(
                () -> new ResponseStatusException(NOT_FOUND, "User not found")
        );

        Asset asset = assetRepository.findByIdAndUser_Id(id, user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Asset not found"));

        assetRepository.delete(asset);
        log.info("Asset soft-deleted: {}", id);
    }

    /**
     * Portfolio-wide summary: total cost/value/PnL, broken down by asset type.
     * NOTE: assumes a single currency across assets for simple aggregation;
     * for true multi-currency support you'd convert to a base currency first.
     */
    public AssetSummaryResponse getSummary(Principal principal) {
        var user = userRepository.findByUsername(principal.getName()).orElseThrow(
                () -> new ResponseStatusException(NOT_FOUND, "User not found")
        );

        List<Asset> assets = assetRepository.findAllByUser_Id(user.getId());

        BigDecimal totalCost = BigDecimal.ZERO;
        BigDecimal totalValue = BigDecimal.ZERO;

        Map<AssetType, List<Asset>> grouped = assets.stream()
                .collect(Collectors.groupingBy(Asset::getType));

        List<AssetSummaryResponse.AssetTypeBreakdown> breakdown = new ArrayList<>();

        for (var entry : grouped.entrySet()) {
            BigDecimal typeCost = BigDecimal.ZERO;
            BigDecimal typeValue = BigDecimal.ZERO;
            for (Asset a : entry.getValue()) {
                typeCost = typeCost.add(cost(a));
                typeValue = typeValue.add(value(a));
            }
            totalCost = totalCost.add(typeCost);
            totalValue = totalValue.add(typeValue);

            breakdown.add(AssetSummaryResponse.AssetTypeBreakdown.builder()
                    .type(entry.getKey())
                    .count(entry.getValue().size())
                    .totalCost(typeCost)
                    .totalValue(typeValue)
                    .profitLoss(typeValue.subtract(typeCost))
                    .build());
        }

        BigDecimal totalPnl = totalValue.subtract(totalCost);
        BigDecimal totalPnlPct = totalCost.compareTo(BigDecimal.ZERO) > 0
                ? totalPnl.divide(totalCost, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                : BigDecimal.ZERO;

        breakdown.sort(Comparator.comparing(b -> b.getType().name()));

        List<String> currencies = assets.stream()
                .map(asset -> asset.getCurrency() != null && !asset.getCurrency().isBlank()
                        ? asset.getCurrency().trim().toUpperCase()
                        : "IDR")
                .distinct()
                .sorted()
                .toList();

        return AssetSummaryResponse.builder()
                .totalCost(totalCost)
                .totalValue(totalValue)
                .totalProfitLoss(totalPnl)
                .totalProfitLossPercentage(totalPnlPct)
                .currencies(currencies)
                .hasMixedCurrencies(currencies.size() > 1)
                .breakdown(breakdown)
                .build();
    }

    /**
     * Explicitly refreshes current market prices for all eligible symbol-bearing assets owned by the user
     * via the modular {@link MarketDataRouterService}.
     */
    @Audited(entityName = "ASSET", action = AuditAction.UPDATE)
    @Transactional
    public AssetPriceRefreshResponse refreshPrices(Principal principal, boolean forceRefresh) {
        var user = userRepository.findByUsername(principal.getName()).orElseThrow(
                () -> new ResponseStatusException(NOT_FOUND, "User not found")
        );

        List<Asset> assets = assetRepository.findAllByUser_Id(user.getId());
        int totalEligible = 0;
        int updatedCount = 0;
        int unchangedCount = 0;
        int skippedCount = 0;
        Set<String> providersUsed = new LinkedHashSet<>();
        List<AssetResponse> updatedAssets = new ArrayList<>();

        for (Asset asset : assets) {
            if (asset.getSymbol() == null || asset.getSymbol().isBlank()) {
                continue;
            }
            totalEligible++;

            Optional<MarketQuoteResult> quoteOpt = marketDataRouterService.resolveQuote(
                    new MarketQuoteRequest(asset.getType(), asset.getSymbol(), asset.getCurrency()),
                    forceRefresh
            );
            if (quoteOpt.isEmpty() || quoteOpt.get().price() == null) {
                skippedCount++;
                continue;
            }

            MarketQuoteResult quote = quoteOpt.get();
            providersUsed.add(quote.providerId());
            OffsetDateTime syncTime = quote.fetchedAt() != null ? quote.fetchedAt() : OffsetDateTime.now(ZoneOffset.UTC);

            boolean priceChanged = asset.getCurrentPrice() == null || quote.price().compareTo(asset.getCurrentPrice()) != 0;
            boolean providerChanged = !Objects.equals(quote.providerId(), asset.getPriceProvider());

            asset.setLastPriceSyncedAt(syncTime);
            if (priceChanged || providerChanged) {
                asset.setCurrentPrice(quote.price());
                asset.setPriceProvider(quote.providerId());
                assetRepository.save(asset);
                updatedAssets.add(toAssetResponse(asset));
                updatedCount++;
            } else {
                assetRepository.save(asset);
                unchangedCount++;
            }
        }

        return AssetPriceRefreshResponse.builder()
                .totalEligible(totalEligible)
                .updatedCount(updatedCount)
                .unchangedCount(unchangedCount)
                .skippedCount(skippedCount)
                .providersUsed(new ArrayList<>(providersUsed))
                .updatedAssets(updatedAssets)
                .build();
    }

    private BigDecimal cost(Asset a) {
        return a.getPurchasePrice().multiply(a.getQuantity());
    }

    private BigDecimal value(Asset a) {
        return a.getCurrentPrice().multiply(a.getQuantity());
    }

    private AssetResponse toAssetResponse(Asset asset) {
        BigDecimal totalCost = cost(asset);
        BigDecimal totalValue = value(asset);
        BigDecimal profitLoss = totalValue.subtract(totalCost);
        BigDecimal profitLossPct = totalCost.compareTo(BigDecimal.ZERO) > 0
                ? profitLoss.divide(totalCost, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                : BigDecimal.ZERO;

        return AssetResponse.builder()
                .id(asset.getId())
                .name(asset.getName())
                .type(asset.getType())
                .symbol(asset.getSymbol())
                .quantity(asset.getQuantity())
                .purchasePrice(asset.getPurchasePrice())
                .currentPrice(asset.getCurrentPrice())
                .currency(asset.getCurrency())
                .purchaseDate(asset.getPurchaseDate())
                .notes(asset.getNotes())
                .priceProvider(asset.getPriceProvider())
                .lastPriceSyncedAt(asset.getLastPriceSyncedAt())
                .totalCost(totalCost)
                .totalValue(totalValue)
                .profitLoss(profitLoss)
                .profitLossPercentage(profitLossPct)
                .createdBy(asset.getCreatedBy())
                .createdDate(asset.getCreationDate())
                .lastModifiedBy(asset.getLastModifiedBy())
                .lastModifiedDate(asset.getLastModifiedDate())
                .build();
    }
}