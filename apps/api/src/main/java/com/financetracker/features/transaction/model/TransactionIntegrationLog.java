package com.financetracker.features.transaction.model;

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

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@SQLDelete(sql = "UPDATE transaction_integration_logs SET is_deleted = true, deleted_date = CURRENT_TIMESTAMP WHERE id = ?")
@SQLRestriction(value = "is_deleted = false")
@EntityListeners(AuditingEntityListener.class)
@Table(name = "transaction_integration_logs")
public class TransactionIntegrationLog extends Auditable<String> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "log_timestamp")
    private LocalDateTime timestamp;

    private String sender;

    @Column(columnDefinition = "text")
    private String content;

    private String status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
}
