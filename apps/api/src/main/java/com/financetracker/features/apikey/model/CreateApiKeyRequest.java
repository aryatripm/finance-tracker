package com.financetracker.features.apikey.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateApiKeyRequest {
    @NotBlank(message = "API Key name is required")
    private String name;
}

