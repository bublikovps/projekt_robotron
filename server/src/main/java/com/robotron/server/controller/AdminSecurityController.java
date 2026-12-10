package com.robotron.server.controller;

import com.robotron.server.dto.admin.PermissionResponse;
import com.robotron.server.dto.admin.RolePermissionResponse;
import com.robotron.server.dto.admin.RolePermissionUpdateRequest;
import com.robotron.server.dto.admin.RoleResponse;
import com.robotron.server.exception.NotFoundException;
import com.robotron.server.model.Permission;
import com.robotron.server.model.Role;
import com.robotron.server.repository.PermissionRepository;
import com.robotron.server.repository.RoleRepository;
import com.robotron.server.security.audit.Audited;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Tag(
        name = "Identity & Access Management",
        description = "Verwaltung von Rollen, Berechtigungen und Sicherheitsrichtlinien."
)
@RestController
@RequestMapping("/api/admin/security")
public class AdminSecurityController {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    public AdminSecurityController(RoleRepository roleRepository, PermissionRepository permissionRepository) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
    }

    @Operation(
            summary = "Alle Rollen laden",
            description = "Liefert alle definierten Systemrollen inklusive Beschreibung und Anzahl der Berechtigungen."
    )
    @GetMapping("/roles")
    public ResponseEntity<List<RoleResponse>> getRoles() {
        List<RoleResponse> result = roleRepository.findAll().stream()
                .map(role -> new RoleResponse(
                        role.getId(),
                        role.getName(),
                        role.getDescription(),
                        role.getPermissions().size()
                ))
                .toList();

        return ResponseEntity.ok(result);
    }

    @Operation(
            summary = "Alle Berechtigungen laden",
            description = "Liefert sämtliche Berechtigungen des Identity & Access Management Systems."
    )
    @GetMapping("/permissions")
    public ResponseEntity<List<PermissionResponse>> getPermissions() {
        List<PermissionResponse> result = permissionRepository.findAll().stream()
                .map(permission -> new PermissionResponse(
                        permission.getId(),
                        permission.getName(),
                        permission.getDescription()
                ))
                .toList();

        return ResponseEntity.ok(result);
    }

    @Operation(
            summary = "Rollenberechtigungen laden",
            description = "Liefert alle Berechtigungen sowie die Information, welche davon der Rolle bereits zugewiesen sind."
    )
    @GetMapping("/roles/{roleId}/permissions")
    public ResponseEntity<List<RolePermissionResponse>> getRolePermissions(@PathVariable Long roleId) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new NotFoundException("Rolle nicht gefunden."));

        Set<Long> assignedPermissionIds = role.getPermissions().stream()
                .map(Permission::getId)
                .collect(Collectors.toSet());

        List<RolePermissionResponse> result = permissionRepository.findAll().stream()
                .map(permission -> new RolePermissionResponse(
                        permission.getId(),
                        permission.getName(),
                        permission.getDescription(),
                        assignedPermissionIds.contains(permission.getId())
                ))
                .toList();

        return ResponseEntity.ok(result);
    }

    @Operation(
            summary = "Rollenberechtigungen aktualisieren",
            description = "Ersetzt sämtliche Berechtigungen einer Rolle."
    )
    @Audited(module = "IAM", action = "ROLE_PERMISSIONS_UPDATED", targetType = "ROLE")
    @PutMapping("/roles/{roleId}/permissions")
    public ResponseEntity<Map<String, String>> updateRolePermissions(
            @PathVariable Long roleId,
            @RequestBody RolePermissionUpdateRequest request) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new NotFoundException("Rolle nicht gefunden."));

        Set<Long> permissionIds = request.getPermissionIds() != null ? request.getPermissionIds() : Set.of();
        Set<Permission> permissions = new HashSet<>(permissionRepository.findAllById(permissionIds));

        role.setPermissions(permissions);
        roleRepository.save(role);

        return ResponseEntity.ok(Map.of("message", "Rollenberechtigungen erfolgreich gespeichert."));
    }
}
