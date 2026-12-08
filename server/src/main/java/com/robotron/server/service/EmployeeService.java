package com.robotron.server.service;

import com.robotron.server.dto.employee.EmployeeCreateRequest;
import com.robotron.server.dto.employee.EmployeeDetailsResponse;
import com.robotron.server.dto.employee.EmployeeResponse;
import com.robotron.server.dto.employee.EmployeeUpdateRequest;
import com.robotron.server.exception.BusinessException;
import com.robotron.server.exception.NotFoundException;
import com.robotron.server.mapper.EmployeeMapper;
import com.robotron.server.model.Department;
import com.robotron.server.model.DeviceAssignment;
import com.robotron.server.model.Employee;
import com.robotron.server.model.EmploymentContract;
import com.robotron.server.model.LicenseAssignment;
import com.robotron.server.repository.DepartmentRepository;
import com.robotron.server.repository.DeviceAssignmentRepository;
import com.robotron.server.repository.EmployeeRepository;
import com.robotron.server.repository.EmploymentContractRepository;
import com.robotron.server.repository.LicenseAssignmentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    private final DepartmentRepository departmentRepository;

    private final EmploymentContractRepository contractRepository;

    private final DeviceAssignmentRepository deviceAssignmentRepository;

    private final LicenseAssignmentRepository licenseAssignmentRepository;

    public EmployeeService(
            EmployeeRepository employeeRepository,
            DepartmentRepository departmentRepository,
            EmploymentContractRepository contractRepository,
            DeviceAssignmentRepository deviceAssignmentRepository,
            LicenseAssignmentRepository licenseAssignmentRepository
    ) {

        this.employeeRepository =
                employeeRepository;

        this.departmentRepository =
                departmentRepository;

        this.contractRepository =
                contractRepository;

        this.deviceAssignmentRepository =
                deviceAssignmentRepository;

        this.licenseAssignmentRepository =
                licenseAssignmentRepository;
    }

    public List<EmployeeResponse> getAllEmployees() {

        return employeeRepository.findByActiveTrue()
                .stream()
                .map(EmployeeMapper::toResponse)
                .toList();
    }

    public long countEmployeesWithoutAccount() {

        return employeeRepository.findByActiveTrue()
                .stream()
                .filter(employee ->
                        !employee.isAccountCreated()
                )
                .count();
    }

    public EmployeeResponse createEmployee(
            EmployeeCreateRequest request) {

        if (employeeRepository
                .existsByEmployeeNumberIgnoreCase(
                        request.getEmployeeNumber())) {

            throw new BusinessException(
                    "Mitarbeiternummer existiert bereits!"
            );
        }

        if (employeeRepository
                .existsByEmailIgnoreCase(
                        request.getEmail())) {

            throw new BusinessException(
                    "E-Mail existiert bereits!"
            );
        }

        Department department =
                departmentRepository.findById(
                                request.getDepartmentId())
                        .orElseThrow(() ->
                                new NotFoundException(
                                        "Abteilung nicht gefunden!"
                                ));

        Employee employee = new Employee();

        employee.setDepartment(department);

        employee.setEmployeeNumber(
                request.getEmployeeNumber().trim());

        employee.setFirstName(
                request.getFirstName().trim());

        employee.setLastName(
                request.getLastName().trim());

        employee.setEmail(
                request.getEmail().trim());

        employee.setPhone(
                request.getPhone());

        employee.setPosition(
                request.getPosition().trim());

        employee.setHireDate(
                request.getHireDate());

        employee.setActive(true);

        Employee savedEmployee =
                employeeRepository.save(employee);

        return EmployeeMapper.toResponse(
                savedEmployee);
    }

    public EmployeeResponse updateEmployee(
            Long id,
            EmployeeUpdateRequest request) {

        Employee employee =
                employeeRepository.findById(id)
                        .orElseThrow(() ->
                                new NotFoundException(
                                        "Mitarbeiter nicht gefunden!"
                                ));

        Department department =
                departmentRepository.findById(
                                request.getDepartmentId())
                        .orElseThrow(() ->
                                new NotFoundException(
                                        "Abteilung nicht gefunden!"
                                ));

        employee.setDepartment(department);

        employee.setEmployeeNumber(
                request.getEmployeeNumber().trim());

        employee.setFirstName(
                request.getFirstName().trim());

        employee.setLastName(
                request.getLastName().trim());

        employee.setEmail(
                request.getEmail().trim());

        employee.setPhone(
                request.getPhone());

        employee.setPosition(
                request.getPosition().trim());

        employee.setHireDate(
                request.getHireDate());

        Employee updatedEmployee =
                employeeRepository.save(employee);

        return EmployeeMapper.toResponse(
                updatedEmployee);
    }

    public void archiveEmployee(
                Long id) {

        Employee employee =
                employeeRepository.findById(id)
                        .orElseThrow(() ->
                                new NotFoundException(
                                        "Mitarbeiter nicht gefunden!"
                                ));

        if (
                employee.getUser() != null
                &&
                employee.getUser().isActive()
        ) {

                throw new BusinessException(
                        "Offboarding nicht möglich. Das Benutzerkonto ist noch aktiv."
                );

        }

        boolean hasActiveDevices =
                deviceAssignmentRepository
                        .existsByEmployeeAndStatus(
                                employee,
                                com.robotron.server.model.enums.DeviceAssignmentStatus.ACTIVE
                        );

        if (hasActiveDevices) {

                throw new BusinessException(
                        "Offboarding nicht möglich. Es existieren noch aktive Gerätezuweisungen."
                );

        }

        boolean hasActiveLicenses =
                licenseAssignmentRepository
                        .existsByEmployeeAndStatus(
                                employee,
                                com.robotron.server.model.enums.LicenseAssignmentStatus.ACTIVE
                        );

        if (hasActiveLicenses) {

                throw new BusinessException(
                        "Offboarding nicht möglich. Es existieren noch aktive Lizenzzuweisungen."
                );

        }

        employee.setActive(false);

        employeeRepository.save(employee);
        }

    public void restoreEmployee(
            Long id) {

        Employee employee =
                employeeRepository.findById(id)
                        .orElseThrow(() ->
                                new NotFoundException(
                                        "Mitarbeiter nicht gefunden!"
                                ));

        employee.setActive(true);

        employeeRepository.save(employee);
    }

    public void permanentlyDeleteEmployee(
            Long id) {

        Employee employee =
                employeeRepository.findById(id)
                        .orElseThrow(() ->
                                new NotFoundException(
                                        "Mitarbeiter nicht gefunden!"
                                ));

        employeeRepository.delete(employee);
    }

    public EmployeeDetailsResponse getEmployeeDetails(
            Long employeeId
    ) {

        Employee employee =
                employeeRepository
                        .findById(employeeId)
                        .orElseThrow(() ->
                                new NotFoundException(
                                        "Mitarbeiter nicht gefunden!"
                                ));

        EmploymentContract contract =
                contractRepository
                        .findByEmployeeIdAndActiveTrue(
                                employeeId
                        )
                        .orElse(null);

        EmployeeDetailsResponse.AccountInfo
                accountInfo = null;

        if (employee.getUser() != null) {

            String role =
                    employee.getUser()
                            .getRoles()
                            .stream()
                            .findFirst()
                            .map(r -> r.getName())
                            .orElse(null);

            accountInfo =
                    new EmployeeDetailsResponse.AccountInfo(
                            employee.getUser().getId(),
                            employee.getUser().getLogin(),
                            role,
                            employee.getUser().isActive(),
                            employee.getUser()
                                    .isPasswordChangeRequired()
                    );
        }

        EmployeeDetailsResponse.ContractInfo
                contractInfo = null;

        if (contract != null) {

            contractInfo =
                    new EmployeeDetailsResponse.ContractInfo(
                            contract.getContractNumber(),
                            contract.getContractType().name(),
                            contract.getWeeklyHours(),
                            contract.getSalary(),
                            contract.getStartDate(),
                            contract.getEndDate()
                    );
        }

        var devices =
                deviceAssignmentRepository
                        .findByEmployeeId(employeeId)
                        .stream()
                        .map(DeviceAssignment::getDevice)
                        .map(device ->
                                new EmployeeDetailsResponse.DeviceInfo(
                                        device.getId(),
                                        device.getInventoryNumber(),
                                        device.getProduct().getName(),
                                        device.getStatus().name(),
                                        null
                                ))
                        .toList();

        var licenses =
                licenseAssignmentRepository
                        .findByEmployeeId(employeeId)
                        .stream()
                        .map(LicenseAssignment::getLicense)
                        .map(license ->
                                new EmployeeDetailsResponse.LicenseInfo(
                                        license.getId(),
                                        license.getLicenseNumber(),
                                        license.getSoftwareName(),
                                        license.getVendor(),
                                        null
                                ))
                        .toList();

        return new EmployeeDetailsResponse(
                employee.getId(),
                employee.getEmployeeNumber(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getEmail(),
                employee.getPhone(),
                employee.getDepartment().getName(),
                employee.getPosition(),
                employee.getHireDate(),
                employee.isActive(),
                accountInfo,
                contractInfo,
                devices,
                licenses
        );
    }
}