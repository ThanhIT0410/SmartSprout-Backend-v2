package org.smartsprout.smartsprout_backend_v2.entity;

import jakarta.persistence.*;
import org.smartsprout.smartsprout_backend_v2.enums.PumpCommandStatus;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "pump_command_history")
public class PumpCommandHistory {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "command_id", unique = true, nullable = false)
    private UUID commandId;
    
    @Column(name = "device_id", nullable = false)
    private String deviceId;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private PumpCommandStatus status;
    
    @Column(name = "duration", nullable = false)
    private Integer duration; // in minutes
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    // Constructors
    public PumpCommandHistory() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public PumpCommandHistory(String deviceId, PumpCommandStatus status, Integer duration) {
        this.deviceId = deviceId;
        this.status = status;
        this.duration = duration;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public UUID getCommandId() {
        return commandId;
    }
    
    public void setCommandId(UUID commandId) {
        this.commandId = commandId;
    }
    
    public String getDeviceId() {
        return deviceId;
    }
    
    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }
    
    public PumpCommandStatus getStatus() {
        return status;
    }
    
    public void setStatus(PumpCommandStatus status) {
        this.status = status;
    }
    
    public Integer getDuration() {
        return duration;
    }
    
    public void setDuration(Integer duration) {
        this.duration = duration;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}

