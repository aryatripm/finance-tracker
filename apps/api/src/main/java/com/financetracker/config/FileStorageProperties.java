package com.financetracker.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "application.file")
@Data
public class FileStorageProperties {
    /**
     * Temporary directory where chunks are stored before assembly.
     */
    private String tempDir = "uploads/tmp";

    /**
     * Final storage directory for completed files.
     */
    private String storageDir = "uploads/files";

    /**
     * Default chunk size (bytes) offered to client if not provided.
     */
    private Long chunkSize = 5 * 1024 * 1024L; // 5MB
}

