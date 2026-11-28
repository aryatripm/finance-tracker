package com.financetracker.features.menu.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdateMenuRequest {
    private String name;

    private String path;

    private String icon;

    private Integer order;

    private Integer parentId;

    private Integer moduleId;
}
