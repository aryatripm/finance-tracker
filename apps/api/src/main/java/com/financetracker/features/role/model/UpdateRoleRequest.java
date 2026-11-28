package com.financetracker.features.role.model;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdateRoleRequest {
    @NotNull
    private UUID id;
    @NotNull
    private String name;
    @NotNull
    private List<CreateRoleRequest.ModulePermissionsDto> modules;
}
