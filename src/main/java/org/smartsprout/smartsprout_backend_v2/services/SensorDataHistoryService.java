package org.smartsprout.smartsprout_backend_v2.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.smartsprout.smartsprout_backend_v2.entity.Device;
import org.smartsprout.smartsprout_backend_v2.entity.SensorDataHistory;
import org.smartsprout.smartsprout_backend_v2.mqtt.DeviceSensorData;
import org.smartsprout.smartsprout_backend_v2.repository.DeviceRepository;
import org.smartsprout.smartsprout_backend_v2.repository.SensorDataHistoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SensorDataHistoryService {
    
    private static final Logger logger = LoggerFactory.getLogger(SensorDataHistoryService.class);
    
    @Value("${mqtt.redis.prefix}")
    private String redisPrefix;
    
    private final RedisTemplate<String, String> redisTemplate;
    private final SensorDataHistoryRepository sensorDataHistoryRepository;
    private final DeviceRepository deviceRepository;
    private final ObjectMapper objectMapper;
    
    @Autowired
    public SensorDataHistoryService(RedisTemplate<String, String> redisTemplate,
                                   SensorDataHistoryRepository sensorDataHistoryRepository,
                                   DeviceRepository deviceRepository) {
        this.redisTemplate = redisTemplate;
        this.sensorDataHistoryRepository = sensorDataHistoryRepository;
        this.deviceRepository = deviceRepository;
        this.objectMapper = new ObjectMapper();
    }
    
    @Transactional
    public void saveSensorDataFromRedis() {
        try {
            // Get all devices from database
            List<Device> devices = deviceRepository.findAll();
            
            if (devices.isEmpty()) {
                return;
            }
            
            int savedCount = 0;
            int errorCount = 0;
            
            // Read from Redis for each device and save to database
            for (Device device : devices) {
                String deviceId = device.getDeviceId();
                String redisKey = redisPrefix + deviceId;
                
                try {
                    // Read from Redis
                    String jsonData = redisTemplate.opsForValue().get(redisKey);
                    
                    if (jsonData == null || jsonData.isEmpty()) {
                        continue;
                    }
                    
                    // Parse JSON to DeviceSensorData
                    DeviceSensorData sensorData = objectMapper.readValue(jsonData, DeviceSensorData.class);
                    
                    // Create SensorDataHistory entity
                    SensorDataHistory history = new SensorDataHistory(
                        deviceId,
                        sensorData.getTemperature(),
                        sensorData.getHumidity(),
                        sensorData.getMoisture(),
                        sensorData.getBrightness(),
                        sensorData.getWaterLevel(),
                        sensorData.getTimestamp()
                    );
                    
                    // Save to database
                    sensorDataHistoryRepository.save(history);
                    savedCount++;
                    
                } catch (Exception e) {
                    errorCount++;
                    logger.error("Error saving sensor data for device {}: {}", deviceId, e.getMessage());
                }
            }
            
        } catch (Exception e) {
            logger.error("Error in saveSensorDataFromRedis: {}", e.getMessage(), e);
        }
    }
}

