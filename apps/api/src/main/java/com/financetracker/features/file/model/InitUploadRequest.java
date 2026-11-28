package com.financetracker.features.file.model;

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
public class InitUploadRequest {
    @NotBlank
    private String filename;

    @Min(1)
    private Integer totalChunks;

    @Min(1)
    private Long totalSize;
}

