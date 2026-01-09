package org.smartsprout.smartsprout_backend_v2.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "sensor_data_history")
public class SensorDataHistory {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", unique = true, nullable = false)
    private UUID id;
    
    @Column(name = "device_id", nullable = false)
    private String deviceId;
    
    @Column(name = "temperature")
    private Double temperature;
    
    @Column(name = "humidity")
    private Double humidity;
    
    @Column(name = "moisture")
    private Double moisture;
    
    @Column(name = "brightness")
    private Double brightness;
    
    @Column(name = "water_level")
    private Double waterLevel;
    
    @Column(name = "timestamp", nullable = false)
    private Long timestamp;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    // Constructors
    public SensorDataHistory() {
        this.createdAt = LocalDateTime.now();
    }
    
    public SensorDataHistory(String deviceId, Double temperature, Double humidity, Double moisture,
                             Double brightness, Double waterLevel, Long timestamp) {
        this.deviceId = deviceId;
        this.temperature = temperature;
        this.humidity = humidity;
        this.moisture = moisture;
        this.brightness = brightness;
        this.waterLevel = waterLevel;
        this.timestamp = timestamp;
        this.createdAt = LocalDateTime.now();
    }
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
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

