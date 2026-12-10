package com.robotron.server.controller;

import com.robotron.server.dto.softwarelicense.SoftwareLicenseCreateRequest;
import com.robotron.server.dto.softwarelicense.SoftwareLicenseResponse;
import com.robotron.server.dto.softwarelicense.SoftwareLicenseUpdateRequest;
import com.robotron.server.security.audit.Audited;
import com.robotron.server.service.SoftwareLicenseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(
        name = "Software License Management",
        description = "Verwaltung von Softwarelizenzen"
)
@RestController
@RequestMapping("/api/software-licenses")
public class SoftwareLicenseController {

    private final SoftwareLicenseService service;

    public SoftwareLicenseController(SoftwareLicenseService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Audited(module = "IT_ASSETS", action = "LICENSE_CREATED", targetType = "SOFTWARE_LICENSE")
    @Operation(summary = "Softwarelizenz erstellen")
    public SoftwareLicenseResponse create(@RequestBody SoftwareLicenseCreateRequest request) {
        return service.create(request);
    }

    @GetMapping
    @Operation(summary = "Aktive Softwarelizenzen laden")
    public List<SoftwareLicenseResponse> getActive() {
        return service.getActive();
    }

    @GetMapping("/archived")
    @Operation(summary = "Archivierte Softwarelizenzen laden")
    public List<SoftwareLicenseResponse> getArchived() {
        return service.getArchived();
    }

    @GetMapping("/all")
    @Operation(summary = "Alle Softwarelizenzen inklusive Archiv laden")
    public List<SoftwareLicenseResponse> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Softwarelizenz nach ID laden")
    public SoftwareLicenseResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PutMapping("/{id}")
    @Audited(module = "IT_ASSETS", action = "LICENSE_UPDATED", targetType = "SOFTWARE_LICENSE")
    @Operation(summary = "Softwarelizenz bearbeiten")
    public SoftwareLicenseResponse update(@PathVariable Long id, @RequestBody SoftwareLicenseUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Audited(module = "IT_ASSETS", action = "LICENSE_ARCHIVED", targetType = "SOFTWARE_LICENSE")
    @Operation(summary = "Softwarelizenz archivieren")
    public ResponseEntity<?> deactivate(@PathVariable Long id) {
        service.deactivate(id);
        return ResponseEntity.ok(Map.of("message", "Softwarelizenz archiviert."));
    }

    @PutMapping("/{id}/restore")
    @Audited(module = "IT_ASSETS", action = "LICENSE_RESTORED", targetType = "SOFTWARE_LICENSE")
    @Operation(summary = "Softwarelizenz wiederherstellen")
    public ResponseEntity<?> restore(@PathVariable Long id) {
        service.restore(id);
        return ResponseEntity.ok(Map.of("message", "Softwarelizenz wiederhergestellt."));
    }
}
