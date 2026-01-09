package org.smartsprout.smartsprout_backend_v2.controller;

import org.smartsprout.smartsprout_backend_v2.dto.*;
import java.util.List;
import org.smartsprout.smartsprout_backend_v2.services.DeviceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/devices")
@Validated
public class DeviceController {
    
    private final DeviceService deviceService;
    
    @Autowired
    public DeviceController(DeviceService deviceService) {
        this.deviceService = deviceService;
    }
    
    private UUID getUserId(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return null;
        }
        try {
            return UUID.fromString(authentication.getName());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
    
    @GetMapping
    public ResponseEntity<?> getDevices(Authentication authentication) {
        UUID userId = getUserId(authentication);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Không được phép"));
        }
        
        List<DeviceInfo> deviceInfos = deviceService.getDevicesByUserId(userId);
        return ResponseEntity.ok(deviceInfos);
    }
    
    @PutMapping("/{deviceUserId}/name")
    public ResponseEntity<?> updateDeviceName(
            @PathVariable UUID deviceUserId,
            @RequestParam String deviceName,
            Authentication authentication) {
        
        UUID userId = getUserId(authentication);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Không được phép"));
        }
        
        DeviceInfo device = deviceService.updateDeviceName(deviceUserId, userId, deviceName);
        if (device == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Không tìm thấy thiết bị hoặc bạn không có quyền truy cập"));
        }
        
        return ResponseEntity.ok(device);
    }
    
    @DeleteMapping("/{deviceUserId}")
    public ResponseEntity<?> deleteDevice(
            @PathVariable UUID deviceUserId,
            Authentication authentication) {
        
        UUID userId = getUserId(authentication);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Không được phép"));
        }
        
        boolean deleted = deviceService.deleteDevice(deviceUserId, userId);
        if (!deleted) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Không tìm thấy thiết bị hoặc bạn không có quyền truy cập"));
        }
        return ResponseEntity.ok(Map.of("message", "Xóa thiết bị thành công"));
    }
    
    @PostMapping("/{deviceUserId}/watering")
    public ResponseEntity<?> sendStartWateringCommand(
            @PathVariable UUID deviceUserId,
            @RequestParam Integer duration,
            Authentication authentication) {
        
        UUID userId = getUserId(authentication);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Không được phép"));
        }
        
        try {
            CommandResponse cmd = deviceService.sendStartWateringCommand(deviceUserId, userId, duration);
            return ResponseEntity.ok(cmd);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping("/{deviceUserId}/watering/stop")
    public ResponseEntity<?> sendStopWateringCommand(
            @PathVariable UUID deviceUserId,
            Authentication authentication) {
        
        UUID userId = getUserId(authentication);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Không được phép"));
        }
        
        try {
            CommandResponse cmd = deviceService.sendStopWateringCommand(deviceUserId, userId);
            return ResponseEntity.ok(cmd);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", e.getMessage()));
        }
    }
}

