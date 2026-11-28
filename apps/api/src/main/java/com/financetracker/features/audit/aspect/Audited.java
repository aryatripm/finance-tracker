package com.financetracker.features.audit.aspect;

import com.financetracker.features.audit.model.AuditAction;
import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Audited {
    AuditAction action();
    String entityName();
}
