package com.robotron.server.controller;

import com.robotron.server.dto.employeeaccount.CreateEmployeeAccountRequest;
import com.robotron.server.service.EmployeeAccountService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/employees/{employeeId}/account")
@Tag(
        name = "Employee Identity Management",
        description = """
                Verwaltung von Mitarbeiterkonten,
                Rollen und Zugriffsrechten.
                """
)
public class EmployeeAccountController {

    private final EmployeeAccountService
            employeeAccountService;

    public EmployeeAccountController(
            EmployeeAccountService employeeAccountService
    ) {

        this.employeeAccountService =
                employeeAccountService;

    }

    @Operation(
            summary = "Benutzerkonto für Mitarbeiter erstellen",
            description = """
                    Erstellt ein Benutzerkonto
                    für einen bestehenden Mitarbeiter.

                    Das System erzeugt automatisch
                    ein temporäres Passwort.

                    Beim ersten Login ist eine
                    Passwortänderung verpflichtend.
                    """
    )
    @PostMapping
        @PreAuthorize("hasAuthority('EMPLOYEE_ACCOUNT_CREATE')")
    public ResponseEntity<?> createAccountForEmployee(

            @PathVariable
            Long employeeId,

            @Valid
            @RequestBody
            CreateEmployeeAccountRequest request

    ) {

        employeeAccountService
                .createAccountForEmployee(
                        employeeId,
                        request
                );

        return ResponseEntity.ok(

                Map.of(

                        "message",

                        "Benutzerkonto erfolgreich erstellt."

                )

        );

    }

    @Operation(
            summary = "Benutzerkonto sperren",
            description = """
                    Deaktiviert das Konto
                    eines Mitarbeiters.
                    """
    )
    @PutMapping("/lock")
        @PreAuthorize("hasAuthority('EMPLOYEE_ACCOUNT_LOCK')")
    public ResponseEntity<?> lockAccount(

            @PathVariable
            Long employeeId

    ) {

        employeeAccountService
                .lockAccount(
                        employeeId
                );

        return ResponseEntity.ok(

                Map.of(
                        "message",
                        "Benutzerkonto gesperrt."
                )

        );

    }

    @Operation(
            summary = "Benutzerkonto entsperren",
            description = """
                    Aktiviert ein gesperrtes Konto.
                    """
    )
    @PutMapping("/unlock")
        @PreAuthorize("hasAuthority('EMPLOYEE_ACCOUNT_UNLOCK')")

    public ResponseEntity<?> unlockAccount(

            @PathVariable
            Long employeeId

    ) {

        employeeAccountService
                .unlockAccount(
                        employeeId
                );

        return ResponseEntity.ok(

                Map.of(
                        "message",
                        "Benutzerkonto entsperrt."
                )

        );

    }

    @Operation(
            summary = "Passwortänderung erzwingen",
            description = """
                    Beim nächsten Login
                    muss der Benutzer
                    sein Passwort ändern.
                    """
    )
    @PutMapping("/force-password-change")
        @PreAuthorize("hasAuthority('EMPLOYEE_ACCOUNT_FORCE_PASSWORD_CHANGE')")
    public ResponseEntity<?> forcePasswordChange(

            @PathVariable
            Long employeeId

    ) {

        employeeAccountService
                .forcePasswordChange(
                        employeeId
                );

        return ResponseEntity.ok(

                Map.of(
                        "message",
                        "Passwortänderung aktiviert."
                )

        );

    }

    @Operation(
            summary = "Benutzerkonto trennen",
            description = """
                    Entfernt die Verbindung
                    zwischen Mitarbeiter
                    und Benutzerkonto.

                    Das Benutzerkonto
                    bleibt erhalten.
                    """
    )
    @DeleteMapping
        @PreAuthorize("hasAuthority('EMPLOYEE_ACCOUNT_UNLINK')")
    public ResponseEntity<?> unlinkAccount(

            @PathVariable
            Long employeeId

    ) {

        employeeAccountService
                .unlinkAccount(
                        employeeId
                );

        return ResponseEntity.ok(

                Map.of(
                        "message",
                        "Benutzerkonto getrennt."
                )

        );

    }

    @Operation(
            summary = "Temporäres Passwort erzeugen",
            description = """
                    Erstellt ein neues
                    temporäres Passwort.

                    Beim nächsten Login
                    muss der Benutzer
                    sein Passwort ändern.
                    """
    )
    @PutMapping("/reset-password")
        @PreAuthorize("hasAuthority('EMPLOYEE_ACCOUNT_RESET_PASSWORD')")
    public ResponseEntity<?> resetPassword(

            @PathVariable
            Long employeeId

    ) {

        employeeAccountService
                .resetPassword(
                        employeeId
                );

        return ResponseEntity.ok(

                Map.of(

                        "message",

                        "Temporäres Passwort erzeugt."

                )

        );

    }

}