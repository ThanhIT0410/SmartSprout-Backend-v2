package org.smartsprout.smartsprout_backend_v2.controller;

import org.smartsprout.smartsprout_backend_v2.dto.*;
import org.smartsprout.smartsprout_backend_v2.services.WateringPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/watering-plans")
@Validated
public class WateringPlanController {
    
    private final WateringPlanService wateringPlanService;
    
    @Autowired
    public WateringPlanController(WateringPlanService wateringPlanService) {
        this.wateringPlanService = wateringPlanService;
    }
    
    private UUID getUserId(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return null;
        }
        try {
            return UUID.fromString(authentication.getName());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
    
    @GetMapping
    public ResponseEntity<?> getWateringPlans(
            @RequestParam UUID deviceUserId,
            Authentication authentication) {
        UUID userId = getUserId(authentication);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Không được phép"));
        }
        
        try {
            List<WateringPlanInfo> plans = wateringPlanService.getWateringPlansByDeviceUserId(deviceUserId, userId);
            return ResponseEntity.ok(plans);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping
    public ResponseEntity<?> createWateringPlan(
            @Valid @RequestBody CreateWateringPlanRequest request,
            Authentication authentication) {
        
        UUID userId = getUserId(authentication);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Không được phép"));
        }
        
        try {
            WateringPlanInfo plan = wateringPlanService.createWateringPlan(userId, request);
            return ResponseEntity.status(HttpStatus.CREATED).body(plan);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    @PutMapping("/{planId}")
    public ResponseEntity<?> setWateringPlanActiveStatus(
            @PathVariable UUID planId,
            @RequestParam Boolean isActive,
            Authentication authentication) {
        
        UUID userId = getUserId(authentication);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Không được phép"));
        }
        
        try {
            WateringPlanInfo plan = wateringPlanService.setWateringPlanActiveStatus(planId, userId, isActive);
            return ResponseEntity.ok(plan);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("Không tìm thấy")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
            }
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    @DeleteMapping("/{planId}")
    public ResponseEntity<?> deleteWateringPlan(
            @PathVariable UUID planId,
            Authentication authentication) {
        
        UUID userId = getUserId(authentication);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Không được phép"));
        }
        
        try {
            boolean deleted = wateringPlanService.deleteWateringPlan(planId, userId);
            if (!deleted) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Không tìm thấy kế hoạch tưới"));
            }
            return ResponseEntity.ok(Map.of("message", "Xóa kế hoạch tưới thành công"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("error", e.getMessage()));
        }
    }
}

