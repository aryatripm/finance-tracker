package com.financetracker.features.audit.listener;

import com.financetracker.features.audit.model.AuditAction;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.event.spi.*;
import org.hibernate.persister.entity.EntityPersister;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class HibernateAuditListener implements PostInsertEventListener, PostUpdateEventListener, PostDeleteEventListener {

    private final ApplicationEventPublisher eventPublisher;

    @Override
    public boolean requiresPostCommitHandling(EntityPersister persister) {
        return false;
    }

    @Override
    public void onPostInsert(PostInsertEvent event) {
        processEvent(event.getEntity(), event.getPersister(), AuditAction.CREATE, null, event.getState());
    }

    @Override
    public void onPostUpdate(PostUpdateEvent event) {
        Object[] oldState = event.getOldState();
        if (oldState == null) {
            oldState = new Object[event.getState().length];
        }
        processEvent(event.getEntity(), event.getPersister(), AuditAction.UPDATE, oldState, event.getState());
    }

    @Override
    public void onPostDelete(PostDeleteEvent event) {
        processEvent(event.getEntity(), event.getPersister(), AuditAction.DELETE, event.getDeletedState(), null);
    }

    private void processEvent(Object entity, EntityPersister persister, AuditAction action, Object[] oldStateObj, Object[] newStateObj) {
        try {
            Class<?> entityClass = entity.getClass();
            String className = entityClass.getName();

            // Handle Hibernate Proxies gracefully
            if (className.contains("$HibernateProxy$")) {
                entityClass = entityClass.getSuperclass();
                className = entityClass.getName();
            }

            // Target only application entities
            if (!className.startsWith("com.financetracker.features.")) return;

            // Exclude audit & metrics models to prevent infinite loops and clutter
            if (className.contains(".audit.model.") ||
                className.contains(".monitoring.model.") ||
                className.contains(".auth.model.")) {
                return;
            }

            String entityName = entityClass.getSimpleName().replaceAll("([a-z])([A-Z]+)", "$1_$2").toUpperCase();
            String entityId = extractEntityId(entity);
            String performedBy = getPerformedBy();

            String[] propertyNames = persister.getPropertyNames();
            Map<String, Object> oldMap = extractStateMap(propertyNames, oldStateObj);
            Map<String, Object> newMap = extractStateMap(propertyNames, newStateObj);

            eventPublisher.publishEvent(new AuditLogEvent(this, entityName, entityId, action, performedBy, oldMap, newMap));
        } catch (Exception e) {
            log.error("Failed to process hibernate audit event", e);
        }
    }

    private String getPerformedBy() {
        try {
            var auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.getPrincipal() != null) {
                return auth.getName();
            }
        } catch (Exception e) {
            // ignore
        }
        return "SYSTEM";
    }

    private Map<String, Object> extractStateMap(String[] propertyNames, Object[] stateArr) {
        if (propertyNames == null || stateArr == null) return null;
        Map<String, Object> map = new HashMap<>();
        for (int i = 0; i < propertyNames.length; i++) {
            Object val = stateArr[i];
            if (val == null) continue;

            if (val instanceof java.util.Collection || val instanceof java.util.Map) {
                // Skip collections to prevent lazy loading exceptions and massive JSON blobs
                continue;
            }

            if (val.getClass().getName().startsWith("com.financetracker.features.")) {
                String nestedId = extractEntityId(val);
                if (nestedId != null) {
                    map.put(propertyNames[i], val.getClass().getSimpleName().split("\\$")[0] + "{id=" + nestedId + "}");
                }
            } else {
                map.put(propertyNames[i], val);
            }
        }
        return map;
    }

    private String extractEntityId(Object entity) {
        if (entity == null) return null;
        try {
            Method getIdMethod = entity.getClass().getMethod("getId");
            Object idVal = getIdMethod.invoke(entity);
            if (idVal != null) return idVal.toString();
        } catch (Exception ignored) {}

        Class<?> current = entity.getClass();
        while (current != null && current != Object.class) {
            try {
                Field idField = current.getDeclaredField("id");
                idField.setAccessible(true);
                Object idVal = idField.get(entity);
                if (idVal != null) return idVal.toString();
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            } catch (Exception e) {
                break;
            }
        }
        return null;
    }
}
