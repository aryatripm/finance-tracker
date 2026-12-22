package com.financetracker.features.asset.controller;

import com.financetracker.BaseIntegrationTest;
import com.financetracker.features.asset.marketdata.MarketDataRouterService;
import com.financetracker.features.asset.marketdata.MarketQuoteRequest;
import com.financetracker.features.asset.marketdata.MarketQuoteResult;
import com.financetracker.features.asset.model.AssetType;
import com.financetracker.features.asset.model.CreateAssetRequest;
import com.financetracker.features.user.model.User;
import com.financetracker.features.user.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Transactional
class AssetControllerTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private MarketDataRouterService marketDataRouterService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(UUID.randomUUID());
        testUser.setUsername("testuser");
        testUser.setPassword("password");
        testUser.setEmail("test@example.com");
        userRepository.save(testUser);
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"ADMIN"})
    void testCreateAssetSuccess() throws Exception {
        CreateAssetRequest request = CreateAssetRequest.builder()
                .name("Gold")
                .type(AssetType.GOLD)
                .quantity(new BigDecimal("10"))
                .purchasePrice(new BigDecimal("100"))
                .build();

        mockMvc.perform(post("/api/v1/assets/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Gold"))
                .andExpect(jsonPath("$.data.type").value("GOLD"));
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"ADMIN"})
    void testCreateAssetValidationError() throws Exception {
        CreateAssetRequest request = CreateAssetRequest.builder()
                .name("") // Blank name
                .build();

        mockMvc.perform(post("/api/v1/assets/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testCreateAssetUnauthorized() throws Exception {
        CreateAssetRequest request = CreateAssetRequest.builder()
                .name("Gold")
                .type(AssetType.GOLD)
                .quantity(new BigDecimal("10"))
                .purchasePrice(new BigDecimal("100"))
                .build();

        mockMvc.perform(post("/api/v1/assets/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"ADMIN"})
    void testGetAssetNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/assets/999")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"ADMIN"})
    void testRefreshPricesEndpoint_ReturnsSummary() throws Exception {
        CreateAssetRequest createRequest = CreateAssetRequest.builder()
                .name("USD Cash")
                .type(AssetType.FOREX)
                .symbol("USD/IDR")
                .quantity(new BigDecimal("100"))
                .purchasePrice(new BigDecimal("15500"))
                .currency("IDR")
                .build();

        mockMvc.perform(post("/api/v1/assets/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isOk());

        when(marketDataRouterService.resolveQuote(any(MarketQuoteRequest.class), anyBoolean()))
                .thenReturn(Optional.of(new MarketQuoteResult(
                        new BigDecimal("16150.00"),
                        "alphavantage",
                        "USD/IDR",
                        OffsetDateTime.now(ZoneOffset.UTC)
                )));

        mockMvc.perform(post("/api/v1/assets/refresh-prices?force=true")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalEligible").value(1))
                .andExpect(jsonPath("$.data.updatedCount").value(1))
                .andExpect(jsonPath("$.data.providersUsed[0]").value("alphavantage"))
                .andExpect(jsonPath("$.data.updatedAssets[0].priceProvider").value("alphavantage"));
    }
}
