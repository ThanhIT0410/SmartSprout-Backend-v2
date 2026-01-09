package org.smartsprout.smartsprout_backend_v2.dto;

import org.smartsprout.smartsprout_backend_v2.enums.PumpCommandStatus;
import java.time.LocalDateTime;
import java.util.UUID;

public class PumpCommandHistoryResponse {
    
    private UUID commandId;
    private String deviceId;
    private Integer duration;
    private PumpCommandStatus status;
    private LocalDateTime createdAt;
    
    // Constructors
    public PumpCommandHistoryResponse() {
    }
    
    public PumpCommandHistoryResponse(UUID commandId, String deviceId, Integer duration, PumpCommandStatus status, LocalDateTime createdAt) {
        this.commandId = commandId;
        this.deviceId = deviceId;
        this.duration = duration;
        this.status = status;
        this.createdAt = createdAt;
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
    
    public PumpCommandStatus getStatus() {
        return status;
    }
    
    public void setStatus(PumpCommandStatus status) {
        this.status = status;
    }
}

