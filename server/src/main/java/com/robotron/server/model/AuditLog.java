package com.robotron.server.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "actor_login", nullable = false, length = 100, updatable = false)
    private String actorLogin;

    @Column(name = "module", nullable = false, length = 50, updatable = false)
    private String module;

    @Column(name = "action", nullable = false, length = 100, updatable = false)
    private String action;

    @Column(name = "target_type", length = 50, updatable = false)
    private String targetType;

    @Column(name = "target_id", length = 100, updatable = false)
    private String targetId;

    @Column(name = "details", length = 1000, updatable = false)
    private String details;

    @Column(name = "ip_address", length = 64, updatable = false)
    private String ipAddress;

    public AuditLog() {
    }

    public AuditLog(
            String actorLogin,
            String module,
            String action,
            String targetType,
            String targetId,
            String details,
            String ipAddress
    ) {
        this.createdAt = LocalDateTime.now();
        this.actorLogin = actorLogin;
        this.module = module;
        this.action = action;
        this.targetType = targetType;
        this.targetId = targetId;
        this.details = details;
        this.ipAddress = ipAddress;
    }

    public Long getId() { return id; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getActorLogin() { return actorLogin; }
    public String getModule() { return module; }
    public String getAction() { return action; }
    public String getTargetType() { return targetType; }
    public String getTargetId() { return targetId; }
    public String getDetails() { return details; }
    public String getIpAddress() { return ipAddress; }
}
