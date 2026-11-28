package com.financetracker.features.monitoring.controller;

import com.financetracker.features.monitoring.model.SystemMetricResponse;
import com.financetracker.features.monitoring.service.SystemMonitorService;
import com.financetracker.util.WebResponse;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/monitoring")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class SystemMonitorController {

    private final SystemMonitorService systemMonitorService;

    @GetMapping(path = "/current", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Get a live snapshot of current server resource usage", tags = {"Monitoring"})
    public WebResponse<SystemMetricResponse> current() {
        return WebResponse.<SystemMetricResponse>builder().data(systemMonitorService.getCurrent()).build();
    }

    @GetMapping(path = "/history", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Get historical server resource usage for a given time range", tags = {"Monitoring"})
    public WebResponse<List<SystemMetricResponse>> history(
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(value = "bucketMinutes", required = false) Integer bucketMinutes) {
        List<SystemMetricResponse> data = systemMonitorService.getHistory(from, to, bucketMinutes);
        return WebResponse.<List<SystemMetricResponse>>builder().data(data).build();
    }

    @GetMapping(path = "/history/recent", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Shortcut: get the last N minutes of resource usage history", tags = {"Monitoring"})
    public WebResponse<List<SystemMetricResponse>> recent(
            @RequestParam(value = "minutes", required = false, defaultValue = "60") Integer minutes,
            @RequestParam(value = "bucketMinutes", required = false) Integer bucketMinutes) {
        LocalDateTime to = LocalDateTime.now();
        LocalDateTime from = to.minusMinutes(minutes);
        List<SystemMetricResponse> data = systemMonitorService.getHistory(from, to, bucketMinutes);
        return WebResponse.<List<SystemMetricResponse>>builder().data(data).build();
    }
}
