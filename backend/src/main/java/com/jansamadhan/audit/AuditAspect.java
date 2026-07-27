package com.jansamadhan.audit;

import com.jansamadhan.service.AuditLogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
public class AuditAspect {

    private final AuditLogService auditLogService;

    @AfterReturning(pointcut = "@annotation(auditable)")
    public void logAuditActivity(JoinPoint joinPoint, Auditable auditable) {
        try {
            String userId = SecurityContextHolder.getContext().getAuthentication().getName();
            String action = auditable.action();
            String entityType = joinPoint.getTarget().getClass().getSimpleName();
            
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
            String ipAddress = request.getRemoteAddr();
            
            StringBuilder details = new StringBuilder("Args: ");
            for (Object arg : joinPoint.getArgs()) {
                details.append(arg != null ? arg.toString() : "null").append("; ");
            }

            auditLogService.logAction(userId, action, entityType, null, ipAddress, details.toString());
        } catch (Exception e) {
            log.error("Failed to log audit activity", e);
        }
    }
}
