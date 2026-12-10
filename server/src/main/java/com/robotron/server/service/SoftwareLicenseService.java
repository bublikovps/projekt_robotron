package com.robotron.server.service;

import com.robotron.server.dto.softwarelicense.SoftwareLicenseCreateRequest;
import com.robotron.server.dto.softwarelicense.SoftwareLicenseResponse;
import com.robotron.server.dto.softwarelicense.SoftwareLicenseUpdateRequest;
import com.robotron.server.exception.BusinessException;
import com.robotron.server.exception.NotFoundException;
import com.robotron.server.mapper.SoftwareLicenseMapper;
import com.robotron.server.model.SoftwareLicense;
import com.robotron.server.model.enums.LicenseAssignmentStatus;
import com.robotron.server.repository.LicenseAssignmentRepository;
import com.robotron.server.repository.SoftwareLicenseRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class SoftwareLicenseService {

    private static final Pattern LIC_NUMBER_PATTERN = Pattern.compile("^LIC-(\\d+)$", Pattern.CASE_INSENSITIVE);

    private final SoftwareLicenseRepository repository;
    private final LicenseAssignmentRepository licenseAssignmentRepository;

    public SoftwareLicenseService(
            SoftwareLicenseRepository repository,
            LicenseAssignmentRepository licenseAssignmentRepository
    ) {
        this.repository = repository;
        this.licenseAssignmentRepository = licenseAssignmentRepository;
    }

    private SoftwareLicenseResponse enrichResponse(SoftwareLicense entity) {
        SoftwareLicenseResponse response = SoftwareLicenseMapper.toResponse(entity);
        var activeAssignments = licenseAssignmentRepository
                .findByLicenseIdAndStatus(entity.getId(), LicenseAssignmentStatus.ACTIVE);

        int realUsed = activeAssignments.size();
        int totalQty = entity.getQuantity() != null ? entity.getQuantity() : 0;

        response.setUsedQuantity(realUsed);
        response.setAvailableQuantity(Math.max(0, totalQty - realUsed));
        response.setAssignedEmployees(
                activeAssignments.stream()
                        .map(a -> a.getEmployee())
                        .filter(emp -> emp != null)
                        .map(emp -> emp.getFirstName() + " " + emp.getLastName() + " (" + emp.getEmployeeNumber() + ")")
                        .toList()
        );
        return response;
    }

    public SoftwareLicenseResponse create(SoftwareLicenseCreateRequest request) {
        if (request.getLicenseKey() != null && !request.getLicenseKey().isBlank()
                && repository.existsByLicenseKey(request.getLicenseKey().trim())) {
            throw new BusinessException("Lizenzschlüssel existiert bereits!");
        }

        String resolvedLicenseNumber = (request.getLicenseNumber() == null || request.getLicenseNumber().isBlank())
                ? generateNextLicenseNumber()
                : request.getLicenseNumber().trim();

        if (repository.existsByLicenseNumberIgnoreCase(resolvedLicenseNumber)) {
            throw new BusinessException("Lizenznummer existiert bereits!");
        }

        SoftwareLicense license = new SoftwareLicense();
        license.setLicenseNumber(resolvedLicenseNumber);
        license.setLicenseKey(request.getLicenseKey() != null ? request.getLicenseKey().trim() : null);
        license.setSoftwareName(request.getSoftwareName().trim());
        license.setVendor(request.getVendor());
        license.setLicenseType(request.getLicenseType());
        license.setQuantity(request.getQuantity());
        license.setUsedQuantity(0);
        license.setPurchaseDate(request.getPurchaseDate());
        license.setExpirationDate(request.getExpirationDate());
        license.setNotes(request.getNotes());
        license.setStatus(request.getStatus());
        license.setActive(true);

        SoftwareLicense saved = repository.save(license);
        return enrichResponse(saved);
    }

    private String generateNextLicenseNumber() {
        int maxNumber = 0;
        for (SoftwareLicense existing : repository.findAll()) {
            String num = existing.getLicenseNumber();
            if (num != null) {
                Matcher matcher = LIC_NUMBER_PATTERN.matcher(num.trim());
                if (matcher.matches()) {
                    int parsed = Integer.parseInt(matcher.group(1));
                    if (parsed > maxNumber) {
                        maxNumber = parsed;
                    }
                }
            }
        }
        String candidate;
        do {
            maxNumber++;
            candidate = String.format("LIC-%03d", maxNumber);
        } while (repository.existsByLicenseNumberIgnoreCase(candidate));

        return candidate;
    }

    public List<SoftwareLicenseResponse> getActive() {
        return repository.findByActiveTrue()
                .stream()
                .map(this::enrichResponse)
                .toList();
    }

    public List<SoftwareLicenseResponse> getArchived() {
        return repository.findByActiveFalse()
                .stream()
                .map(this::enrichResponse)
                .toList();
    }

    public List<SoftwareLicenseResponse> getAll() {
        return repository.findAll()
                .stream()
                .map(this::enrichResponse)
                .toList();
    }

    public SoftwareLicenseResponse getById(Long id) {
        SoftwareLicense license = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Softwarelizenz nicht gefunden!"));

        return enrichResponse(license);
    }

    public SoftwareLicenseResponse update(Long id, SoftwareLicenseUpdateRequest request) {
        SoftwareLicense license = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Softwarelizenz nicht gefunden!"));

        license.setSoftwareName(request.getSoftwareName());
        license.setVendor(request.getVendor());
        license.setLicenseType(request.getLicenseType());
        license.setQuantity(request.getQuantity());
        license.setPurchaseDate(request.getPurchaseDate());
        license.setExpirationDate(request.getExpirationDate());
        license.setNotes(request.getNotes());
        license.setActive(request.isActive());
        license.setLicenseKey(request.getLicenseKey());
        license.setStatus(request.getStatus());

        SoftwareLicense saved = repository.save(license);
        return enrichResponse(saved);
    }

    public void deactivate(Long id) {
        SoftwareLicense license = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Softwarelizenz nicht gefunden!"));

        long activeAssignments = licenseAssignmentRepository.countByLicenseAndStatus(license, LicenseAssignmentStatus.ACTIVE);
        if (activeAssignments > 0) {
            throw new BusinessException("Archivierung nicht möglich. Die Lizenz ist noch " + activeAssignments + " Mitarbeiter(n) zugewiesen.");
        }

        license.setActive(false);
        repository.save(license);
    }

    public void restore(Long id) {
        SoftwareLicense license = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Softwarelizenz nicht gefunden!"));

        license.setActive(true);
        repository.save(license);
    }
}
