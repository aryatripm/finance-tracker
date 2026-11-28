package com.financetracker.common;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Temporal;
import lombok.*;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.Date;

import static jakarta.persistence.TemporalType.TIMESTAMP;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class Auditable<U> {

    @CreatedBy
    @Column(
            nullable = false,
            updatable = false
    )
    protected U createdBy;

    @CreatedDate
    @Temporal(TIMESTAMP)
    @Column(
            nullable = false,
            updatable = false
    )
    protected Date creationDate;

    @LastModifiedBy
    @Column(insertable = false)
    protected U lastModifiedBy;

    @LastModifiedDate
    @Temporal(TIMESTAMP)
    @Column(insertable = false)
    protected Date lastModifiedDate;

    @Column(name = "is_deleted")
    private boolean deleted = false;

    @Temporal(TIMESTAMP)
    @Column(name = "deleted_date", insertable = false)
    private Date deletedDate;
}
