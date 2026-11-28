package com.financetracker.features.file.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UploadChunkResponse {
    private Integer uploadedChunks;
    private boolean completed;
    private String storagePath;
}

