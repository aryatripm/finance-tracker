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
public class EmailForwardRequest {
    @NotBlank(message = "Raw email content is required")
    private String rawContent;
}
