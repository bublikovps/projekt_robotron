package com.robotron.server.security.audit;

import com.robotron.server.service.AuditLogService;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Parameter;
import java.util.ArrayList;
import java.util.List;

@Aspect
@Component
public class AuditAspect {

    private static final Logger log = LoggerFactory.getLogger(AuditAspect.class);

    private final AuditLogService auditLogService;

    public AuditAspect(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @AfterReturning(pointcut = "@annotation(audited)")
    public void logAuditedAction(JoinPoint joinPoint, Audited audited) {
        try {
            String actorLogin = resolveActorLogin();
            String ipAddress = resolveClientIp();
            String targetId = extractTargetId(joinPoint);
            String details = buildDetails(joinPoint);

            auditLogService.record(
                    actorLogin,
                    audited.module(),
                    audited.action(),
                    audited.targetType().isBlank() ? null : audited.targetType(),
                    targetId,
                    details,
                    ipAddress
            );
        } catch (Exception e) {
            log.error("Audit-Protokollierung fehlgeschlagen fuer Aktion {}", audited.action(), e);
        }
    }

    private String resolveActorLogin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null || "anonymousUser".equals(auth.getName())) {
            return "SYSTEM";
        }
        return auth.getName();
    }

    private String resolveClientIp() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            return null;
        }
        HttpServletRequest request = attrs.getRequest();
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private String extractTargetId(JoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Parameter[] parameters = signature.getMethod().getParameters();
        Object[] args = joinPoint.getArgs();

        for (int i = 0; i < parameters.length; i++) {
            String paramName = parameters[i].getName();
            if ((paramName.equals("id") || paramName.endsWith("Id")) && args[i] != null) {
                return String.valueOf(args[i]);
            }
        }
        return null;
    }

    private String buildDetails(JoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Parameter[] parameters = signature.getMethod().getParameters();
        Object[] args = joinPoint.getArgs();
        List<String> parts = new ArrayList<>();

        for (int i = 0; i < parameters.length; i++) {
            Object val = args[i];
            if (val == null) continue;
            String name = parameters[i].getName();
            if (name.toLowerCase().contains("password")) continue;

            if (val instanceof Number || val instanceof String || val instanceof Boolean) {
                parts.add(name + "=" + val);
            } else {
                parts.add(name + "=" + val.getClass().getSimpleName());
            }
        }
        return parts.isEmpty() ? null : String.join(", ", parts);
    }
}
