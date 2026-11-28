package com.financetracker.features.audit.model;

import lombok.*;
import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLogResponse {
    private Long id;
    private String entityName;
    private String entityId;
    private AuditAction action;
    private AuditStatus status;
    private String performedBy;
    private OffsetDateTime performedAt;
    private String oldValue;
    private String newValue;
    private String errorMessage;
    private String requestMethod;
    private String requestPath;
}
