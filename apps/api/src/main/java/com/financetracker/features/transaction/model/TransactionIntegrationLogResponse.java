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
public class TransactionIntegrationLogResponse {
    private Integer id;
    private LocalDateTime timestamp;
    private String sender;
    private String content;
    private String status;
    private String integrationName;
    private String source;
    private Integer transactionId;
    private String userId;
}
