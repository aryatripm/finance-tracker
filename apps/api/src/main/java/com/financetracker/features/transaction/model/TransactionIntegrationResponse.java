package com.financetracker.features.transaction.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransactionIntegrationResponse {
    private Integer id;
    private String integrationName;
    private String channel;
    private String displayName;
    private String status;
    private String verificationUrl;
    private String lastErrorMessage;
    private LocalDateTime integrationDate;
    private LocalDateTime lastSyncedAt;
    private Integer syncedCount;
    private String userId;
}
