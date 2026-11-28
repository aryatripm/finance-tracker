package com.financetracker.features.audit.service;

import com.financetracker.features.audit.model.*;
import com.financetracker.features.audit.repository.AuditLogRepository;
import com.financetracker.util.QueryHelper;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.time.OffsetDateTime;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final QueryHelper<AuditLog> queryHelper;
    private final ObjectMapper objectMapper;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(String entityName, String entityId, AuditAction action, String performedBy,
                       Object oldValue, Object newValue, AuditStatus status, String errorMessage) {
        try {
            String oldValStr = safeSerialize(oldValue);
            String newValStr = safeSerialize(newValue);

            AuditLog auditEntry = AuditLog.builder()
                    .entityName(entityName)
                    .entityId(entityId)
                    .action(action)
                    .status(status)
                    .performedBy(performedBy)
                    .performedAt(OffsetDateTime.now())
                    .oldValue(oldValStr)
                    .newValue(newValStr)
                    .errorMessage(errorMessage)
                    .build();
            try {
                auditLogRepository.saveAndFlush(auditEntry);
            } catch (Throwable t) {
                // ensure nothing bubbles up from repository/DB
                log.error("Failed to persist audit log: {}", t.getMessage(), t);
                try {
                    TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                } catch (Exception ignored) {
                }
            }
        } catch (Throwable t) {
            // catch Throwable to ensure Errors (like StackOverflowError) don't break business logic
            log.error("Failed to write audit log safely: {}", t.getMessage(), t);
        }
    }

    // Safe serializer: tries to JSON serialize, but falls back to lightweight representation on failure
    private String safeSerialize(Object obj) {
        if (obj == null) return null;
        try {
            // primitives and simple wrappers
            if (obj instanceof CharSequence || obj instanceof Number || obj instanceof Boolean) return obj.toString();
            // Collections/Maps: try JSON
            try {
                return objectMapper.writeValueAsString(obj);
            } catch (Throwable t) {
                // fallback below
            }
            // Fallback: return class name and id if available
            StringBuilder sb = new StringBuilder();
            sb.append(obj.getClass().getSimpleName());
            Object id = extractId(obj);
            if (id != null) sb.append("(id=").append(id).append(")");
            else sb.append("@").append(Integer.toHexString(System.identityHashCode(obj)));
            return sb.toString();
        } catch (Throwable t) {
            // last-resort fallback
            try {
                return obj.toString();
            } catch (Throwable t2) {
                return "<unserializable>";
            }
        }
    }

    private Object extractId(Object obj) {
        if (obj == null) return null;
        try {
            // try getter getId()
            try {
                Method m = obj.getClass().getMethod("getId");
                if (m != null) return m.invoke(obj);
            } catch (NoSuchMethodException ignored) {
            }
            // try field 'id'
            try {
                Field f = obj.getClass().getDeclaredField("id");
                f.setAccessible(true);
                return f.get(obj);
            } catch (NoSuchFieldException ignored) {
            }
        } catch (Throwable t) {
            // ignore
        }
        return null;
    }

    public Page<AuditLogResponse> list(int page, int size, String filter, String sort) {
        Pageable pageable = PageRequest.of(page, size, queryHelper.buildSort(sort));
        Specification<AuditLog> spec = queryHelper.buildSpecification(filter, sort);
        Page<AuditLog> logs;
        try {
            logs = auditLogRepository.findAll(spec, pageable);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
        List<AuditLogResponse> responses = logs.getContent().stream().map(this::toResponse).collect(Collectors.toList());
        return new PageImpl<>(responses, pageable, logs.getTotalElements());
    }

    public AuditLogResponse get(Long id) {
        AuditLog log = auditLogRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Audit log not found"));
        return toResponse(log);
    }

    private AuditLogResponse toResponse(AuditLog log) {
        return AuditLogResponse.builder()
                .id(log.getId())
                .entityName(log.getEntityName())
                .entityId(log.getEntityId())
                .action(log.getAction())
                .status(log.getStatus())
                .performedBy(log.getPerformedBy())
                .performedAt(log.getPerformedAt())
                .oldValue(log.getOldValue())
                .newValue(log.getNewValue())
                .errorMessage(log.getErrorMessage())
                .requestMethod(log.getRequestMethod())
                .requestPath(log.getRequestPath())
                .build();
    }
}
