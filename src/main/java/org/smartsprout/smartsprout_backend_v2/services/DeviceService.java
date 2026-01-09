package org.smartsprout.smartsprout_backend_v2.services;

import org.smartsprout.smartsprout_backend_v2.dto.*;
import org.smartsprout.smartsprout_backend_v2.entity.Device;
import org.smartsprout.smartsprout_backend_v2.entity.PumpCommandHistory;
import org.smartsprout.smartsprout_backend_v2.entity.User;
import org.smartsprout.smartsprout_backend_v2.enums.PumpCommandStatus;
import org.smartsprout.smartsprout_backend_v2.mqtt.MqttClientService;
import org.smartsprout.smartsprout_backend_v2.repository.DeviceRepository;
import org.smartsprout.smartsprout_backend_v2.repository.PumpCommandHistoryRepository;
import org.smartsprout.smartsprout_backend_v2.repository.UserRepository;

import java.time.Duration;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class DeviceService {
    
    private final DeviceRepository deviceRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final MqttClientService mqttClientService;
    private final PumpCommandHistoryRepository pumpCommandHistoryRepository;
    
    @Value("${device.default.name.prefix:Thiết bị }")
    private String deviceNamePrefix;
    
    @Autowired
    public DeviceService(DeviceRepository deviceRepository, UserRepository userRepository, 
                        PasswordEncoder passwordEncoder, MqttClientService mqttClientService, 
                        PumpCommandHistoryRepository pumpCommandHistoryRepository) {
        this.deviceRepository = deviceRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.mqttClientService = mqttClientService;
        this.pumpCommandHistoryRepository = pumpCommandHistoryRepository;
    }
    
    private Optional<Device> findDeviceByUser(UUID deviceUserId, UUID userId) {
        return deviceRepository.findByDeviceUserIdAndUserId(deviceUserId, userId);
    }
    
    public List<DeviceInfo> getDevicesByUserId(UUID userId) {
        List<Device> devices = deviceRepository.findByUserId(userId);
        
        return devices.stream()
            .map(device -> new DeviceInfo(
                device.getDeviceUserId(),
                device.getDeviceId(),
                device.getDeviceName(),
                device.getUserId()
            ))
            .collect(Collectors.toList());
    }
    
    public DeviceInfo registerDevice(RegisterDeviceRequest request) {
        // Find user by email
        Optional<User> userOptional = userRepository.findByEmail(request.getEmail());
        
        if (userOptional.isEmpty()) {
            throw new RuntimeException("Email hoặc mật khẩu không hợp lệ");
        }
        
        User user = userOptional.get();
        
        // Verify password
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Email hoặc mật khẩu không hợp lệ");
        }
        
        // Check if device ID already exists
        if (deviceRepository.findByDeviceId(request.getDeviceId()).isPresent()) {
            throw new RuntimeException("ID thiết bị đã tồn tại");
        }
        
        // Create and save device with default name
        Device device = new Device();
        device.setDeviceId(request.getDeviceId());
        device.setUserId(user.getUserId());
        device.setDeviceName(deviceNamePrefix + request.getDeviceId());
        
        Device savedDevice = deviceRepository.save(device);
        
        // Subscribe to MQTT topic for the new device
        mqttClientService.subscribeToDeviceTopics(savedDevice.getDeviceId());
        
        return new DeviceInfo(
            savedDevice.getDeviceUserId(),
            savedDevice.getDeviceId(),
            savedDevice.getDeviceName(),
            savedDevice.getUserId()
        );
    }
    
    public DeviceInfo updateDeviceName(UUID deviceUserId, UUID userId, String deviceName) {
        Optional<Device> deviceOptional = findDeviceByUser(deviceUserId, userId);
        
        if (deviceOptional.isEmpty()) {
            return null;
        }
        
        Device device = deviceOptional.get();
        device.setDeviceName(deviceName);
        Device updatedDevice = deviceRepository.save(device);
        
        return new DeviceInfo(
            updatedDevice.getDeviceUserId(),
            updatedDevice.getDeviceId(),
            updatedDevice.getDeviceName(),
            updatedDevice.getUserId()
        );
    }
    
    @Transactional
    public boolean deleteDevice(UUID deviceUserId, UUID userId) {
        Optional<Device> deviceOptional = findDeviceByUser(deviceUserId, userId);
        
        if (deviceOptional.isEmpty()) {
            return false;
        }
        
        deviceRepository.delete(deviceOptional.get());
        return true;
    }
    
    @Transactional
    public CommandResponse sendStartWateringCommand(UUID deviceUserId, UUID userId, Integer duration) {
        Optional<Device> deviceOptional = findDeviceByUser(deviceUserId, userId);
        
        if (deviceOptional.isEmpty()) {
            throw new RuntimeException("Không tìm thấy thiết bị hoặc bạn không có quyền truy cập");
        }
        
        Device device = deviceOptional.get();
        
        if (duration == null || duration <= 0) {
            throw new RuntimeException("Thời lượng phải lớn hơn 0");
        }
        
        String command = "start watering";
        
        // Lock the latest command to prevent race conditions
        Optional<PumpCommandHistory> latestCommandOptional = 
            pumpCommandHistoryRepository.findFirstByDeviceIdOrderByCreatedAtDesc(device.getDeviceId());
        
        if (latestCommandOptional.isPresent()) {
            PumpCommandHistory latestCommand = latestCommandOptional.get();
            
            if (latestCommand.getStatus() == PumpCommandStatus.PENDING) {
                LocalDateTime now = LocalDateTime.now();
                long elapsedMinutes = Duration.between(latestCommand.getCreatedAt(), now).toMinutes();
                
                if (elapsedMinutes <= latestCommand.getDuration()) {
                    throw new RuntimeException("Đã có lệnh khác đang được thực thi");
                }
            }
        }
        
        PumpCommandHistory commandHistory = new PumpCommandHistory();
        commandHistory.setDeviceId(device.getDeviceId());
        commandHistory.setStatus(PumpCommandStatus.PENDING);
        commandHistory.setDuration(duration);
        PumpCommandHistory savedCommand = pumpCommandHistoryRepository.save(commandHistory);
        
        boolean published = mqttClientService.publishCommand(device.getDeviceId(), command, 
                                                           duration, savedCommand.getCommandId());
        
        if (!published) {
            pumpCommandHistoryRepository.delete(savedCommand);
            throw new RuntimeException("Không thể gửi lệnh đến thiết bị");
        }
        
        return new CommandResponse(
            device.getDeviceUserId(),
            device.getDeviceId(),
            command,
            duration
        );
    }
    
    public CommandResponse sendStopWateringCommand(UUID deviceUserId, UUID userId) {
        Optional<Device> deviceOptional = findDeviceByUser(deviceUserId, userId);
        
        if (deviceOptional.isEmpty()) {
            throw new RuntimeException("Không tìm thấy thiết bị hoặc bạn không có quyền truy cập");
        }
        
        Device device = deviceOptional.get();
        String command = "stop watering";
        
        boolean published = mqttClientService.publishCommand(device.getDeviceId(), command, null);
        
        if (!published) {
            throw new RuntimeException("Không thể gửi lệnh đến thiết bị");
        }
        
        return new CommandResponse(
            device.getDeviceUserId(),
            device.getDeviceId(),
            command,
            null
        );
    }
}

