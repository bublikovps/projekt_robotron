package com.robotron.server.service;

import com.robotron.server.dto.licenseassignment.LicenseAssignmentCreateRequest;
import com.robotron.server.dto.licenseassignment.LicenseAssignmentResponse;
import com.robotron.server.exception.BusinessException;
import com.robotron.server.exception.NotFoundException;
import com.robotron.server.mapper.LicenseAssignmentMapper;
import com.robotron.server.model.Employee;
import com.robotron.server.model.LicenseAssignment;
import com.robotron.server.model.SoftwareLicense;
import com.robotron.server.model.User;
import com.robotron.server.model.enums.LicenseAssignmentStatus;
import com.robotron.server.repository.EmployeeRepository;
import com.robotron.server.repository.LicenseAssignmentRepository;
import com.robotron.server.repository.SoftwareLicenseRepository;
import com.robotron.server.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class LicenseAssignmentService {

    private final LicenseAssignmentRepository assignmentRepository;
    private final SoftwareLicenseRepository licenseRepository;
    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;

    public LicenseAssignmentService(
            LicenseAssignmentRepository assignmentRepository,
            SoftwareLicenseRepository licenseRepository,
            EmployeeRepository employeeRepository,
            UserRepository userRepository
    ) {
        this.assignmentRepository = assignmentRepository;
        this.licenseRepository = licenseRepository;
        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public LicenseAssignmentResponse createAssignment(LicenseAssignmentCreateRequest request) {
        Employee employee = employeeRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new NotFoundException("Mitarbeiter nicht gefunden!"));

        if (!employee.isActive()) {
            throw new BusinessException("Einem archivierten Mitarbeiter kann keine Lizenz zugewiesen werden.");
        }

        SoftwareLicense license = licenseRepository.findById(request.getLicenseId())
                .orElseThrow(() -> new NotFoundException("Softwarelizenz nicht gefunden!"));

        if (!license.isActive()) {
            throw new BusinessException("Eine archivierte Softwarelizenz kann nicht zugewiesen werden.");
        }

        User assignedBy = userRepository.findById(request.getAssignedByUserId())
                .orElseThrow(() -> new NotFoundException("Benutzer nicht gefunden!"));

        if (assignmentRepository.existsByEmployeeAndLicenseAndStatus(employee, license, LicenseAssignmentStatus.ACTIVE)) {
            throw new BusinessException("Dieser Mitarbeiter besitzt diese Lizenz bereits!");
        }

        long realUsed = assignmentRepository.countByLicenseAndStatus(license, LicenseAssignmentStatus.ACTIVE);
        int totalQty = license.getQuantity() != null ? license.getQuantity() : 0;

        if (realUsed >= totalQty) {
            throw new BusinessException("Keine freien Lizenzplätze mehr verfügbar!");
        }

        LicenseAssignment assignment = new LicenseAssignment();
        assignment.setEmployee(employee);
        assignment.setLicense(license);
        assignment.setAssignedBy(assignedBy);
        assignment.setAssignedDate(LocalDate.now());
        assignment.setExpirationDate(request.getExpirationDate());
        assignment.setStatus(LicenseAssignmentStatus.ACTIVE);
        assignment.setNotes(request.getNotes());

        license.setUsedQuantity((int) realUsed + 1);
        licenseRepository.save(license);

        LicenseAssignment saved = assignmentRepository.save(assignment);
        return LicenseAssignmentMapper.toResponse(saved);
    }

    @Transactional
    public LicenseAssignmentResponse revokeAssignment(Long id) {
        LicenseAssignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Lizenzzuweisung nicht gefunden!"));

        if (assignment.getStatus() == LicenseAssignmentStatus.REVOKED) {
            throw new BusinessException("Diese Lizenz wurde bereits entzogen.");
        }

        assignment.setStatus(LicenseAssignmentStatus.REVOKED);
        assignment.setRevokedDate(LocalDate.now());

        LicenseAssignment saved = assignmentRepository.save(assignment);

        SoftwareLicense license = assignment.getLicense();
        long remainingActive = assignmentRepository.countByLicenseAndStatus(license, LicenseAssignmentStatus.ACTIVE);
        license.setUsedQuantity((int) remainingActive);
        licenseRepository.save(license);

        return LicenseAssignmentMapper.toResponse(saved);
    }

    public List<LicenseAssignmentResponse> getAllAssignments() {
        return assignmentRepository.findAll()
                .stream()
                .map(LicenseAssignmentMapper::toResponse)
                .toList();
    }

    public List<LicenseAssignmentResponse> getActiveAssignments() {
        return assignmentRepository.findByStatus(LicenseAssignmentStatus.ACTIVE)
                .stream()
                .map(LicenseAssignmentMapper::toResponse)
                .toList();
    }
}
