package com.financetracker.features.r2.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompleteMultipartRequest {

    @NotEmpty(message = "Parts list cannot be empty")
    @Valid
    private List<PartETagDto> parts;
}
