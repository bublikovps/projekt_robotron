package com.robotron.server.controller;

import com.robotron.server.model.AuditLog;
import com.robotron.server.service.AuditLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(
        name = "Security Audit Log",
        description = "Revisionssicheres Protokoll sicherheitsrelevanter und geschäftskritischer Aktionen."
)
@RestController
@RequestMapping("/api/admin/audit-logs")
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @Operation(
            summary = "Audit-Protokoll laden",
            description = "Liefert die letzten 250 protokollierten System- und Sicherheitsereignisse."
    )
    @GetMapping
    public ResponseEntity<List<AuditLog>> getRecentAuditLogs() {
        return ResponseEntity.ok(auditLogService.getRecentLogs());
    }
}
