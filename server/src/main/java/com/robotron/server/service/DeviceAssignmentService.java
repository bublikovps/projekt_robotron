package com.robotron.server.service;

import com.robotron.server.dto.deviceassignment.DeviceAssignmentCreateRequest;
import com.robotron.server.dto.deviceassignment.DeviceAssignmentResponse;
import com.robotron.server.exception.BusinessException;
import com.robotron.server.exception.NotFoundException;
import com.robotron.server.mapper.DeviceAssignmentMapper;
import com.robotron.server.model.Device;
import com.robotron.server.model.DeviceAssignment;
import com.robotron.server.model.Employee;
import com.robotron.server.model.User;
import com.robotron.server.model.enums.DeviceAssignmentStatus;
import com.robotron.server.model.enums.DeviceStatus;
import com.robotron.server.repository.DeviceAssignmentRepository;
import com.robotron.server.repository.DeviceRepository;
import com.robotron.server.repository.EmployeeRepository;
import com.robotron.server.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class DeviceAssignmentService {

    private final DeviceAssignmentRepository deviceAssignmentRepository;
    private final DeviceRepository deviceRepository;
    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;

    public DeviceAssignmentService(
            DeviceAssignmentRepository deviceAssignmentRepository,
            DeviceRepository deviceRepository,
            EmployeeRepository employeeRepository,
            UserRepository userRepository
    ) {
        this.deviceAssignmentRepository = deviceAssignmentRepository;
        this.deviceRepository = deviceRepository;
        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public DeviceAssignmentResponse createAssignment(DeviceAssignmentCreateRequest request) {
        Device device = deviceRepository.findById(request.getDeviceId())
                .orElseThrow(() -> new NotFoundException("Gerät nicht gefunden!"));

        if (!device.isActive()) {
            throw new BusinessException("Ein archiviertes Gerät kann nicht zugewiesen werden.");
        }

        Employee employee = employeeRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new NotFoundException("Mitarbeiter nicht gefunden!"));

        if (!employee.isActive()) {
            throw new BusinessException("Einem archivierten Mitarbeiter kann kein Gerät zugewiesen werden.");
        }

        User assignedBy = userRepository.findById(request.getAssignedByUserId())
                .orElseThrow(() -> new NotFoundException("Benutzer nicht gefunden!"));

        if (deviceAssignmentRepository.existsByDeviceAndStatus(device, DeviceAssignmentStatus.ACTIVE)) {
            throw new BusinessException("Das Gerät ist bereits einem Mitarbeiter zugewiesen!");
        }

        DeviceAssignment assignment = new DeviceAssignment();
        assignment.setDevice(device);
        assignment.setEmployee(employee);
        assignment.setAssignedBy(assignedBy);
        assignment.setAssignedDate(LocalDate.now());
        assignment.setExpectedReturnDate(request.getExpectedReturnDate());
        assignment.setStatus(DeviceAssignmentStatus.ACTIVE);
        assignment.setNotes(request.getNotes());

        device.setStatus(DeviceStatus.ASSIGNED);
        deviceRepository.save(device);

        DeviceAssignment saved = deviceAssignmentRepository.save(assignment);
        return DeviceAssignmentMapper.toResponse(saved);
    }

    @Transactional
    public DeviceAssignmentResponse returnDevice(Long assignmentId) {
        DeviceAssignment assignment = deviceAssignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new NotFoundException("Zuweisung nicht gefunden!"));

        if (assignment.getStatus() == DeviceAssignmentStatus.RETURNED) {
            throw new BusinessException("Das Gerät wurde bereits zurückgegeben.");
        }

        assignment.setReturnedDate(LocalDate.now());
        assignment.setStatus(DeviceAssignmentStatus.RETURNED);

        Device device = assignment.getDevice();
        if (device != null) {
            device.setStatus(DeviceStatus.IN_STOCK);
            deviceRepository.save(device);
        }

        DeviceAssignment saved = deviceAssignmentRepository.save(assignment);
        return DeviceAssignmentMapper.toResponse(saved);
    }

    public List<DeviceAssignmentResponse> getAllAssignments() {
        return deviceAssignmentRepository.findAll()
                .stream()
                .map(DeviceAssignmentMapper::toResponse)
                .toList();
    }

    public List<DeviceAssignmentResponse> getActiveAssignments() {
        return deviceAssignmentRepository.findByStatus(DeviceAssignmentStatus.ACTIVE)
                .stream()
                .map(DeviceAssignmentMapper::toResponse)
                .toList();
    }
}
