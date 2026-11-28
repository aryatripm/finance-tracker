package com.financetracker.features.transaction.model;

import com.financetracker.features.user.model.UserResponse;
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
    private String status;
    private LocalDateTime integrationDate;
    private String userId;
}
