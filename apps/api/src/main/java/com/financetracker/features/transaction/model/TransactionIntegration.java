package com.financetracker.features.transaction.model;

import com.financetracker.common.Auditable;
import com.financetracker.features.user.model.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true, exclude = {"user"})
@ToString(callSuper = true, exclude = {"user"})
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@SQLDelete(sql = "UPDATE transaction_integrations SET is_deleted = true, deleted_date = CURRENT_TIMESTAMP WHERE id = ?")
@SQLRestriction(value = "is_deleted = false")
@EntityListeners(AuditingEntityListener.class)
@Table(name = "transaction_integrations")
public class TransactionIntegration extends Auditable<String> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String integrationName;

    @Builder.Default
    @Column(name = "channel")
    private String channel = "EMAIL_FORWARD";

    @Column(name = "display_name")
    private String displayName;

    private String status;

    @Column(name = "verification_url", columnDefinition = "text")
    private String verificationUrl;

    @Column(name = "last_error_message", columnDefinition = "text")
    private String lastErrorMessage;

    @Column(name = "integration_date")
    private LocalDateTime integrationDate;

    @Column(name = "last_synced_at")
    private LocalDateTime lastSyncedAt;

    @Builder.Default
    @Column(name = "synced_count", nullable = false)
    private Integer syncedCount = 0;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
}
