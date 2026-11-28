package com.financetracker.features.r2.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InitMultipartResponse {

    private String uploadId;
    private String r2UploadId;
    private String key;
    private Long chunkSize;
}
