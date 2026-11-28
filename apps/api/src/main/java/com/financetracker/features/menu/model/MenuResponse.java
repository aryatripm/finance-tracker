package com.financetracker.features.menu.model;

import com.financetracker.features.module.model.ModuleResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MenuResponse {
    private Integer id;
    private String name;
    private String path;
    private String icon;
    private Integer order;
    private ModuleResponse module;
    private List<MenuResponse> children;
    private MenuResponse parent;
}
