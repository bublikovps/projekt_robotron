package com.robotron.server.controller;

import com.robotron.server.dto.employee.EmployeeCreateRequest;
import com.robotron.server.dto.employee.EmployeeDetailsResponse;
import com.robotron.server.dto.employee.EmployeeResponse;
import com.robotron.server.dto.employee.EmployeeUpdateRequest;
import com.robotron.server.security.audit.Audited;
import com.robotron.server.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/employees")
@Tag(
        name = "Employee Management",
        description = "Verwaltung von Mitarbeitern"
)
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    @Operation(summary = "Aktive Mitarbeiter laden")
    public List<EmployeeResponse> getAllEmployees() {
        return employeeService.getAllEmployees();
    }

    @GetMapping("/archived")
    @Operation(summary = "Archivierte Mitarbeiter laden")
    public List<EmployeeResponse> getArchivedEmployees() {
        return employeeService.getArchivedEmployees();
    }

    @GetMapping("/all")
    @Operation(summary = "Alle Mitarbeiter inklusive Archiv laden")
    public List<EmployeeResponse> getAllEmployeesIncludingArchived() {
        return employeeService.getAllEmployeesIncludingArchived();
    }

    @GetMapping("/pending-accounts/count")
    @Operation(summary = "Anzahl Mitarbeiter ohne Benutzerkonto")
    public Map<String, Long> getPendingAccountCount() {
        return Map.of("count", employeeService.countEmployeesWithoutAccount());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Employee Details")
    public EmployeeDetailsResponse getEmployeeDetails(@PathVariable Long id) {
        return employeeService.getEmployeeDetails(id);
    }

    @PostMapping
    @Audited(module = "HR", action = "EMPLOYEE_CREATED", targetType = "EMPLOYEE")
    @Operation(summary = "Mitarbeiter erstellen")
    public ResponseEntity<?> createEmployee(@Valid @RequestBody EmployeeCreateRequest request) {
        return ResponseEntity.ok(employeeService.createEmployee(request));
    }

    @PutMapping("/{id}")
    @Audited(module = "HR", action = "EMPLOYEE_UPDATED", targetType = "EMPLOYEE")
    @Operation(summary = "Mitarbeiter bearbeiten")
    public ResponseEntity<?> updateEmployee(@PathVariable Long id, @Valid @RequestBody EmployeeUpdateRequest request) {
        return ResponseEntity.ok(employeeService.updateEmployee(id, request));
    }

    @DeleteMapping("/{id}")
    @Audited(module = "HR", action = "EMPLOYEE_ARCHIVED", targetType = "EMPLOYEE")
    @Operation(summary = "Mitarbeiter archivieren")
    public ResponseEntity<?> archiveEmployee(@PathVariable Long id) {
        employeeService.archiveEmployee(id);
        return ResponseEntity.ok(Map.of("message", "Mitarbeiter archiviert."));
    }

    @PutMapping("/{id}/restore")
    @Audited(module = "HR", action = "EMPLOYEE_RESTORED", targetType = "EMPLOYEE")
    @Operation(summary = "Mitarbeiter wiederherstellen")
    public ResponseEntity<?> restoreEmployee(@PathVariable Long id) {
        employeeService.restoreEmployee(id);
        return ResponseEntity.ok(Map.of("message", "Mitarbeiter wiederhergestellt."));
    }

    @DeleteMapping("/{id}/permanent")
    @Audited(module = "HR", action = "EMPLOYEE_DELETED_PERMANENT", targetType = "EMPLOYEE")
    @Operation(summary = "Mitarbeiter dauerhaft löschen")
    public ResponseEntity<?> permanentlyDeleteEmployee(@PathVariable Long id) {
        employeeService.permanentlyDeleteEmployee(id);
        return ResponseEntity.ok(Map.of("message", "Mitarbeiter dauerhaft gelöscht."));
    }
}