package com.financetracker.features.webhook.model;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreateTransactionWebhookRequest {
    @NotBlank(message = "Date is required (yyyy-MM-dd)")
    private String date;

    @NotBlank(message = "Description is required")
    private String description;

    @NotBlank(message = "Amount is required")
    private String amount;

    private String type;

    private String source;
}