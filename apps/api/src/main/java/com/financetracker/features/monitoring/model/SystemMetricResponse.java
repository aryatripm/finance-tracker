package com.financetracker.features.monitoring.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SystemMetricResponse {
    private LocalDateTime recordedAt;
    private Double cpuLoadPercent;
    private Long memoryTotalBytes;
    private Long memoryUsedBytes;
    private Double memoryLoadPercent;
    private Long diskTotalBytes;
    private Long diskUsedBytes;
    private Double diskLoadPercent;
    private Long networkRxBytes;
    private Long networkTxBytes;
    private Double systemLoadAverage;
}