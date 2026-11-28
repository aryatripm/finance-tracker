package com.financetracker.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "application.r2")
@Data
public class R2Properties {
    private String endpoint = "";
    private String accessKeyId = "";
    private String secretAccessKey = "";
    private String bucketName = "";
    private String publicUrl = "";
    private Integer presignedExpiryMinutes = 60;
    private Long maxFileSize = 500 * 1024 * 1024L; // 500MB default
    private String region = "auto";
}
