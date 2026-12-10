package com.robotron.server.service;

import com.robotron.server.model.AuditLog;
import com.robotron.server.repository.AuditLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(
            String actorLogin,
            String module,
            String action,
            String targetType,
            String targetId,
            String details,
            String ipAddress
    ) {
        AuditLog entry = new AuditLog(
                actorLogin != null ? actorLogin : "SYSTEM",
                module,
                action,
                targetType,
                targetId,
                truncate(details, 1000),
                ipAddress
        );
        auditLogRepository.save(entry);
    }

    public List<AuditLog> getRecentLogs() {
        return auditLogRepository.findTop250ByOrderByCreatedAtDesc();
    }

    private String truncate(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength - 3) + "...";
    }
}
