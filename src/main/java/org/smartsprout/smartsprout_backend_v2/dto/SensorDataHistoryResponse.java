package org.smartsprout.smartsprout_backend_v2.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public class SensorDataHistoryResponse {
    
    private UUID id;
    private String deviceId;
    private Double temperature;
    private Double humidity;
    private Double moisture;
    private Double brightness;
    private Double waterLevel;
    private Long timestamp;
    private LocalDateTime createdAt;
    
    // Constructors
    public SensorDataHistoryResponse() {
    }
    
    public SensorDataHistoryResponse(UUID id, String deviceId, Double temperature, Double humidity,
                                    Double moisture, Double brightness, Double waterLevel,
                                    Long timestamp, LocalDateTime createdAt) {
        this.id = id;
        this.deviceId = deviceId;
        this.temperature = temperature;
        this.humidity = humidity;
        this.moisture = moisture;
        this.brightness = brightness;
        this.waterLevel = waterLevel;
        this.timestamp = timestamp;
        this.createdAt = createdAt;
    }
    
    // Getters and Setters
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public String getDeviceId() {
        return deviceId;
    }
    
    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }
    
    public Double getTemperature() {
        return temperature;
    }
    
    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }
    
    public Double getHumidity() {
        return humidity;
    }
    
    public void setHumidity(Double humidity) {
        this.humidity = humidity;
    }
    
    public Double getMoisture() {
        return moisture;
    }
    
    public void setMoisture(Double moisture) {
        this.moisture = moisture;
    }
    
    public Double getBrightness() {
        return brightness;
    }
    
    public void setBrightness(Double brightness) {
        this.brightness = brightness;
    }
    
    public Double getWaterLevel() {
        return waterLevel;
    }
    
    public void setWaterLevel(Double waterLevel) {
        this.waterLevel = waterLevel;
    }
    
    public Long getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

