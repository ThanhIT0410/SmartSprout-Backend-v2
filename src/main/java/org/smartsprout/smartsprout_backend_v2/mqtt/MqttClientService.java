package org.smartsprout.smartsprout_backend_v2.mqtt;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.smartsprout.smartsprout_backend_v2.entity.Device;
import org.smartsprout.smartsprout_backend_v2.entity.PumpCommandHistory;
import org.smartsprout.smartsprout_backend_v2.enums.PumpCommandStatus;
import org.smartsprout.smartsprout_backend_v2.repository.DeviceRepository;
import org.smartsprout.smartsprout_backend_v2.repository.PumpCommandHistoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.util.List;
import java.util.UUID;

@Service
public class MqttClientService {
    
    private static final Logger logger = LoggerFactory.getLogger(MqttClientService.class);
    
    @Value("${mqtt.broker.url}")
    private String brokerUrl;
    
    @Value("${mqtt.client.id}")
    private String clientId;
    
    @Value("${mqtt.connection.timeout}")
    private int connectionTimeout;
    
    @Value("${mqtt.keep.alive.interval}")
    private int keepAliveInterval;
    
    @Value("${mqtt.auto.reconnect}")
    private boolean autoReconnect;
    
    @Value("${mqtt.redis.prefix}")
    private String redisPrefix;
    
    @Value("${mqtt.username:}")
    private String username;
    
    @Value("${mqtt.password:}")
    private String password;
    
    @Value("${mqtt.ssl.enabled:false}")
    private boolean sslEnabled;
    
    private MqttClient mqttClient;
    private final DeviceRepository deviceRepository;
    private final PumpCommandHistoryRepository pumpCommandHistoryRepository;
    private final RedisTemplate<String, String> redisTemplate;
    private final SimpMessagingTemplate messagingTemplate;
    private final ObjectMapper objectMapper;
    
    @Autowired
    public MqttClientService(DeviceRepository deviceRepository,
                            PumpCommandHistoryRepository pumpCommandHistoryRepository,
                            RedisTemplate<String, String> redisTemplate,
                            SimpMessagingTemplate messagingTemplate) {
        this.deviceRepository = deviceRepository;
        this.pumpCommandHistoryRepository = pumpCommandHistoryRepository;
        this.redisTemplate = redisTemplate;
        this.messagingTemplate = messagingTemplate;
        this.objectMapper = new ObjectMapper();
    }
    
    @PostConstruct
    public void initialize() {
        try {
            // Create MQTT client
            mqttClient = new MqttClient(brokerUrl, clientId + "_" + UUID.randomUUID().toString(), new MemoryPersistence());
            
            // Set connection options
            MqttConnectOptions options = new MqttConnectOptions();
            options.setConnectionTimeout(connectionTimeout);
            options.setKeepAliveInterval(keepAliveInterval);
            options.setAutomaticReconnect(autoReconnect);
            options.setCleanSession(true);
            
            // Authentication
            if (username != null && !username.isEmpty()) {
                options.setUserName(username);
                if (password != null && !password.isEmpty()) {
                    options.setPassword(password.toCharArray());
                }
            }
            
            // Set callback
            mqttClient.setCallback(new MqttCallback() {
                @Override
                public void connectionLost(Throwable cause) {
                    logger.error("MQTT connection lost: {}", cause.getMessage());
                    if (autoReconnect) {
                        reconnect();
                    }
                }
                
                @Override
                public void messageArrived(String topic, MqttMessage message) throws Exception {
                    // Check if it's a command_response topic
                    if (topic.contains("/command_response")) {
                        handleCommandResponse(topic, message);
                    } else {
                        handleSensorDataMessage(topic, message);
                    }
                }
                
                @Override
                public void deliveryComplete(IMqttDeliveryToken token) {
                    // Not used for subscriptions
                }
            });
            
            // Connect to broker
            mqttClient.connect(options);
            
            // Subscribe to all device topics
            subscribeToAllDeviceTopics();
            
        } catch (MqttException e) {
            logger.error("Failed to initialize MQTT client: {}", e.getMessage(), e);
        }
    }
    
    private void subscribeToAllDeviceTopics() {
        try {
            List<Device> devices = deviceRepository.findAll();
            
            if (devices.isEmpty()) {
                return;
            }
            
            for (Device device : devices) {
                subscribeToDeviceTopics(device.getDeviceId());
            }
            
        } catch (Exception e) {
            logger.error("Error subscribing to device topics: {}", e.getMessage(), e);
        }
    }
    
    private void handleSensorDataMessage(String topic, MqttMessage message) {
        try {
            String[] topicParts = topic.split("/");
            if (topicParts.length < 3 || !topicParts[0].equals("device") || !topicParts[2].equals("data")) {
                logger.warn("Invalid topic format: {}", topic);
                return;
            }
            
            String deviceId = topicParts[1];
            String payload = new String(message.getPayload());
            DeviceSensorData sensorData = objectMapper.readValue(payload, DeviceSensorData.class);
            
            // Store in Redis
            String redisKey = redisPrefix + deviceId;
            redisTemplate.opsForValue().set(redisKey, objectMapper.writeValueAsString(sensorData));
            
            // Send to WebSocket
            messagingTemplate.convertAndSend("/topic/" + topic, sensorData);
            
        } catch (Exception e) {
            logger.error("Error handling sensor data from topic {}: {}", topic, e.getMessage(), e);
        }
    }

    private void handleCommandResponse(String topic, MqttMessage message) {
        try {
            String[] topicParts = topic.split("/");
            if (topicParts.length < 3 || !topicParts[0].equals("device") || !topicParts[2].equals("command_response")) {
                logger.warn("Invalid command_response topic format: {}", topic);
                return;
            }
            
            CommandResponse commandResponse = objectMapper.readValue(
                new String(message.getPayload()), 
                CommandResponse.class
            );
            
            if (commandResponse.getCommandId() == null) {
                logger.warn("Command response missing command_id");
                return;
            }
            
            PumpCommandHistory commandHistory = pumpCommandHistoryRepository
                .findByCommandId(commandResponse.getCommandId())
                .orElse(null);
            
            if (commandHistory == null) {
                logger.warn("Command history not found for command_id: {}", commandResponse.getCommandId());
                return;
            }
            
            String responseStatus = commandResponse.getStatus();
            if (responseStatus == null || responseStatus.isEmpty()) {
                logger.warn("Command response missing status for command_id: {}", commandResponse.getCommandId());
                return;
            }
            
            responseStatus = responseStatus.toLowerCase();
            
            if ("accomplished".equals(responseStatus)) {
                commandHistory.setStatus(PumpCommandStatus.ACCOMPLISHED);
                pumpCommandHistoryRepository.save(commandHistory);
                
            } else if ("interrupted".equals(responseStatus)) {
                commandHistory.setStatus(PumpCommandStatus.INTERRUPTED);
                long elapsedMinutes = java.time.Duration.between(
                    commandHistory.getCreatedAt(), 
                    java.time.LocalDateTime.now()
                ).toMinutes();
                commandHistory.setDuration((int) elapsedMinutes);
                pumpCommandHistoryRepository.save(commandHistory);
            } else {
                logger.warn("Unknown status in command response: {}", responseStatus);
            }
            
        } catch (Exception e) {
            logger.error("Error handling command response from topic {}: {}", topic, e.getMessage(), e);
        }
    }
    
    private void reconnect() {
        int maxRetries = 5;
        int retryCount = 0;
        
        while (retryCount < maxRetries) {
            try {
                Thread.sleep(5000);
                if (!mqttClient.isConnected()) {
                    mqttClient.reconnect();
                    subscribeToAllDeviceTopics();
                    return;
                }
            } catch (Exception e) {
                retryCount++;
                logger.warn("Reconnection attempt {} failed: {}", retryCount, e.getMessage());
            }
        }
        
        logger.error("Failed to reconnect MQTT client after {} attempts", maxRetries);
    }
    
    public void subscribeToDeviceTopics(String deviceId) {
        if (mqttClient == null || !mqttClient.isConnected()) {
            logger.warn("MQTT client is not connected. Cannot subscribe to device: {}", deviceId);
            return;
        }
        
        try {
            mqttClient.subscribe("device/" + deviceId + "/data", 1);
            mqttClient.subscribe("device/" + deviceId + "/command_response", 1);
        } catch (MqttException e) {
            logger.error("Failed to subscribe to device {} topics: {}", deviceId, e.getMessage());
        }
    }
    
    public boolean publishCommand(String deviceId, String command, Integer duration, UUID commandId) {
        if (mqttClient == null || !mqttClient.isConnected()) {
            logger.warn("MQTT client is not connected. Cannot publish command to device: {}", deviceId);
            return false;
        }
        
        try {
            String topic = "device/" + deviceId + "/command";
            String commandJson = buildCommandJson(command, duration, commandId);
            
            MqttMessage message = new MqttMessage(commandJson.getBytes());
            message.setQos(1);
            message.setRetained(false);
            
            mqttClient.publish(topic, message);
            return true;
            
        } catch (MqttException e) {
            logger.error("Failed to publish command to device {}: {}", deviceId, e.getMessage());
            return false;
        }
    }
    
    private String buildCommandJson(String command, Integer duration, UUID commandId) {
        StringBuilder json = new StringBuilder("{\"command\":\"").append(command).append("\"");
        
        if (duration != null && duration > 0) {
            json.append(",\"duration\":").append(duration);
        }
        
        if (commandId != null) {
            json.append(",\"command_id\":\"").append(commandId).append("\"");
        }
        
        return json.append("}").toString();
    }
    
    public boolean publishCommand(String deviceId, String command, Integer duration) {
        return publishCommand(deviceId, command, duration, null);
    }
    
    @PreDestroy
    public void disconnect() {
        try {
            if (mqttClient != null && mqttClient.isConnected()) {
                mqttClient.disconnect();
                mqttClient.close();
            }
        } catch (MqttException e) {
            logger.error("Error closing MQTT client: {}", e.getMessage());
        }
    }
}

