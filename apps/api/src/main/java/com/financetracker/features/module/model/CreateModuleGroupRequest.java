package com.financetracker.features.module.model;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreateModuleGroupRequest {
    @NotNull
    private String name;
    
    private String icon;
    private String dashboardUrl;
}
