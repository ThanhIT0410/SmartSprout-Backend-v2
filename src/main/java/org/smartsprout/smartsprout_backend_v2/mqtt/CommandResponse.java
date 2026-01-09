package org.smartsprout.smartsprout_backend_v2.mqtt;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.UUID;

public class CommandResponse {
    
    @JsonProperty("command_id")
    private UUID commandId;
    
    @JsonProperty("status")
    private String status; // accomplished, interrupted
    
    // Constructors
    public CommandResponse() {
    }
    
    public CommandResponse(UUID commandId, String status) {
        this.commandId = commandId;
        this.status = status;
    }
    
    // Getters and Setters
    public UUID getCommandId() {
        return commandId;
    }
    
    public void setCommandId(UUID commandId) {
        this.commandId = commandId;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
}

