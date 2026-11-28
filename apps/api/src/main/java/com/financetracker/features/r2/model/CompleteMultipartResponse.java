package com.financetracker.features.r2.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompleteMultipartResponse {

    private String uploadId;
    private String filename;
    private String storagePath;
    private String publicUrl;
    private boolean completed;
}
