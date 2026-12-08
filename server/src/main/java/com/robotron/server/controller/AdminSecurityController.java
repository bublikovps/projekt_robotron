package com.robotron.server.controller;

import com.robotron.server.dto.admin.PermissionResponse;
import com.robotron.server.dto.admin.RoleResponse;
import com.robotron.server.repository.PermissionRepository;
import com.robotron.server.repository.RoleRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;


@Tag(
        name = "Identity & Access Management",
        description = """
                Verwaltung von Rollen,
                Berechtigungen und
                Sicherheitsrichtlinien.
                """
)
@RestController
@RequestMapping("/api/admin/security")
public class AdminSecurityController {

    private final RoleRepository roleRepository;

    private final PermissionRepository
            permissionRepository;

    public AdminSecurityController(

            RoleRepository roleRepository,

            PermissionRepository
                    permissionRepository

    ) {

        this.roleRepository =
                roleRepository;

        this.permissionRepository =
                permissionRepository;

    }

    @Operation(
            summary = "Alle Rollen laden",
            description = """
                    Liefert alle definierten
                    Systemrollen inklusive
                    Beschreibung und Anzahl
                    der Berechtigungen.
                    """
    )
    @GetMapping("/roles")
    public ResponseEntity<?> getRoles() {

        List<RoleResponse> result =

                roleRepository
                        .findAll()
                        .stream()
                        .map(role ->
                                new RoleResponse(

                                        role.getId(),

                                        role.getName(),

                                        role.getDescription(),

                                        role.getPermissions()
                                                .size()

                                )
                        )
                        .toList();

        return ResponseEntity.ok(
                result
        );

    }

    @Operation(
            summary = "Alle Berechtigungen laden",
            description = """
                    Liefert sämtliche
                    Berechtigungen des
                    Identity & Access
                    Management Systems.
                    """
    )
    @GetMapping("/permissions")
    public ResponseEntity<?> getPermissions() {

        List<PermissionResponse> result =

                permissionRepository
                        .findAll()
                        .stream()
                        .map(permission ->
                                new PermissionResponse(

                                        permission.getId(),

                                        permission.getName(),

                                        permission.getDescription()

                                )
                        )
                        .toList();

        return ResponseEntity.ok(
                result
        );

    }
}