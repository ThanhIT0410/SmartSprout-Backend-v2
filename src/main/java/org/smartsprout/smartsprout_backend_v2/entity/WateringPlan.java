package org.smartsprout.smartsprout_backend_v2.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.smartsprout.smartsprout_backend_v2.enums.DayOfWeek;
import org.smartsprout.smartsprout_backend_v2.enums.WateringMode;

import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "watering_plans", 
       uniqueConstraints = @UniqueConstraint(name = "uk_device_user_time", columnNames = {"device_user_id", "time"}))
public class WateringPlan {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "plan_id", unique = true, nullable = false)
    private UUID planId;
    
    @Column(name = "device_user_id", nullable = false)
    private UUID deviceUserId;
    
    @Column(name = "time", nullable = false)
    private LocalTime time;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "mode", nullable = false)
    private WateringMode mode;
    
    @ElementCollection
    @CollectionTable(name = "watering_plan_days", joinColumns = @JoinColumn(name = "plan_id"))
    @Column(name = "day_of_week")
    @Enumerated(EnumType.STRING)
    private List<DayOfWeek> daysOfWeek; // Dùng cho mode WEEKLY
    
    @Column(name = "interval_days")
    private Integer intervalDays; // Dùng cho mode INTERVAL (mỗi x ngày)
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive;
    
    @Column(name = "duration", nullable = false)
    private Integer duration; // Thời lượng tưới (phút)
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private java.time.LocalDateTime createdAt;
    
    @Column(name = "updated_at", nullable = false)
    private java.time.LocalDateTime updatedAt;
    
    @Column(name = "last_executed_date")
    private java.time.LocalDateTime lastExecutedDate; // Nullable, mặc định null
    
    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "device_user_id", referencedColumnName = "device_user_id", insertable = false, updatable = false)
    private Device device;
    
    // Constructors
    public WateringPlan() {
    }
    
    @PrePersist
    protected void onCreate() {
        createdAt = java.time.LocalDateTime.now();
        updatedAt = java.time.LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = java.time.LocalDateTime.now();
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
    
    public java.time.LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(java.time.LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public java.time.LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(java.time.LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public java.time.LocalDateTime getLastExecutedDate() {
        return lastExecutedDate;
    }
    
    public void setLastExecutedDate(java.time.LocalDateTime lastExecutedDate) {
        this.lastExecutedDate = lastExecutedDate;
    }
    
    public Device getDevice() {
        return device;
    }
    
    public void setDevice(Device device) {
        this.device = device;
    }
}

