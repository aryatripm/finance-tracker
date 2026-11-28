package com.financetracker.features.role.model;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RoleModuleResponse {
    @NotNull
    private Integer id;
    @NotNull
    private String name;
    @NotNull
    private Set<String> permissions;
}
