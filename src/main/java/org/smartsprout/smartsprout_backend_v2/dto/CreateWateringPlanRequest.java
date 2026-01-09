package org.smartsprout.smartsprout_backend_v2.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import org.smartsprout.smartsprout_backend_v2.enums.DayOfWeek;
import org.smartsprout.smartsprout_backend_v2.enums.WateringMode;

import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public class CreateWateringPlanRequest {
    
    @NotNull(message = "Device User ID is required")
    private UUID deviceUserId;
    
    @NotNull(message = "Time is required")
    private LocalTime time;
    
    @NotNull(message = "Mode is required")
    private WateringMode mode;
    
    private List<DayOfWeek> daysOfWeek; // Required for WEEKLY mode
    
    @Min(value = 1, message = "Interval days must be at least 1")
    private Integer intervalDays; // Required for INTERVAL mode
    
    @NotNull(message = "Is active is required")
    private Boolean isActive;
    
    @NotNull(message = "Duration is required")
    @Min(value = 1, message = "Duration must be at least 1 minute")
    private Integer duration;
    
    // Constructors
    public CreateWateringPlanRequest() {
    }
    
    // Getters and Setters
    public UUID getDeviceUserId() {
        return deviceUserId;
    }
    
    public void setDeviceUserId(UUID deviceUserId) {
        this.deviceUserId = deviceUserId;
    }
    
    public LocalTime getTime() {
        return time;
    }
    
    public void setTime(LocalTime time) {
        this.time = time;
    }
    
    public WateringMode getMode() {
        return mode;
    }
    
    public void setMode(WateringMode mode) {
        this.mode = mode;
    }
    
    public List<DayOfWeek> getDaysOfWeek() {
        return daysOfWeek;
    }
    
    public void setDaysOfWeek(List<DayOfWeek> daysOfWeek) {
        this.daysOfWeek = daysOfWeek;
    }
    
    public Integer getIntervalDays() {
        return intervalDays;
    }
    
    public void setIntervalDays(Integer intervalDays) {
        this.intervalDays = intervalDays;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public Integer getDuration() {
        return duration;
    }
    
    public void setDuration(Integer duration) {
        this.duration = duration;
    }
}

