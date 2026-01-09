package org.smartsprout.smartsprout_backend_v2.controller;

import org.smartsprout.smartsprout_backend_v2.dto.PumpCommandHistoryResponse;
import org.smartsprout.smartsprout_backend_v2.dto.SensorDataHistoryResponse;
import org.smartsprout.smartsprout_backend_v2.entity.Device;
import org.smartsprout.smartsprout_backend_v2.entity.PumpCommandHistory;
import org.smartsprout.smartsprout_backend_v2.entity.SensorDataHistory;
import org.smartsprout.smartsprout_backend_v2.repository.DeviceRepository;
import org.smartsprout.smartsprout_backend_v2.repository.PumpCommandHistoryRepository;
import org.smartsprout.smartsprout_backend_v2.repository.SensorDataHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/history")
@Validated
public class HistoryController {
    
    private final SensorDataHistoryRepository sensorDataHistoryRepository;
    private final PumpCommandHistoryRepository pumpCommandHistoryRepository;
    private final DeviceRepository deviceRepository;
    
    @Autowired
    public HistoryController(SensorDataHistoryRepository sensorDataHistoryRepository,
                            PumpCommandHistoryRepository pumpCommandHistoryRepository,
                            DeviceRepository deviceRepository) {
        this.sensorDataHistoryRepository = sensorDataHistoryRepository;
        this.pumpCommandHistoryRepository = pumpCommandHistoryRepository;
        this.deviceRepository = deviceRepository;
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
    
    private ResponseEntity<?> checkDeviceAccess(String deviceId, UUID userId) {
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Không được phép"));
        }
        
        Optional<Device> deviceOptional = deviceRepository.findByDeviceId(deviceId);
        if (deviceOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Không tìm thấy thiết bị"));
        }
        
        Device device = deviceOptional.get();
        if (!device.getUserId().equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("error", "Bạn không có quyền truy cập thiết bị này"));
        }
        
        return null; // Access granted
    }
    
    @GetMapping("/sensor-data/{deviceId}")
    public ResponseEntity<?> getSensorDataLast2Days(
            @PathVariable String deviceId,
            Authentication authentication) {
        
        UUID userId = getUserId(authentication);
        ResponseEntity<?> accessCheck = checkDeviceAccess(deviceId, userId);
        if (accessCheck != null) {
            return accessCheck;
        }
        
        LocalDateTime twoDaysAgo = LocalDateTime.now().minusDays(2);
        List<SensorDataHistory> sensorData = sensorDataHistoryRepository
            .findByDeviceIdAndCreatedAtAfter(deviceId, twoDaysAgo);
        
        List<SensorDataHistoryResponse> response = sensorData.stream()
            .map(data -> new SensorDataHistoryResponse(
                data.getId(),
                data.getDeviceId(),
                data.getTemperature(),
                data.getHumidity(),
                data.getMoisture(),
                data.getBrightness(),
                data.getWaterLevel(),
                data.getTimestamp(),
                data.getCreatedAt()
            ))
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/pump-commands/{deviceId}")
    public ResponseEntity<?> getPumpCommandHistory(
            @PathVariable String deviceId,
            Authentication authentication) {
        
        UUID userId = getUserId(authentication);
        ResponseEntity<?> accessCheck = checkDeviceAccess(deviceId, userId);
        if (accessCheck != null) {
            return accessCheck;
        }
        
        List<PumpCommandHistory> pumpCommands = pumpCommandHistoryRepository
            .findByDeviceIdOrderByCreatedAtDesc(deviceId);
        
        List<PumpCommandHistoryResponse> response = pumpCommands.stream()
            .map(command -> new PumpCommandHistoryResponse(
                command.getCommandId(),
                command.getDeviceId(),
                command.getDuration(),
                command.getStatus(),
                command.getCreatedAt()
            ))
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
}

