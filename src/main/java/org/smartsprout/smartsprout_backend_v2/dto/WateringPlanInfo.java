package org.smartsprout.smartsprout_backend_v2.dto;

import org.smartsprout.smartsprout_backend_v2.enums.DayOfWeek;
import org.smartsprout.smartsprout_backend_v2.enums.WateringMode;

import java.time.LocalTime;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class WateringPlanInfo {
    private UUID planId;
    private UUID deviceUserId;
    private LocalTime time;
    private WateringMode mode;
    private List<DayOfWeek> daysOfWeek;
    private Integer intervalDays;
    private Boolean isActive;
    private Integer duration;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime lastExecutedDate;
    
    // Constructors
    public WateringPlanInfo() {
    }
    
    public WateringPlanInfo(UUID planId, UUID deviceUserId, LocalTime time, 
                           WateringMode mode, List<DayOfWeek> daysOfWeek, Integer intervalDays,
                           Boolean isActive, Integer duration, LocalDateTime createdAt, 
                           LocalDateTime updatedAt, LocalDateTime lastExecutedDate) {
        this.planId = planId;
        this.deviceUserId = deviceUserId;
        this.time = time;
        this.mode = mode;
        this.daysOfWeek = daysOfWeek;
        this.intervalDays = intervalDays;
        this.isActive = isActive;
        this.duration = duration;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.lastExecutedDate = lastExecutedDate;
    }
    
    // Getters and Setters
    public UUID getPlanId() {
        return planId;
    }
    
    public void setPlanId(UUID planId) {
        this.planId = planId;
    }
    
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
    
    public LocalDateTime getLastExecutedDate() {
        return lastExecutedDate;
    }
    
    public void setLastExecutedDate(LocalDateTime lastExecutedDate) {
        this.lastExecutedDate = lastExecutedDate;
    }
}

