package com.financetracker.features.role.model;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreateRoleRequest {
    @NotNull
    private String name;

    private List<ModulePermissionsDto> modules;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ModulePermissionsDto {
        @NotNull
        private Integer moduleId;
        @NotNull
        private Set<String> permissions;
    }
}
