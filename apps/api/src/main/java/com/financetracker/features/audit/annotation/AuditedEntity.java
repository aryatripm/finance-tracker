package com.financetracker.features.audit.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Indicates that all INSERT, UPDATE, and DELETE operations on this entity
 * should be automatically recorded in the audit log via Hibernate event listeners.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface AuditedEntity {
    /**
     * Optional explicit name for the entity. If omitted, the default class name is used.
     */
    String entityName() default "";
}
