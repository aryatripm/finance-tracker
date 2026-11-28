package com.financetracker.features.r2.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PresignPartResponse {

    private String uploadId;
    private Integer partNumber;
    private String presignedUrl;
    private Instant expiresAt;
}
