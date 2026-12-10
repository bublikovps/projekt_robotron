package com.robotron.server.controller;

import com.robotron.server.dto.contract.EmploymentContractCreateRequest;
import com.robotron.server.dto.contract.EmploymentContractResponse;
import com.robotron.server.dto.contract.EmploymentContractUpdateRequest;
import com.robotron.server.security.audit.Audited;
import com.robotron.server.service.EmploymentContractService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/contracts")
@Tag(
        name = "Employment Contract Management",
        description = "Verwaltung von Arbeitsverträgen"
)
public class EmploymentContractController {

    private final EmploymentContractService contractService;

    public EmploymentContractController(EmploymentContractService contractService) {
        this.contractService = contractService;
    }

    @GetMapping
    @Operation(summary = "Aktive Verträge laden")
    public List<EmploymentContractResponse> getAllContracts() {
        return contractService.getAllContracts();
    }

    @GetMapping("/archived")
    @Operation(summary = "Archivierte Verträge laden")
    public List<EmploymentContractResponse> getArchivedContracts() {
        return contractService.getArchivedContracts();
    }

    @GetMapping("/all")
    @Operation(summary = "Alle Verträge inklusive Archiv laden")
    public List<EmploymentContractResponse> getAllContractsIncludingArchived() {
        return contractService.getAllContractsIncludingArchived();
    }

    @PostMapping
    @Audited(module = "HR", action = "CONTRACT_CREATED", targetType = "CONTRACT")
    @Operation(summary = "Vertrag erstellen")
    public ResponseEntity<?> createContract(@Valid @RequestBody EmploymentContractCreateRequest request) {
        return ResponseEntity.ok(contractService.createContract(request));
    }

    @PutMapping("/{id}")
    @Audited(module = "HR", action = "CONTRACT_UPDATED", targetType = "CONTRACT")
    @Operation(summary = "Vertrag bearbeiten")
    public ResponseEntity<?> updateContract(@PathVariable Long id, @Valid @RequestBody EmploymentContractUpdateRequest request) {
        return ResponseEntity.ok(contractService.updateContract(id, request));
    }

    @DeleteMapping("/{id}")
    @Audited(module = "HR", action = "CONTRACT_ARCHIVED", targetType = "CONTRACT")
    @Operation(summary = "Vertrag archivieren")
    public ResponseEntity<?> archiveContract(@PathVariable Long id) {
        contractService.archiveContract(id);
        return ResponseEntity.ok(Map.of("message", "Vertrag archiviert."));
    }

    @PutMapping("/{id}/restore")
    @Audited(module = "HR", action = "CONTRACT_RESTORED", targetType = "CONTRACT")
    @Operation(summary = "Vertrag wiederherstellen")
    public ResponseEntity<?> restoreContract(@PathVariable Long id) {
        contractService.restoreContract(id);
        return ResponseEntity.ok(Map.of("message", "Vertrag wiederhergestellt."));
    }

    @DeleteMapping("/{id}/permanent")
    @Audited(module = "HR", action = "CONTRACT_DELETED_PERMANENT", targetType = "CONTRACT")
    @Operation(summary = "Vertrag dauerhaft löschen")
    public ResponseEntity<?> permanentlyDeleteContract(@PathVariable Long id) {
        contractService.permanentlyDeleteContract(id);
        return ResponseEntity.ok(Map.of("message", "Vertrag dauerhaft gelöscht."));
    }
}
