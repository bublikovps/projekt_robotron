package com.robotron.server.repository;

import com.robotron.server.model.Employee;
import com.robotron.server.model.LicenseAssignment;
import com.robotron.server.model.SoftwareLicense;
import com.robotron.server.model.enums.LicenseAssignmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LicenseAssignmentRepository extends JpaRepository<LicenseAssignment, Long> {

    List<LicenseAssignment> findByStatus(LicenseAssignmentStatus status);

    List<LicenseAssignment> findByEmployeeId(Long employeeId);

    List<LicenseAssignment> findByLicenseIdAndStatus(Long licenseId, LicenseAssignmentStatus status);

    long countByLicenseAndStatus(SoftwareLicense license, LicenseAssignmentStatus status);

    boolean existsByEmployeeAndLicenseAndStatus(Employee employee, SoftwareLicense license, LicenseAssignmentStatus status);

    boolean existsByEmployeeAndStatus(Employee employee, LicenseAssignmentStatus status);
}
