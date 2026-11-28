package com.financetracker.features.module.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ModuleGroupResponse {
    private Integer id;
    private String name;
    private String icon;
    private String dashboardUrl;
    private List<ModuleResponse> modules;
}
