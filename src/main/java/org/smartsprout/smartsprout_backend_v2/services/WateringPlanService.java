package org.smartsprout.smartsprout_backend_v2.services;

import org.smartsprout.smartsprout_backend_v2.dto.*;
import org.smartsprout.smartsprout_backend_v2.entity.Device;
import org.smartsprout.smartsprout_backend_v2.entity.WateringPlan;
import org.smartsprout.smartsprout_backend_v2.enums.DayOfWeek;
import org.smartsprout.smartsprout_backend_v2.enums.WateringMode;
import org.smartsprout.smartsprout_backend_v2.repository.DeviceRepository;
import org.smartsprout.smartsprout_backend_v2.repository.WateringPlanRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class WateringPlanService {
    
    private static final Logger logger = LoggerFactory.getLogger(WateringPlanService.class);
    
    private final WateringPlanRepository wateringPlanRepository;
    private final DeviceRepository deviceRepository;
    private final DeviceService deviceService;
    
    @Autowired
    public WateringPlanService(WateringPlanRepository wateringPlanRepository, DeviceRepository deviceRepository,
                              DeviceService deviceService) {
        this.wateringPlanRepository = wateringPlanRepository;
        this.deviceRepository = deviceRepository;
        this.deviceService = deviceService;
    }
    
    public List<WateringPlanInfo> getWateringPlansByDeviceUserId(UUID deviceUserId, UUID userId) {
        // Verify device belongs to user
        Optional<Device> deviceOptional = deviceRepository.findByDeviceUserIdAndUserId(deviceUserId, userId);
        
        if (deviceOptional.isEmpty()) {
            throw new RuntimeException("Không tìm thấy thiết bị hoặc bạn không có quyền truy cập");
        }
        
        List<WateringPlan> plans = wateringPlanRepository.findByDeviceUserId(deviceUserId);
        
        return plans.stream()
            .map(this::convertToPlanInfo)
            .collect(Collectors.toList());
    }
    
    @Transactional
    public WateringPlanInfo createWateringPlan(UUID userId, CreateWateringPlanRequest request) {
        // Validate device belongs to user
        Optional<Device> deviceOptional = deviceRepository.findByDeviceUserIdAndUserId(
            request.getDeviceUserId(), userId);
        
        if (deviceOptional.isEmpty()) {
            throw new RuntimeException("Không tìm thấy thiết bị hoặc thiết bị không thuộc về người dùng này");
        }
        
        // Validate mode-specific fields
        String validationError = validateModeFields(request.getMode(), request.getDaysOfWeek(), request.getIntervalDays());
        if (validationError != null) {
            throw new RuntimeException(validationError);
        }
        
        // Create watering plan
        WateringPlan plan = new WateringPlan();
        plan.setDeviceUserId(request.getDeviceUserId());
        plan.setTime(request.getTime());
        plan.setMode(request.getMode());
        plan.setDaysOfWeek(request.getDaysOfWeek());
        plan.setIntervalDays(request.getIntervalDays());
        plan.setIsActive(request.getIsActive());
        plan.setDuration(request.getDuration());
        
        try {
            WateringPlan savedPlan = wateringPlanRepository.save(plan);
            return convertToPlanInfo(savedPlan);
        } catch (DataIntegrityViolationException e) {
            if (e.getMessage() != null && e.getMessage().contains("uk_device_user_time")) {
                throw new RuntimeException("Đã tồn tại kế hoạch tưới với cùng thiết bị và thời gian");
            }
            throw new RuntimeException("Không thể tạo kế hoạch tưới: " + e.getMessage());
        }
    }
    
    @Transactional
    public WateringPlanInfo setWateringPlanActiveStatus(UUID planId, UUID userId, Boolean isActive) {
        Optional<WateringPlan> planOptional = wateringPlanRepository.findById(planId);
        
        if (planOptional.isEmpty()) {
            throw new RuntimeException("Không tìm thấy kế hoạch tưới");
        }
        
        WateringPlan plan = planOptional.get();
        
        // Verify device belongs to user
        Optional<Device> deviceOptional = deviceRepository.findByDeviceUserIdAndUserId(plan.getDeviceUserId(), userId);
        
        if (deviceOptional.isEmpty()) {
            throw new RuntimeException("Bạn không có quyền cập nhật kế hoạch tưới này");
        }
        
        plan.setIsActive(isActive);
        WateringPlan updatedPlan = wateringPlanRepository.save(plan);
        
        return convertToPlanInfo(updatedPlan);
    }
    
    @Transactional
    public boolean deleteWateringPlan(UUID planId, UUID userId) {
        Optional<WateringPlan> planOptional = wateringPlanRepository.findById(planId);
        
        if (planOptional.isEmpty()) {
            return false;
        }
        
        WateringPlan plan = planOptional.get();
        
        // Verify device belongs to user
        Optional<Device> deviceOptional = deviceRepository.findByDeviceUserIdAndUserId(plan.getDeviceUserId(), userId);
        
        if (deviceOptional.isEmpty()) {
            throw new RuntimeException("Bạn không có quyền xóa kế hoạch tưới này");
        }
        
        wateringPlanRepository.delete(plan);
        return true;
    }
    
    private String validateModeFields(WateringMode mode, List<org.smartsprout.smartsprout_backend_v2.enums.DayOfWeek> daysOfWeek, Integer intervalDays) {
        if (mode == null) {
            return null; // Mode validation will be handled by @NotNull
        }
        
        switch (mode) {
            case WEEKLY:
                if (daysOfWeek == null || daysOfWeek.isEmpty()) {
                    return "Cần chọn các ngày trong tuần cho chế độ TUẦN";
                }
                break;
            case INTERVAL:
                if (intervalDays == null || intervalDays < 1) {
                    return "Số ngày khoảng cách phải ít nhất là 1 cho chế độ KHOẢNG CÁCH";
                }
                break;
            case DAILY:
                // No additional fields needed
                break;
        }
        
        return null;
    }
    
    public List<WateringPlan> getPlansToExecute() {
        LocalTime currentTime = LocalTime.now();
        List<WateringPlan> activePlans = wateringPlanRepository.findActivePlansByTime(currentTime);
        LocalDate today = LocalDate.now();
        
        return activePlans.stream()
            .filter(plan -> {
                // Check if lastExecutedDate is null or not today
                if (plan.getLastExecutedDate() != null) {
                    LocalDate lastExecutedDate = plan.getLastExecutedDate().toLocalDate();
                    if (lastExecutedDate.equals(today)) {
                        return false; // Already executed today
                    }
                }
                
                // Check if should run today
                return runToday(plan, today);
            })
            .collect(Collectors.toList());
    }
    
    public boolean runToday(WateringPlan plan, LocalDate today) {
        switch (plan.getMode()) {
            case DAILY:
                return true;
                
            case WEEKLY:
                if (plan.getDaysOfWeek() == null || plan.getDaysOfWeek().isEmpty()) {
                    return false;
                }
                DayOfWeek todayDayOfWeek = convertToDayOfWeek(today.getDayOfWeek());
                return plan.getDaysOfWeek().contains(todayDayOfWeek);
                
            case INTERVAL:
                if (plan.getIntervalDays() == null || plan.getIntervalDays() < 1) {
                    return false;
                }
                if (plan.getLastExecutedDate() == null) {
                    return true; // First execution
                }
                LocalDate lastExecutedDate = plan.getLastExecutedDate().toLocalDate();
                long daysBetween = java.time.temporal.ChronoUnit.DAYS.between(lastExecutedDate, today);
                return daysBetween >= plan.getIntervalDays();
                
            default:
                return false;
        }
    }
    
    private DayOfWeek convertToDayOfWeek(java.time.DayOfWeek javaDayOfWeek) {
        switch (javaDayOfWeek) {
            case MONDAY:
                return DayOfWeek.MONDAY;
            case TUESDAY:
                return DayOfWeek.TUESDAY;
            case WEDNESDAY:
                return DayOfWeek.WEDNESDAY;
            case THURSDAY:
                return DayOfWeek.THURSDAY;
            case FRIDAY:
                return DayOfWeek.FRIDAY;
            case SATURDAY:
                return DayOfWeek.SATURDAY;
            case SUNDAY:
                return DayOfWeek.SUNDAY;
            default:
                return null;
        }
    }
    
    @Transactional
    public void executeWateringPlan(WateringPlan plan) {
        try {
            // Get device to get userId
            Optional<Device> deviceOptional = deviceRepository.findById(plan.getDeviceUserId());
            
            if (deviceOptional.isEmpty()) {
                logger.warn("Device {} not found for watering plan {}. Skipping execution.", 
                    plan.getDeviceUserId(), plan.getPlanId());
                return; // Device not found, skip
            }
            
            Device device = deviceOptional.get();
            
            // Send command
            try {
                logger.info("Executing watering plan {} for device {} with duration {} minutes", 
                    plan.getPlanId(), device.getDeviceId(), plan.getDuration());
                
                deviceService.sendStartWateringCommand(
                    plan.getDeviceUserId(),
                    device.getUserId(),
                    plan.getDuration()
                );
                
                // Update lastExecutedDate if command was sent successfully
                plan.setLastExecutedDate(LocalDateTime.now());
                wateringPlanRepository.save(plan);
                
                logger.info("Watering plan {} executed successfully", plan.getPlanId());
            } catch (RuntimeException e) {
                // Command failed, log and continue
                logger.error("Failed to send command for watering plan {}: {}", plan.getPlanId(), e.getMessage(), e);
            }
            
        } catch (Exception e) {
            logger.error("Error executing watering plan {}: {}", plan.getPlanId(), e.getMessage(), e);
        }
    }
    
    private WateringPlanInfo convertToPlanInfo(WateringPlan plan) {
        return new WateringPlanInfo(
            plan.getPlanId(),
            plan.getDeviceUserId(),
            plan.getTime(),
            plan.getMode(),
            plan.getDaysOfWeek(),
            plan.getIntervalDays(),
            plan.getIsActive(),
            plan.getDuration(),
            plan.getCreatedAt(),
            plan.getUpdatedAt(),
            plan.getLastExecutedDate()
        );
    }
}

