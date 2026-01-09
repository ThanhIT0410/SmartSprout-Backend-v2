package org.smartsprout.smartsprout_backend_v2.scheduler;

import org.smartsprout.smartsprout_backend_v2.entity.WateringPlan;
import org.smartsprout.smartsprout_backend_v2.services.WateringPlanService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class WateringPlanScheduler {
    
    private static final Logger logger = LoggerFactory.getLogger(WateringPlanScheduler.class);
    
    private final WateringPlanService wateringPlanService;
    
    @Autowired
    public WateringPlanScheduler(WateringPlanService wateringPlanService) {
        this.wateringPlanService = wateringPlanService;
    }
    
    /**
     * Scheduler runs every 1 minute
     * Checks for watering plans that need to be executed
     */
    @Scheduled(fixedRate = 60000) // 60000 milliseconds = 1 minute
    public void executeWateringPlans() {
        try {
            logger.debug("Watering plan scheduler started");
            List<WateringPlan> plansToExecute = wateringPlanService.getPlansToExecute();
            
            if (plansToExecute.isEmpty()) {
                logger.debug("No watering plans to execute");
                return;
            }
            
            logger.info("Found {} watering plan(s) to execute", plansToExecute.size());
            
            int successCount = 0;
            for (WateringPlan plan : plansToExecute) {
                try {
                    wateringPlanService.executeWateringPlan(plan);
                    successCount++;
                    logger.info("Successfully executed watering plan {} for device {}", 
                        plan.getPlanId(), plan.getDeviceUserId());
                } catch (Exception e) {
                    logger.error("Failed to execute watering plan {}: {}", plan.getPlanId(), e.getMessage(), e);
                }
            }
            
            logger.info("Watering plan scheduler completed. Executed: {}/{}", successCount, plansToExecute.size());
            
        } catch (Exception e) {
            logger.error("Error in watering plan scheduler: {}", e.getMessage(), e);
        }
    }
}

