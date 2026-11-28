package com.financetracker.features.r2.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PresignPartRequest {

    @NotNull(message = "Part number is required")
    @Min(value = 1, message = "Part number must be between 1 and 10000")
    @Max(value = 10000, message = "Part number must be between 1 and 10000")
    private Integer partNumber;
}
