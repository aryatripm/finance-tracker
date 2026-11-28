package com.financetracker.features.apikey.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ApiKeyResponse {
    private Integer id;
    private String apiKey;
    private String name;
    private boolean revoked;
}

