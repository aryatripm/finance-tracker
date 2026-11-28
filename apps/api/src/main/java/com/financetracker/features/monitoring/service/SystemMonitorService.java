package com.financetracker.features.monitoring.service;

import com.financetracker.features.monitoring.model.SystemMetric;
import com.financetracker.features.monitoring.model.SystemMetricResponse;
import com.financetracker.features.monitoring.repository.SystemMetricRepository;
import com.sun.management.OperatingSystemMXBean;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.lang.management.ManagementFactory;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;
import java.util.function.Function;

@Slf4j
@Service
@RequiredArgsConstructor
public class SystemMonitorService {

    private final SystemMetricRepository systemMetricRepository;

    /**
     * Collects a snapshot of current server resource usage and persists it.
     * Runs every 60 seconds. Adjust fixedRate to change sampling frequency
     * (more frequent = finer graphs but more rows to store/clean up).
     */
    @Scheduled(fixedRate = 60_000)
    public void collectMetrics() {
        try {
            SystemMetric metric = buildSnapshot();
            systemMetricRepository.save(metric);
        } catch (Exception e) {
            log.error("Failed to collect system metrics: {}", e.getMessage(), e);
        }
    }

    /**
     * Removes metrics older than the retention window so the table doesn't grow unbounded.
     * Runs daily at 03:00.
     */
    @Scheduled(cron = "0 0 3 * * *")
    @Transactional
    public void cleanupOldMetrics() {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(30);
        long deleted = systemMetricRepository.deleteByRecordedAtBefore(cutoff);
        log.info("Cleaned up {} system metric rows older than {}", deleted, cutoff);
    }

    /**
     * Live, uncached snapshot of current resource usage (not persisted).
     */
    public SystemMetricResponse getCurrent() {
        return toResponse(buildSnapshot());
    }

    /**
     * Historical metrics between [from, to]. If bucketMinutes is provided, points are
     * averaged into buckets of that size so the response stays small/readable on charts
     * even over long ranges (e.g. 30 days at 1-minute resolution would be ~43k points).
     */
    public List<SystemMetricResponse> getHistory(LocalDateTime from, LocalDateTime to, Integer bucketMinutes) {
        if (from == null || to == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "from and to are required");
        }
        if (from.isAfter(to)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "from must be before to");
        }

        List<SystemMetric> metrics = systemMetricRepository.findByRecordedAtBetweenOrderByRecordedAtAsc(from, to);

        if (bucketMinutes == null || bucketMinutes <= 0 || metrics.isEmpty()) {
            return metrics.stream().map(this::toResponse).toList();
        }

        return bucket(metrics, bucketMinutes);
    }

    // ===================== bucketing / averaging =====================

    private List<SystemMetricResponse> bucket(List<SystemMetric> metrics, int bucketMinutes) {
        Map<Long, List<SystemMetric>> buckets = new TreeMap<>();
        for (SystemMetric m : metrics) {
            long epochMinute = m.getRecordedAt().toEpochSecond(ZoneOffset.UTC) / 60;
            long bucketKey = (epochMinute / bucketMinutes) * bucketMinutes;
            buckets.computeIfAbsent(bucketKey, k -> new ArrayList<>()).add(m);
        }

        List<SystemMetricResponse> result = new ArrayList<>();
        for (var entry : buckets.entrySet()) {
            List<SystemMetric> group = entry.getValue();
            SystemMetric last = group.get(group.size() - 1);
            result.add(SystemMetricResponse.builder()
                    .recordedAt(group.get(group.size() / 2).getRecordedAt())
                    .cpuLoadPercent(avg(group, SystemMetric::getCpuLoadPercent))
                    .memoryTotalBytes(last.getMemoryTotalBytes())
                    .memoryUsedBytes(round(avgLong(group, SystemMetric::getMemoryUsedBytes)))
                    .memoryLoadPercent(avg(group, SystemMetric::getMemoryLoadPercent))
                    .diskTotalBytes(last.getDiskTotalBytes())
                    .diskUsedBytes(round(avgLong(group, SystemMetric::getDiskUsedBytes)))
                    .diskLoadPercent(avg(group, SystemMetric::getDiskLoadPercent))
                    .networkRxBytes(round(avgLong(group, SystemMetric::getNetworkRxBytes)))
                    .networkTxBytes(round(avgLong(group, SystemMetric::getNetworkTxBytes)))
                    .systemLoadAverage(avg(group, SystemMetric::getSystemLoadAverage))
                    .build());
        }
        return result;
    }

    private Double avg(List<SystemMetric> group, Function<SystemMetric, Double> extractor) {
        List<Double> values = group.stream().map(extractor).filter(Objects::nonNull).toList();
        return values.isEmpty() ? null : values.stream().mapToDouble(Double::doubleValue).average().orElse(0);
    }

    private Double avgLong(List<SystemMetric> group, Function<SystemMetric, Long> extractor) {
        List<Long> values = group.stream().map(extractor).filter(Objects::nonNull).toList();
        return values.isEmpty() ? null : values.stream().mapToLong(Long::longValue).average().orElse(0);
    }

    private Long round(Double value) {
        return value == null ? null : Math.round(value);
    }

    // ===================== snapshot collection =====================

    private SystemMetric buildSnapshot() {
        OperatingSystemMXBean osBean = (OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();

        double cpuLoad = osBean.getCpuLoad();           // 0.0 - 1.0, or negative if unavailable
        double loadAverage = osBean.getSystemLoadAverage(); // -1 on platforms without support (e.g. Windows)

        long memoryTotal = osBean.getTotalMemorySize();
        long memoryFree = osBean.getFreeMemorySize();
        long memoryUsed = memoryTotal - memoryFree;

        File root = new File("/");
        long diskTotal = root.getTotalSpace();
        long diskFree = root.getUsableSpace();
        long diskUsed = diskTotal - diskFree;

        long[] network = readNetworkBytes();

        SystemMetric.SystemMetricBuilder builder = SystemMetric.builder()
                .recordedAt(LocalDateTime.now())
                .cpuLoadPercent(cpuLoad >= 0 ? round2(cpuLoad * 100) : null)
                .memoryTotalBytes(memoryTotal)
                .memoryUsedBytes(memoryUsed)
                .memoryLoadPercent(memoryTotal > 0 ? round2((memoryUsed * 100.0) / memoryTotal) : null)
                .diskTotalBytes(diskTotal)
                .diskUsedBytes(diskUsed)
                .diskLoadPercent(diskTotal > 0 ? round2((diskUsed * 100.0) / diskTotal) : null)
                .systemLoadAverage(loadAverage >= 0 ? round2(loadAverage) : null);

        if (network != null) {
            builder.networkRxBytes(network[0]).networkTxBytes(network[1]);
        }

        return builder.build();
    }

    /**
     * Best-effort cumulative RX/TX bytes across all non-loopback interfaces, read from
     * /proc/net/dev (Linux only). Returns null on platforms where this isn't available
     * (Windows/macOS) — values are cumulative since boot, so to graph throughput,
     * diff consecutive points on the client (bytes delta / time delta).
     */
    private long[] readNetworkBytes() {
        File procNetDev = new File("/proc/net/dev");
        if (!procNetDev.exists()) {
            return null;
        }
        long rx = 0;
        long tx = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(procNetDev))) {
            String line;
            int lineNum = 0;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                if (lineNum <= 2) continue; // header lines
                String[] parts = line.trim().split(":");
                if (parts.length < 2) continue;
                String iface = parts[0].trim();
                if (iface.equals("lo")) continue;
                String[] stats = parts[1].trim().split("\\s+");
                if (stats.length < 9) continue;
                rx += Long.parseLong(stats[0]); // bytes received
                tx += Long.parseLong(stats[8]); // bytes transmitted
            }
        } catch (Exception e) {
            log.warn("Failed to read network stats from /proc/net/dev: {}", e.getMessage());
            return null;
        }
        return new long[]{rx, tx};
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private SystemMetricResponse toResponse(SystemMetric metric) {
        return SystemMetricResponse.builder()
                .recordedAt(metric.getRecordedAt())
                .cpuLoadPercent(metric.getCpuLoadPercent())
                .memoryTotalBytes(metric.getMemoryTotalBytes())
                .memoryUsedBytes(metric.getMemoryUsedBytes())
                .memoryLoadPercent(metric.getMemoryLoadPercent())
                .diskTotalBytes(metric.getDiskTotalBytes())
                .diskUsedBytes(metric.getDiskUsedBytes())
                .diskLoadPercent(metric.getDiskLoadPercent())
                .networkRxBytes(metric.getNetworkRxBytes())
                .networkTxBytes(metric.getNetworkTxBytes())
                .systemLoadAverage(metric.getSystemLoadAverage())
                .build();
    }
}
