package com.robotron.server.service;

import com.robotron.server.dto.device.DeviceCreateRequest;
import com.robotron.server.dto.device.DeviceResponse;
import com.robotron.server.dto.device.DeviceUpdateRequest;
import com.robotron.server.exception.BusinessException;
import com.robotron.server.exception.NotFoundException;
import com.robotron.server.mapper.DeviceMapper;
import com.robotron.server.model.Device;
import com.robotron.server.model.Product;
import com.robotron.server.model.enums.DeviceAssignmentStatus;
import com.robotron.server.repository.DeviceAssignmentRepository;
import com.robotron.server.repository.DeviceRepository;
import com.robotron.server.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class DeviceService {

    private static final Pattern INV_NUMBER_PATTERN = Pattern.compile("^INV-(\\d+)$", Pattern.CASE_INSENSITIVE);

    private final DeviceRepository deviceRepository;
    private final ProductRepository productRepository;
    private final DeviceAssignmentRepository deviceAssignmentRepository;

    public DeviceService(
            DeviceRepository deviceRepository,
            ProductRepository productRepository,
            DeviceAssignmentRepository deviceAssignmentRepository
    ) {
        this.deviceRepository = deviceRepository;
        this.productRepository = productRepository;
        this.deviceAssignmentRepository = deviceAssignmentRepository;
    }

    private DeviceResponse enrichResponse(Device device) {
        DeviceResponse response = DeviceMapper.toResponse(device);
        deviceAssignmentRepository
                .findFirstByDeviceIdAndStatus(device.getId(), DeviceAssignmentStatus.ACTIVE)
                .ifPresent(assignment -> {
                    var emp = assignment.getEmployee();
                    if (emp != null) {
                        response.setAssignedEmployeeName(
                                emp.getFirstName() + " " + emp.getLastName() + " (" + emp.getEmployeeNumber() + ")"
                        );
                    }
                });
        return response;
    }

    public List<DeviceResponse> getAllDevices() {
        return deviceRepository.findByActiveTrue()
                .stream()
                .map(this::enrichResponse)
                .toList();
    }

    public List<DeviceResponse> getArchivedDevices() {
        return deviceRepository.findByActiveFalse()
                .stream()
                .map(this::enrichResponse)
                .toList();
    }

    public List<DeviceResponse> getAllDevicesIncludingArchived() {
        return deviceRepository.findAll()
                .stream()
                .map(this::enrichResponse)
                .toList();
    }

    public DeviceResponse createDevice(DeviceCreateRequest request) {
        String resolvedInventoryNumber = (request.getInventoryNumber() == null || request.getInventoryNumber().isBlank())
                ? generateNextInventoryNumber()
                : request.getInventoryNumber().trim();

        if (deviceRepository.existsByInventoryNumberIgnoreCase(resolvedInventoryNumber)) {
            throw new BusinessException("Inventarnummer existiert bereits!");
        }

        if (deviceRepository.existsBySerialNumberIgnoreCase(request.getSerialNumber())) {
            throw new BusinessException("Seriennummer existiert bereits!");
        }

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new NotFoundException("Produkt nicht gefunden!"));

        Device device = new Device();
        device.setProduct(product);
        device.setInventoryNumber(resolvedInventoryNumber);
        device.setSerialNumber(request.getSerialNumber().trim());
        device.setManufacturerAssetTag(request.getManufacturerAssetTag());
        device.setPurchaseDate(request.getPurchaseDate());
        device.setPurchasePrice(request.getPurchasePrice());
        device.setWarrantyUntil(request.getWarrantyUntil());
        device.setStatus(request.getStatus());
        device.setLocation(request.getLocation());
        device.setNotes(request.getNotes());
        device.setActive(true);

        Device saved = deviceRepository.save(device);
        return enrichResponse(saved);
    }

    private String generateNextInventoryNumber() {
        int maxNumber = 0;
        for (Device existing : deviceRepository.findAll()) {
            String num = existing.getInventoryNumber();
            if (num != null) {
                Matcher matcher = INV_NUMBER_PATTERN.matcher(num.trim());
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
            candidate = String.format("INV-%03d", maxNumber);
        } while (deviceRepository.existsByInventoryNumberIgnoreCase(candidate));

        return candidate;
    }

    public DeviceResponse updateDevice(Long id, DeviceUpdateRequest request) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Gerät nicht gefunden!"));

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new NotFoundException("Produkt nicht gefunden!"));

        device.setProduct(product);
        device.setInventoryNumber(request.getInventoryNumber().trim());
        device.setSerialNumber(request.getSerialNumber().trim());
        device.setManufacturerAssetTag(request.getManufacturerAssetTag());
        device.setPurchaseDate(request.getPurchaseDate());
        device.setPurchasePrice(request.getPurchasePrice());
        device.setWarrantyUntil(request.getWarrantyUntil());
        device.setStatus(request.getStatus());
        device.setLocation(request.getLocation());
        device.setNotes(request.getNotes());

        Device updated = deviceRepository.save(device);
        return enrichResponse(updated);
    }

    public void archiveDevice(Long id) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Gerät nicht gefunden!"));

        if (deviceAssignmentRepository.existsByDeviceAndStatus(device, DeviceAssignmentStatus.ACTIVE)) {
            throw new BusinessException("Archivierung nicht möglich. Das Gerät ist derzeit einem Mitarbeiter zugewiesen.");
        }

        device.setActive(false);
        deviceRepository.save(device);
    }

    public void restoreDevice(Long id) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Gerät nicht gefunden!"));

        device.setActive(true);
        deviceRepository.save(device);
    }

    public void permanentlyDeleteDevice(Long id) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Gerät nicht gefunden!"));

        deviceRepository.delete(device);
    }
}
