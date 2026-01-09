package org.smartsprout.smartsprout_backend_v2.dto;

import java.util.UUID;

public class CommandResponse {
    private UUID deviceUserId;
    private String deviceId;
    private String command;
    private Integer duration; // Nullable for stop command
    
    // Constructors
    public CommandResponse() {
    }
    
    public CommandResponse(UUID deviceUserId, String deviceId, String command, Integer duration) {
        this.deviceUserId = deviceUserId;
        this.deviceId = deviceId;
        this.command = command;
        this.duration = duration;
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
    
    public String getCommand() {
        return command;
    }
    
    public void setCommand(String command) {
        this.command = command;
    }
    
    public Integer getDuration() {
        return duration;
    }
    
    public void setDuration(Integer duration) {
        this.duration = duration;
    }
}

