package com.financetracker.features.asset.service;

import com.financetracker.features.asset.model.*;
import com.financetracker.features.asset.repository.AssetRepository;
import com.financetracker.features.user.model.User;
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
    private final AlphaVantageService alphaVantageService;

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
        if (request.getCurrentPrice() != null) asset.setCurrentPrice(request.getCurrentPrice());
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

        return AssetSummaryResponse.builder()
                .totalCost(totalCost)
                .totalValue(totalValue)
                .totalProfitLoss(totalPnl)
                .totalProfitLossPercentage(totalPnlPct)
                .breakdown(breakdown)
                .build();
    }

    private BigDecimal cost(Asset a) {
        return a.getPurchasePrice().multiply(a.getQuantity());
    }

    private BigDecimal value(Asset a) {
        return a.getCurrentPrice().multiply(a.getQuantity());
    }

    private AssetResponse toAssetResponse(Asset asset) {
        // try to fetch live price when symbol present and update stored currentPrice
        try {
            if (asset.getSymbol() != null && !asset.getSymbol().isBlank()) {
                BigDecimal live = alphaVantageService.fetchCurrentPrice(asset.getType(), asset.getSymbol(), asset.getCurrency());
                if (live != null) {
                    BigDecimal existing = asset.getCurrentPrice();
                    if (existing == null || live.equals(BigDecimal.ZERO) || live.compareTo(existing) != 0) {
                        asset.setCurrentPrice(live);
                        try {
                            assetRepository.save(asset);
                        } catch (Exception e) {
                            log.warn("Failed to persist updated currentPrice for asset {}: {}", asset.getId(), e.getMessage());
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.warn("Failed to fetch live price for asset {}: {}", asset.getId(), e.getMessage());
        }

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