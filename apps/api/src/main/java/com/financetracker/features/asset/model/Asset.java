package com.financetracker.features.asset.model;

import com.financetracker.common.Auditable;
import com.financetracker.features.user.model.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@SQLDelete(sql = "UPDATE assets SET is_deleted = true, deleted_date = CURRENT_TIMESTAMP WHERE id = ?")
@SQLRestriction(value = "is_deleted = false")
@EntityListeners(AuditingEntityListener.class)
@Table(name = "assets")
public class Asset extends Auditable<String> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AssetType type;

    /**
     * Ticker/symbol for STOCK, FOREX pair (e.g. BBCA, USD/IDR), or crypto pair (e.g. BTC/USDT).
     * Not applicable for PROPERTY/VEHICLE/etc, so nullable.
     */
    private String symbol;

    @Column(nullable = false, precision = 20, scale = 8)
    @Builder.Default
    private BigDecimal quantity = BigDecimal.ONE;

    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal purchasePrice;

    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal currentPrice;

    @Column(nullable = false, length = 10)
    @Builder.Default
    private String currency = "IDR";

    private LocalDate purchaseDate;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "price_provider", length = 50)
    private String priceProvider;

    @Column(name = "last_price_synced_at")
    private OffsetDateTime lastPriceSyncedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}
