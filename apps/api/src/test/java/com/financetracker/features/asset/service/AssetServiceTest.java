package com.financetracker.features.asset.service;

import com.financetracker.BaseIntegrationTest;
import com.financetracker.features.asset.marketdata.MarketDataRouterService;
import com.financetracker.features.asset.marketdata.MarketQuoteRequest;
import com.financetracker.features.asset.marketdata.MarketQuoteResult;
import com.financetracker.features.asset.model.AssetType;
import com.financetracker.features.asset.model.CreateAssetRequest;
import com.financetracker.features.asset.model.UpdateAssetRequest;
import com.financetracker.features.asset.repository.AssetRepository;
import com.financetracker.features.user.model.User;
import com.financetracker.features.user.repository.UserRepository;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.*;

@Transactional
class AssetServiceTest extends BaseIntegrationTest {

    @Autowired
    private AssetService assetService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AssetRepository assetRepository;

    @MockitoBean
    private MarketDataRouterService marketDataRouterService;

    private Principal principal;
    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(UUID.randomUUID());
        testUser.setUsername("testuser");
        testUser.setPassword("password");
        testUser.setEmail("test@example.com");
        userRepository.save(testUser);

        principal = mock(Principal.class);
        when(principal.getName()).thenReturn(testUser.getUsername());
    }

    @Test
    void testCreateAssetSuccess() {
        CreateAssetRequest request = CreateAssetRequest.builder()
                .name("Bitcoin")
                .type(AssetType.CRYPTO)
                .symbol("BTC/USD")
                .quantity(new BigDecimal("0.5"))
                .purchasePrice(new BigDecimal("50000"))
                .currency("USD")
                .purchaseDate(LocalDate.now())
                .build();

        var response = assetService.create(request, principal);

        assertNotNull(response.getId());
        assertEquals("Bitcoin", response.getName());
        assertEquals(new BigDecimal("50000"), response.getPurchasePrice());
        assertEquals(new BigDecimal("50000"), response.getCurrentPrice()); // Default to purchase price
    }

    @Test
    void testCreateAssetValidationError() {
        CreateAssetRequest request = CreateAssetRequest.builder()
                .name("") // Blank name
                .type(AssetType.CRYPTO)
                .quantity(new BigDecimal("0.5"))
                .purchasePrice(new BigDecimal("50000"))
                .build();

        assertThrows(ConstraintViolationException.class, () -> assetService.create(request, principal));
    }

    @Test
    void testGetAssetSuccess() {
        var createRequest = CreateAssetRequest.builder()
                .name("Ethereum")
                .type(AssetType.CRYPTO)
                .quantity(BigDecimal.ONE)
                .purchasePrice(new BigDecimal("3000"))
                .build();
        var created = assetService.create(createRequest, principal);

        var retrieved = assetService.get(created.getId(), principal);

        assertEquals("Ethereum", retrieved.getName());
        assertEquals(created.getId(), retrieved.getId());
    }

    @Test
    void testGetAssetNotFound() {
        assertThrows(ResponseStatusException.class, () -> assetService.get(999, principal));
    }
    
    @Test
    void testGetAssetForbidden() {
        var createRequest = CreateAssetRequest.builder()
                .name("Solana")
                .type(AssetType.CRYPTO)
                .quantity(BigDecimal.ONE)
                .purchasePrice(new BigDecimal("150"))
                .build();
        var created = assetService.create(createRequest, principal);

        // Create another user
        User otherUser = new User();
        otherUser.setId(UUID.randomUUID());
        otherUser.setUsername("otheruser");
        otherUser.setPassword("password");
        otherUser.setEmail("other@example.com");
        userRepository.save(otherUser);

        Principal otherPrincipal = mock(Principal.class);
        when(otherPrincipal.getName()).thenReturn(otherUser.getUsername());

        assertThrows(ResponseStatusException.class, () -> assetService.get(created.getId(), otherPrincipal));
    }

    @Test
    void testUpdateAssetSuccess() {
        var createRequest = CreateAssetRequest.builder()
                .name("Old Name")
                .type(AssetType.STOCK)
                .quantity(BigDecimal.ONE)
                .purchasePrice(new BigDecimal("100"))
                .build();
        var created = assetService.create(createRequest, principal);

        var updateRequest = UpdateAssetRequest.builder()
                .name("New Name")
                .currentPrice(new BigDecimal("150"))
                .build();
        var updated = assetService.update(created.getId(), updateRequest, principal);

        assertEquals("New Name", updated.getName());
        assertEquals(new BigDecimal("150"), updated.getCurrentPrice());
    }

    @Test
    void testDeleteAssetSuccess() {
        var createRequest = CreateAssetRequest.builder()
                .name("To Be Deleted")
                .type(AssetType.PROPERTY)
                .quantity(BigDecimal.ONE)
                .purchasePrice(new BigDecimal("100000"))
                .build();
        var created = assetService.create(createRequest, principal);

        assetService.delete(created.getId(), principal);

        assertThrows(ResponseStatusException.class, () -> assetService.get(created.getId(), principal));
    }

    @Test
    void testGetSummarySuccess() {
        assetService.create(CreateAssetRequest.builder()
                .name("Asset 1")
                .type(AssetType.STOCK)
                .quantity(new BigDecimal("10"))
                .purchasePrice(new BigDecimal("100"))
                .currentPrice(new BigDecimal("150")) // Value = 1500, Cost = 1000
                .build(), principal);

        assetService.create(CreateAssetRequest.builder()
                .name("Asset 2")
                .type(AssetType.STOCK)
                .quantity(new BigDecimal("5"))
                .purchasePrice(new BigDecimal("200"))
                .currentPrice(new BigDecimal("100")) // Value = 500, Cost = 1000
                .build(), principal);

        var summary = assetService.getSummary(principal);

        assertEquals(new BigDecimal("2000"), summary.getTotalCost());
        assertEquals(new BigDecimal("2000"), summary.getTotalValue());
        assertEquals(BigDecimal.ZERO.setScale(4), summary.getTotalProfitLossPercentage());
        assertFalse(summary.isHasMixedCurrencies());
        assertEquals(java.util.List.of("IDR"), summary.getCurrencies());
    }

    @Test
    void testGetSummaryDetectsMixedCurrencies() {
        assetService.create(CreateAssetRequest.builder()
                .name("Cash IDR")
                .type(AssetType.CASH)
                .quantity(BigDecimal.ONE)
                .purchasePrice(new BigDecimal("1000000"))
                .currency("IDR")
                .build(), principal);

        assetService.create(CreateAssetRequest.builder()
                .name("Bitcoin USD")
                .type(AssetType.CRYPTO)
                .symbol("BTC/USD")
                .quantity(BigDecimal.ONE)
                .purchasePrice(new BigDecimal("50000"))
                .currency("USD")
                .build(), principal);

        var summary = assetService.getSummary(principal);

        assertTrue(summary.isHasMixedCurrencies());
        assertEquals(java.util.List.of("IDR", "USD"), summary.getCurrencies());
    }

    @Test
    void testListDoesNotTriggerExternalMarketCallsAndRefreshPricesUpdatesAssets() {
        assetService.create(CreateAssetRequest.builder()
                .name("Bitcoin")
                .type(AssetType.CRYPTO)
                .symbol("BTC/USD")
                .quantity(new BigDecimal("0.5"))
                .purchasePrice(new BigDecimal("50000.00"))
                .currency("USD")
                .build(), principal);

        assetService.list(0, 10, "", "id desc", principal);
        verify(marketDataRouterService, never()).resolveQuote(any(), anyBoolean());

        when(marketDataRouterService.resolveQuote(any(MarketQuoteRequest.class), eq(true)))
                .thenReturn(Optional.of(new MarketQuoteResult(
                        new BigDecimal("92000.00"),
                        "alphavantage",
                        "BTC/USD",
                        OffsetDateTime.now(ZoneOffset.UTC)
                )));

        var refreshResult = assetService.refreshPrices(principal, true);

        assertEquals(1, refreshResult.getTotalEligible());
        assertEquals(1, refreshResult.getUpdatedCount());
        assertEquals(java.util.List.of("alphavantage"), refreshResult.getProvidersUsed());
        assertEquals(new BigDecimal("92000.00"), refreshResult.getUpdatedAssets().get(0).getCurrentPrice());
        assertEquals("alphavantage", refreshResult.getUpdatedAssets().get(0).getPriceProvider());
    }
}
