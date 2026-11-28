package com.financetracker.features.audit.listener;

import com.financetracker.features.audit.model.AuditStatus;
import com.financetracker.features.audit.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@Slf4j
public class AuditLogEventListener {

    private final AuditLogService auditLogService;

    // phase = BEFORE_COMMIT ensures that the AuditLog is written in a new transaction
    // right before the outer transaction commits, or AFTER_COMMIT to decouple completely.
    // We use AFTER_COMMIT with fallbackExecution=true to handle non-transactional contexts.
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void handleAuditLogEvent(AuditLogEvent event) {
        try {
            auditLogService.record(
                    event.getEntityName(),
                    event.getEntityId(),
                    event.getAction(),
                    event.getPerformedBy(),
                    event.getOldValue(),
                    event.getNewValue(),
                    AuditStatus.SUCCESS,
                    null
            );
        } catch (Exception e) {
            log.error("Failed to write audit log event", e);
        }
    }
}
