package com.robotron.server.controller;

import com.robotron.server.dto.device.DeviceCreateRequest;
import com.robotron.server.dto.device.DeviceResponse;
import com.robotron.server.dto.device.DeviceUpdateRequest;
import com.robotron.server.security.audit.Audited;
import com.robotron.server.service.DeviceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/devices")
@Tag(
        name = "Device Management",
        description = "Verwaltung von Geräten"
)
public class DeviceController {

    private final DeviceService deviceService;

    public DeviceController(DeviceService deviceService) {
        this.deviceService = deviceService;
    }

    @GetMapping
    @Operation(summary = "Aktive Geräte laden")
    public List<DeviceResponse> getAllDevices() {
        return deviceService.getAllDevices();
    }

    @GetMapping("/archived")
    @Operation(summary = "Archivierte Geräte laden")
    public List<DeviceResponse> getArchivedDevices() {
        return deviceService.getArchivedDevices();
    }

    @GetMapping("/all")
    @Operation(summary = "Alle Geräte inklusive Archiv laden")
    public List<DeviceResponse> getAllDevicesIncludingArchived() {
        return deviceService.getAllDevicesIncludingArchived();
    }

    @PostMapping
    @Audited(module = "IT_ASSETS", action = "DEVICE_CREATED", targetType = "DEVICE")
    @Operation(summary = "Gerät erstellen")
    public ResponseEntity<?> createDevice(@Valid @RequestBody DeviceCreateRequest request) {
        return ResponseEntity.ok(deviceService.createDevice(request));
    }

    @PutMapping("/{id}")
    @Audited(module = "IT_ASSETS", action = "DEVICE_UPDATED", targetType = "DEVICE")
    @Operation(summary = "Gerät bearbeiten")
    public ResponseEntity<?> updateDevice(@PathVariable Long id, @Valid @RequestBody DeviceUpdateRequest request) {
        return ResponseEntity.ok(deviceService.updateDevice(id, request));
    }

    @DeleteMapping("/{id}")
    @Audited(module = "IT_ASSETS", action = "DEVICE_ARCHIVED", targetType = "DEVICE")
    @Operation(summary = "Gerät archivieren")
    public ResponseEntity<?> archiveDevice(@PathVariable Long id) {
        deviceService.archiveDevice(id);
        return ResponseEntity.ok(Map.of("message", "Gerät archiviert."));
    }

    @PutMapping("/{id}/restore")
    @Audited(module = "IT_ASSETS", action = "DEVICE_RESTORED", targetType = "DEVICE")
    @Operation(summary = "Gerät wiederherstellen")
    public ResponseEntity<?> restoreDevice(@PathVariable Long id) {
        deviceService.restoreDevice(id);
        return ResponseEntity.ok(Map.of("message", "Gerät wiederhergestellt."));
    }

    @DeleteMapping("/{id}/permanent")
    @Audited(module = "IT_ASSETS", action = "DEVICE_DELETED_PERMANENT", targetType = "DEVICE")
    @Operation(summary = "Gerät dauerhaft löschen")
    public ResponseEntity<?> permanentlyDeleteDevice(@PathVariable Long id) {
        deviceService.permanentlyDeleteDevice(id);
        return ResponseEntity.ok(Map.of("message", "Gerät dauerhaft gelöscht."));
    }
}
