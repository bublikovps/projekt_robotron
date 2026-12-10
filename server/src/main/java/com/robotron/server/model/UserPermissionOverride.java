package com.robotron.server.model;

import com.robotron.server.model.enums.PermissionOverrideEffect;
import jakarta.persistence.*;

@Entity
@Table(
        name = "user_permission_overrides",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "permission_id"})
)
public class UserPermissionOverride {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "permission_id", nullable = false)
    private Permission permission;

    @Enumerated(EnumType.STRING)
    @Column(name = "effect", nullable = false, length = 16)
    private PermissionOverrideEffect effect;

    public UserPermissionOverride() {
    }

    public UserPermissionOverride(User user, Permission permission, PermissionOverrideEffect effect) {
        this.user = user;
        this.permission = permission;
        this.effect = effect;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Permission getPermission() { return permission; }
    public void setPermission(Permission permission) { this.permission = permission; }

    public PermissionOverrideEffect getEffect() { return effect; }
    public void setEffect(PermissionOverrideEffect effect) { this.effect = effect; }
}
