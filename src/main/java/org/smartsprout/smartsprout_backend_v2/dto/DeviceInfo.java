package org.smartsprout.smartsprout_backend_v2.dto;

import java.util.UUID;

public class DeviceInfo {
    private UUID deviceUserId;
    private String deviceId;
    private String deviceName;
    private UUID userId;
    
    // Constructors
    public DeviceInfo() {
    }
    
    public DeviceInfo(UUID deviceUserId, String deviceId, String deviceName, UUID userId) {
        this.deviceUserId = deviceUserId;
        this.deviceId = deviceId;
        this.deviceName = deviceName;
        this.userId = userId;
    }
    
    // Getters and Setters
    public UUID getDeviceUserId() {
        return deviceUserId;
    }
    
    public void setDeviceUserId(UUID deviceUserId) {
        this.deviceUserId = deviceUserId;
    }
    
    public String getDeviceId() {
        return deviceId;
    }
    
    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }
    
    public String getDeviceName() {
        return deviceName;
    }
    
    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }
    
    public UUID getUserId() {
        return userId;
    }
    
    public void setUserId(UUID userId) {
        this.userId = userId;
    }
}

