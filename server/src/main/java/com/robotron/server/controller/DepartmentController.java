package com.robotron.server.controller;

import com.robotron.server.dto.department.DepartmentCreateRequest;
import com.robotron.server.dto.department.DepartmentResponse;
import com.robotron.server.dto.department.DepartmentUpdateRequest;
import com.robotron.server.security.audit.Audited;
import com.robotron.server.service.DepartmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/departments")
@Tag(
        name = "Department Management",
        description = "Verwaltung von Abteilungen"
)
public class DepartmentController {

    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @GetMapping
    @Operation(summary = "Aktive Abteilungen laden")
    public List<DepartmentResponse> getAllDepartments() {
        return departmentService.getAllDepartments();
    }

    @GetMapping("/archived")
    @Operation(summary = "Archivierte Abteilungen laden")
    public List<DepartmentResponse> getArchivedDepartments() {
        return departmentService.getArchivedDepartments();
    }

    @GetMapping("/all")
    @Operation(summary = "Alle Abteilungen inklusive Archiv laden")
    public List<DepartmentResponse> getAllDepartmentsIncludingArchived() {
        return departmentService.getAllDepartmentsIncludingArchived();
    }

    @PostMapping
    @Audited(module = "ORG", action = "DEPARTMENT_CREATED", targetType = "DEPARTMENT")
    @Operation(summary = "Abteilung erstellen")
    public ResponseEntity<?> createDepartment(@Valid @RequestBody DepartmentCreateRequest request) {
        return ResponseEntity.ok(departmentService.createDepartment(request));
    }

    @PutMapping("/{id}")
    @Audited(module = "ORG", action = "DEPARTMENT_UPDATED", targetType = "DEPARTMENT")
    @Operation(summary = "Abteilung bearbeiten")
    public ResponseEntity<?> updateDepartment(@PathVariable Long id, @Valid @RequestBody DepartmentUpdateRequest request) {
        return ResponseEntity.ok(departmentService.updateDepartment(id, request));
    }

    @DeleteMapping("/{id}")
    @Audited(module = "ORG", action = "DEPARTMENT_ARCHIVED", targetType = "DEPARTMENT")
    @Operation(summary = "Abteilung archivieren")
    public ResponseEntity<?> archiveDepartment(@PathVariable Long id) {
        departmentService.archiveDepartment(id);
        return ResponseEntity.ok(Map.of("message", "Abteilung archiviert."));
    }

    @PutMapping("/{id}/restore")
    @Audited(module = "ORG", action = "DEPARTMENT_RESTORED", targetType = "DEPARTMENT")
    @Operation(summary = "Abteilung wiederherstellen")
    public ResponseEntity<?> restoreDepartment(@PathVariable Long id) {
        departmentService.restoreDepartment(id);
        return ResponseEntity.ok(Map.of("message", "Abteilung wiederhergestellt."));
    }

    @DeleteMapping("/{id}/permanent")
    @Audited(module = "ORG", action = "DEPARTMENT_DELETED_PERMANENT", targetType = "DEPARTMENT")
    @Operation(summary = "Abteilung dauerhaft löschen")
    public ResponseEntity<?> permanentlyDeleteDepartment(@PathVariable Long id) {
        departmentService.permanentlyDeleteDepartment(id);
        return ResponseEntity.ok(Map.of("message", "Abteilung dauerhaft gelöscht."));
    }
}
