package com.financetracker.features.audit.aspect;

import com.financetracker.features.audit.model.AuditStatus;
import com.financetracker.features.audit.service.AuditLogService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class AuditAspect {

    private final AuditLogService auditLogService;
    private final HttpServletRequest httpServletRequest;
    private final ObjectMapper objectMapper;

    @Around("@annotation(audited)")
    public Object around(ProceedingJoinPoint joinPoint, Audited audited) throws Throwable {
        String performedBy = null;
        try {
            var auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.getPrincipal() != null) {
                performedBy = auth.getName();
            }
        } catch (Exception e) {
            // ignore
        }

        try {
            return joinPoint.proceed();
        } catch (Throwable e) {
            // Only log failures here! 
            // Successful entity state changes are now captured securely and accurately
            // by the HibernateAuditListener (Industry Standard Best Practice) 
            // which provides 100% accurate old and new values.
            try {
                auditLogService.record(
                        audited.entityName(), null, audited.action(), performedBy,
                        null, null, AuditStatus.FAILURE, e.getMessage()
                );
            } catch (Throwable ex) {
                log.error("Failed recording audit on exception: {}", ex.getMessage(), ex);
            }
            throw e;
        }
    }
}
