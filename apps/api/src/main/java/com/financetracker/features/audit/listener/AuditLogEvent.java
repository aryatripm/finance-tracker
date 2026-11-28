package com.financetracker.features.audit.listener;

import com.financetracker.features.audit.model.AuditAction;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class AuditLogEvent extends ApplicationEvent {
    private final String entityName;
    private final String entityId;
    private final AuditAction action;
    private final String performedBy;
    private final Object oldValue;
    private final Object newValue;

    public AuditLogEvent(Object source, String entityName, String entityId, AuditAction action, String performedBy, Object oldValue, Object newValue) {
        super(source);
        this.entityName = entityName;
        this.entityId = entityId;
        this.action = action;
        this.performedBy = performedBy;
        this.oldValue = oldValue;
        this.newValue = newValue;
    }
}
