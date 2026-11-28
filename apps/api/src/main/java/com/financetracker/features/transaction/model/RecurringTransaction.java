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

import java.time.LocalDate;

import static jakarta.persistence.GenerationType.IDENTITY;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@SQLDelete(sql = "UPDATE recurring_transactions SET is_deleted = true, deleted_date = CURRENT_TIMESTAMP WHERE id = ?")
@SQLRestriction(value = "is_deleted = false")
@EntityListeners(AuditingEntityListener.class)
@Table(name = "recurring_transactions")
public class RecurringTransaction extends Auditable<String> {

    @Id
    @GeneratedValue(strategy = IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RecurrencePeriod period;

    @Column(nullable = false)
    private Integer frequency; // every X period

    @Column(nullable = false)
    private LocalDate startDate;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

}

