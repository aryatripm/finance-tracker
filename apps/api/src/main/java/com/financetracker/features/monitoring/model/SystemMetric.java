package com.financetracker.features.monitoring.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "system_metrics")
public class SystemMetric {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "recorded_at", nullable = false)
    private LocalDateTime recordedAt;

    @Column(name = "cpu_load_percent")
    private Double cpuLoadPercent;

    @Column(name = "memory_total_bytes")
    private Long memoryTotalBytes;

    @Column(name = "memory_used_bytes")
    private Long memoryUsedBytes;

    @Column(name = "memory_load_percent")
    private Double memoryLoadPercent;

    @Column(name = "disk_total_bytes")
    private Long diskTotalBytes;

    @Column(name = "disk_used_bytes")
    private Long diskUsedBytes;

    @Column(name = "disk_load_percent")
    private Double diskLoadPercent;

    @Column(name = "network_rx_bytes")
    private Long networkRxBytes;

    @Column(name = "network_tx_bytes")
    private Long networkTxBytes;

    @Column(name = "system_load_average")
    private Double systemLoadAverage;
}
