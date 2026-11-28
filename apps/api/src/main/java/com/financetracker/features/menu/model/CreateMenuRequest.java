package com.financetracker.features.menu.model;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreateMenuRequest {
    @NotBlank
    private String name;

    private String path;

    private String icon;

    private Integer order;

    private Integer parentId;

    private Integer moduleId;
}
