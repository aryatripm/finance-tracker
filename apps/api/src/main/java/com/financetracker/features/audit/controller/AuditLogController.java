package com.financetracker.features.audit.controller;

import com.financetracker.features.audit.model.AuditLogResponse;
import com.financetracker.features.audit.service.AuditLogService;
import com.financetracker.util.PagingResponse;
import com.financetracker.util.WebResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/audit-logs")
@RequiredArgsConstructor
public class AuditLogController {

    private final AuditLogService auditLogService;

    @PreAuthorize("hasAuthority('AUDIT-LOGS_READ') or hasRole('ADMIN')")
    @GetMapping
    public WebResponse<List<AuditLogResponse>> list(@RequestParam(defaultValue = "0") int page,
                                                     @RequestParam(defaultValue = "10") int size,
                                                     @RequestParam(required = false) String filter,
                                                     @RequestParam(required = false) String sort) {
        Page<AuditLogResponse> responses = auditLogService.list(page, size, filter, sort);
        return WebResponse.<List<AuditLogResponse>>builder().data(responses.getContent()).paging(PagingResponse.builder()
                .currentPage(responses.getNumber())
                .totalPage(responses.getTotalPages())
                .size(responses.getSize())
                .totalItem(responses.getTotalElements())
                .build()).build();
    }

    @PreAuthorize("hasAuthority('AUDIT-LOGS_READ') or hasRole('ADMIN')")
    @GetMapping("/{id}")
    public WebResponse<AuditLogResponse> get(@PathVariable Long id) {
        AuditLogResponse response = auditLogService.get(id);
        return WebResponse.<AuditLogResponse>builder().data(response).build();
    }
}
