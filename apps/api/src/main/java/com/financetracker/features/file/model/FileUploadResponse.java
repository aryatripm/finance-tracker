package com.financetracker.features.file.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FileUploadResponse {
    private String uploadId;
    private String filename;
    private Long totalSize;
    private Integer totalChunks;
    private Integer uploadedChunks;
    private boolean completed;
    private StorageType storageType;
    private String url;
}
