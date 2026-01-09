package org.smartsprout.smartsprout_backend_v2.mqtt;

import com.fasterxml.jackson.annotation.JsonProperty;

public class DeviceSensorData {
    
    @JsonProperty("temperature")
    private Double temperature;
    
    @JsonProperty("humidity")
    private Double humidity;
    
    @JsonProperty("moisture")
    private Double moisture;
    
    @JsonProperty("brightness")
    private Double brightness;
    
    @JsonProperty("waterlevel")
    private Double waterLevel;
    
    @JsonProperty("timestamp")
    private Long timestamp;
    
    // Constructors
    public DeviceSensorData() {
    }
    
    public DeviceSensorData(Double temperature, Double humidity, Double moisture, 
                           Double brightness, Double waterLevel, Long timestamp) {
        this.temperature = temperature;
        this.humidity = humidity;
        this.moisture = moisture;
        this.brightness = brightness;
        this.waterLevel = waterLevel;
        this.timestamp = timestamp;
    }
    
    // Getters and Setters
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
}

