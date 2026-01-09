package org.smartsprout.smartsprout_backend_v2.scheduler;

import org.smartsprout.smartsprout_backend_v2.services.SensorDataHistoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class SensorDataScheduler {
    
    private static final Logger logger = LoggerFactory.getLogger(SensorDataScheduler.class);
    
    @Value("${scheduler.sensor.data.interval.hours:3}")
    private int intervalHours;
    
    private final SensorDataHistoryService sensorDataHistoryService;
    
    @Autowired
    public SensorDataScheduler(SensorDataHistoryService sensorDataHistoryService) {
        this.sensorDataHistoryService = sensorDataHistoryService;
    }
    
    /**
     * Scheduler runs at every x hours
     * With 3 hours interval: Runs at 00:00, 03:00, 06:00, 09:00, 12:00, 15:00, 18:00, 21:00
     * Cron format: second minute hour day month weekday
     * This runs at minute 0 of every x hours
     */
    @Scheduled(cron = "${scheduler.sensor.data.cron:0 0 */3 * * *}")
    public void saveSensorDataToHistory() {
        logger.debug("Sensor data scheduler started");
        
        try {
            logger.info("Saving sensor data from Redis to history");
            sensorDataHistoryService.saveSensorDataFromRedis();
            logger.info("Sensor data scheduler completed successfully");
        } catch (Exception e) {
            logger.error("Error in sensor data scheduler: {}", e.getMessage(), e);
        }
    }
}

