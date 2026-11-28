package com.financetracker.features.r2.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InitMultipartRequest {

    @NotBlank(message = "Filename must not be blank")
    private String filename;

    @Min(value = 1, message = "Total chunks must be at least 1")
    private Integer totalChunks;

    @Min(value = 1, message = "Total size must be greater than 0")
    private Long totalSize;

    private String contentType;
}
