package org.smartsprout.smartsprout_backend_v2.entity;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "devices")
public class Device {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "device_user_id", unique = true, nullable = false)
    private UUID deviceUserId;
    
    @Column(name = "device_id", nullable = false)
    private String deviceId;
    
    @Column(name = "user_id", nullable = false)
    private UUID userId;
    
    @Column(name = "device_name", nullable = false)
    private String deviceName;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "user_id", insertable = false, updatable = false)
    private User user;
    
    // Constructors
    public Device() {
    }
    
    public Device(String deviceId, UUID userId, String deviceName) {
        this.deviceId = deviceId;
        this.userId = userId;
        this.deviceName = deviceName;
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
    
    public UUID getUserId() {
        return userId;
    }
    
    public void setUserId(UUID userId) {
        this.userId = userId;
    }
    
    public String getDeviceName() {
        return deviceName;
    }
    
    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
}

