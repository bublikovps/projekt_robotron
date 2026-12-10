package com.robotron.server.controller;

import com.robotron.server.dto.admin.RoleChangeRequest;
import com.robotron.server.dto.admin.UserPermissionResponse;
import com.robotron.server.dto.admin.UserPermissionUpdateRequest;
import com.robotron.server.dto.user.UserResponse;
import com.robotron.server.security.audit.Audited;
import com.robotron.server.security.permissions.SecurityRoles;
import com.robotron.server.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(
        name = "Identity Administration",
        description = "Verwaltung von Benutzerkonten, Rollen, Berechtigungen und Sicherheitsoperationen."
)
@RestController
@RequestMapping("/api/admin/users")
public class AdminController {

    private static final Logger log = LoggerFactory.getLogger(AdminController.class);

    private final UserService userService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }

    @Operation(
            summary = "Alle Benutzerkonten laden",
            description = "Lädt die komplette Benutzerliste aus PostgreSQL."
    )
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsersForAdmin() {
        log.info("[ADMIN/DIRECTOR] Abfrage der Benutzerliste gestartet.");
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @Operation(
            summary = "Rolle eines Benutzerkontos ändern",
            description = "Ändert die Rolle eines Benutzers gemäß der RBAC-Hierarchie."
    )
    @Audited(module = "IAM", action = "USER_ROLE_CHANGED", targetType = "USER")
    @PutMapping("/{userId}/role")
    public ResponseEntity<Map<String, String>> changeUserRole(
            @PathVariable Long userId,
            @RequestBody RoleChangeRequest request
    ) {
        String newRoleName = request.getNewRoleName();
        boolean isDirector = isCurrentUserDirector();

        log.info("[ADMIN/DIRECTOR] Modifizierung der Rolle fuer User-ID: {} auf {}", userId, newRoleName);
        userService.changeUserRole(userId, newRoleName, isDirector);

        return ResponseEntity.ok(Map.of("message", "Rolle erfolgreich aktualisiert auf " + newRoleName));
    }

    @Operation(
            summary = "Individuelle Benutzerberechtigungen laden",
            description = "Liefert geerbte Rollenberechtigungen sowie benutzerspezifische GRANT/DENY-Überschreibungen."
    )
    @GetMapping("/{userId}/permissions")
    public ResponseEntity<List<UserPermissionResponse>> getUserPermissions(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.getUserPermissions(userId));
    }

    @Operation(
            summary = "Individuelle Benutzerberechtigungen aktualisieren",
            description = "Speichert benutzerspezifische Berechtigungs-Überschreibungen (GRANT / DENY) oberhalb der zugewiesenen Rolle."
    )
    @Audited(module = "IAM", action = "USER_PERMISSIONS_UPDATED", targetType = "USER")
    @PutMapping("/{userId}/permissions")
    public ResponseEntity<Map<String, String>> updateUserPermissions(
            @PathVariable Long userId,
            @RequestBody UserPermissionUpdateRequest request
    ) {
        userService.updateUserPermissions(userId, request);
        return ResponseEntity.ok(Map.of("message", "Benutzerberechtigungen erfolgreich gespeichert."));
    }

    @Operation(
            summary = "Benutzerkonto sperren",
            description = "Sperrt einen Benutzer durch Setzen des Active-Flags auf FALSE."
    )
    @Audited(module = "IAM", action = "USER_BLOCKED", targetType = "USER")
    @PutMapping("/{userId}/block")
    public ResponseEntity<Map<String, String>> blockUser(@PathVariable Long userId) {
        userService.blockUser(userId);
        return ResponseEntity.ok(Map.of("message", "Benutzer wurde gesperrt."));
    }

    @Operation(
            summary = "Benutzerkonto entsperren",
            description = "Entsperrt einen Benutzer durch Setzen des Active-Flags auf TRUE."
    )
    @Audited(module = "IAM", action = "USER_UNBLOCKED", targetType = "USER")
    @PutMapping("/{userId}/unblock")
    public ResponseEntity<Map<String, String>> unblockUser(@PathVariable Long userId) {
        userService.unblockUser(userId);
        return ResponseEntity.ok(Map.of("message", "Benutzer wurde entsperrt."));
    }

    @Operation(
            summary = "Benutzerkonto löschen",
            description = "Löscht einen Benutzer DSGVO-konform aus dem System."
    )
    @Audited(module = "IAM", action = "USER_DELETED", targetType = "USER")
    @DeleteMapping("/{userId}")
    public ResponseEntity<Map<String, String>> deleteUser(@PathVariable Long userId) {
        userService.deleteUser(userId, isCurrentUserDirector());
        return ResponseEntity.ok(Map.of("message", "Benutzer erfolgreich gelöscht."));
    }

    @Operation(
            summary = "Benutzerkonto anonymisieren",
            description = "Anonymisiert personenbezogene Daten eines Kunden DSGVO-konform."
    )
    @Audited(module = "DSGVO", action = "USER_ANONYMIZED", targetType = "USER")
    @PutMapping("/{userId}/anonymize")
    public ResponseEntity<Map<String, String>> anonymizeUser(@PathVariable Long userId) {
        userService.anonymizeUser(userId);
        return ResponseEntity.ok(Map.of("message", "Benutzer wurde DSGVO-konform anonymisiert."));
    }

    private boolean isCurrentUserDirector() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getAuthorities() == null) {
            return false;
        }
        return auth.getAuthorities().stream()
                .anyMatch(a -> SecurityRoles.DIRECTOR.equals(a.getAuthority()));
    }
}
