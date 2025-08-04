package com.blackpink.gym.service.impl;

import com.blackpink.gym.config.MqttConfig;
import com.blackpink.gym.dto.MqttMessage;
import com.blackpink.gym.dto.MqttIdentifyRecord;
import com.blackpink.gym.dto.DeviceOnlineRequest;
import com.blackpink.gym.entity.AccessControlDevice;
import com.blackpink.gym.event.IdentifyRecordEvent;
import com.blackpink.gym.service.MqttService;
import com.blackpink.gym.service.AccessControlDeviceService;
import com.blackpink.gym.service.DeviceOnlineService;
import com.blackpink.gym.websocket.MqttWebSocketHandler;
import com.blackpink.gym.factory.MqttMessageFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Scheduled;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

/**
 * MQTT服务实现类
 * 包含增强的消息去重、缓存管理和并发控制机制
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MqttServiceImpl implements MqttService {
    
    private final MqttConfig mqttConfig;
    private final ObjectMapper objectMapper;
    private final AccessControlDeviceService accessControlDeviceService;
    private final ApplicationEventPublisher eventPublisher;
    private final DeviceOnlineService deviceOnlineService;
    private final MqttWebSocketHandler webSocketHandler;
    private final MqttMessageFactory mqttMessageFactory;
    
    private MqttClient mqttClient;
    private final Map<String, CompletableFuture<MqttMessage>> pendingRequests = new ConcurrentHashMap<>();
    private final Map<String, AccessControlDevice> onlineDevices = new ConcurrentHashMap<>();
    
    // 增强的消息去重和缓存机制
    private final Map<String, Long> processedMessages = new ConcurrentHashMap<>();
    private final Map<String, String> messageIdToDeviceMap = new ConcurrentHashMap<>();
    private final AtomicInteger duplicateMessageCount = new AtomicInteger(0);
    private final AtomicInteger totalProcessedMessageCount = new AtomicInteger(0);
    
    // 基于消息内容的去重缓存
    private final Map<String, Long> processedMessageContents = new ConcurrentHashMap<>();
    
    // 缓存配置
    private static final long MESSAGE_CACHE_EXPIRE_TIME = 30 * 60 * 1000; // 延长到30分钟过期
    private static final int MAX_CACHE_SIZE = 10000; // 最大缓存消息数
    private static final long CACHE_CLEANUP_INTERVAL = 60 * 1000; // 1分钟清理一次
    
    @Override
    public void connect() {
        try {
            if (mqttClient != null && mqttClient.isConnected()) {
                log.info("MQTT客户端已连接");
                return;
            }
            
            String serverUrl = mqttConfig.getServerUrl();
            String clientId = mqttConfig.getClientId() + "-" + UUID.randomUUID().toString().substring(0, 8);
            
            mqttClient = new MqttClient(serverUrl, clientId, new MemoryPersistence());
            
            MqttConnectOptions options = new MqttConnectOptions();
            options.setServerURIs(new String[]{serverUrl});
            options.setConnectionTimeout(mqttConfig.getConnectionTimeout());
            options.setKeepAliveInterval(mqttConfig.getKeepAliveInterval());
            options.setAutomaticReconnect(mqttConfig.getAutomaticReconnect());
            options.setCleanSession(mqttConfig.getCleanSession());
            
            if (mqttConfig.getUsername() != null && !mqttConfig.getUsername().isEmpty()) {
                options.setUserName(mqttConfig.getUsername());
            }
            if (mqttConfig.getPassword() != null && !mqttConfig.getPassword().isEmpty()) {
                options.setPassword(mqttConfig.getPassword().toCharArray());
            }
            
            // 设置回调
            mqttClient.setCallback(new MqttCallback() {
                @Override
                public void connectionLost(Throwable cause) {
                    log.error("MQTT连接丢失", cause);
                }
                
                @Override
                public void messageArrived(String topic, org.eclipse.paho.client.mqttv3.MqttMessage message) {
                    handleMessageArrived(topic, message);
                }
                
                @Override
                public void deliveryComplete(IMqttDeliveryToken token) {
                    log.debug("消息发送完成: {}", token.getMessageId());
                }
            });
            
            mqttClient.connect(options);
            log.info("MQTT客户端连接成功: {}", serverUrl);
            
            // 订阅设备消息主题
            // 只订阅必要的主题，避免重复处理
            subscribe("device/uface/+/event", 1);    // 设备事件（包括识别记录推送）
            subscribe("device/uface/+/reply", 1);    // 设备回复
            subscribe("device/uface/online", 1);     // 设备上线
            subscribe("device/uface/upload", 1);   // 设备上传主题
            // 移除 upload 主题订阅，避免与 event 主题重复处理 pushIdentifyRecord
            
            // 启动消息缓存清理任务
            startMessageCacheCleanup();
            log.info("消息缓存清理任务已启动");
            
        } catch (MqttException e) {
            log.error("MQTT连接失败", e);
            throw new RuntimeException("MQTT连接失败: " + e.getMessage());
        }
    }
    
    @Override
    public void disconnect() {
        try {
            if (mqttClient != null && mqttClient.isConnected()) {
                mqttClient.disconnect();
                log.info("MQTT客户端已断开连接");
            }
        } catch (MqttException e) {
            log.error("MQTT断开连接失败", e);
        }
    }
    
    @Override
    public boolean publishMessage(AccessControlDevice device, String topic, String message) {
        try {
            if (mqttClient == null || !mqttClient.isConnected()) {
                log.error("MQTT客户端未连接");
                return false;
            }
            
            org.eclipse.paho.client.mqttv3.MqttMessage mqttMessage = new org.eclipse.paho.client.mqttv3.MqttMessage(message.getBytes());
            mqttMessage.setQos(1);
            mqttMessage.setRetained(false);
            
            mqttClient.publish(topic, mqttMessage);
            log.info("消息发送成功 - 主题: {}, 设备: {}", topic, device.getDeviceName());
            return true;
            
        } catch (MqttException e) {
            log.error("消息发送失败 - 主题: {}, 设备: {}", topic, device.getDeviceName(), e);
            return false;
        }
    }
    
    @Override
    public CompletableFuture<Boolean> publishMessageAsync(AccessControlDevice device, String topic, String message) {
        return CompletableFuture.supplyAsync(() -> publishMessage(device, topic, message));
    }
    
    @Override
    public void subscribe(String topic, int qos) {
        try {
            if (mqttClient != null && mqttClient.isConnected()) {
                mqttClient.subscribe(topic, qos);
                log.info("订阅主题成功: {}, QoS: {}", topic, qos);
            }
        } catch (MqttException e) {
            log.error("订阅主题失败: {}", topic, e);
        }
    }
    
    @Override
    public void unsubscribe(String topic) {
        try {
            if (mqttClient != null && mqttClient.isConnected()) {
                mqttClient.unsubscribe(topic);
                log.info("取消订阅主题成功: {}", topic);
            }
        } catch (MqttException e) {
            log.error("取消订阅主题失败: {}", topic, e);
        }
    }
    
    @Override
    public MqttMessage sendOnlineResponse(AccessControlDevice device, MqttMessage requestMessage) {
        try {
            // 解析设备上线请求
            Map<String, Object> requestData = requestMessage.getData();
            String deviceNo = (String) requestData.get("deviceNo");
            
            // 记录设备在线状态
            onlineDevices.put(deviceNo, device);
            
            // 构建响应数据
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("bind", false);
            responseData.put("subscribedReply", true);
            responseData.put("requireQos", 0);
            responseData.put("platformKey", "blackpink-gym-platform-key-2024");
            responseData.put("platformName", "BlackPink健身房");
            responseData.put("platformIV", "blackpink-iv-16");
            
            MqttMessage response = MqttMessage.createSuccessResponse(requestMessage.getId(), responseData);
            
            // 发送响应
            String responseTopic = "device/uface/" + deviceNo + "/response";
            String responseJson = objectMapper.writeValueAsString(response);
            publishMessage(device, responseTopic, responseJson);
            
            log.info("设备上线响应发送成功: {}", deviceNo);
            return response;
            
        } catch (Exception e) {
            log.error("发送设备上线响应失败", e);
            return MqttMessage.createErrorResponse(requestMessage.getId(), 500, "内部服务器错误");
        }
    }
    
    @Override
    public MqttMessage sendPersonRegisterRequest(AccessControlDevice device, Map<String, Object> personData) {
        try {
            String messageId = UUID.randomUUID().toString();
            MqttMessage request = MqttMessage.createRequest("person.create", messageId, personData);
            
            String topic = "device/uface/" + device.getSerialNumber() + "/request";
            String requestJson = objectMapper.writeValueAsString(request);
            
            // 创建等待响应的Future
            CompletableFuture<MqttMessage> responseFuture = new CompletableFuture<>();
            pendingRequests.put(messageId, responseFuture);
            
            // 发送请求
            boolean sent = publishMessage(device, topic, requestJson);
            if (!sent) {
                pendingRequests.remove(messageId);
                return MqttMessage.createErrorResponse(messageId, 500, "消息发送失败");
            }
            
            // 等待响应（超时10秒）
            try {
                MqttMessage response = responseFuture.get(10, TimeUnit.SECONDS);
                pendingRequests.remove(messageId);
                return response;
            } catch (Exception e) {
                pendingRequests.remove(messageId);
                log.error("等待设备响应超时: {}", messageId);
                return MqttMessage.createErrorResponse(messageId, 408, "请求超时");
            }
            
        } catch (Exception e) {
            log.error("发送人员注册请求失败", e);
            return MqttMessage.createErrorResponse(UUID.randomUUID().toString(), 500, "内部服务器错误");
        }
    }
    
    @Override
    public MqttMessage sendPersonUpdateRequest(AccessControlDevice device, Map<String, Object> personData) {
        try {
            String messageId = UUID.randomUUID().toString();
            MqttMessage request = MqttMessage.createRequest("person.update", messageId, personData);
            
            String topic = "device/uface/" + device.getSerialNumber() + "/request";
            String requestJson = objectMapper.writeValueAsString(request);
            
            // 创建等待响应的Future
            CompletableFuture<MqttMessage> responseFuture = new CompletableFuture<>();
            pendingRequests.put(messageId, responseFuture);
            
            // 发送请求
            boolean sent = publishMessage(device, topic, requestJson);
            if (!sent) {
                pendingRequests.remove(messageId);
                return MqttMessage.createErrorResponse(messageId, 500, "消息发送失败");
            }
            
            // 等待响应（超时10秒）
            try {
                MqttMessage response = responseFuture.get(10, TimeUnit.SECONDS);
                pendingRequests.remove(messageId);
                return response;
            } catch (Exception e) {
                pendingRequests.remove(messageId);
                log.error("等待设备响应超时: {}", messageId);
                return MqttMessage.createErrorResponse(messageId, 408, "请求超时");
            }
            
        } catch (Exception e) {
            log.error("发送人员更新请求失败", e);
            return MqttMessage.createErrorResponse(UUID.randomUUID().toString(), 500, "内部服务器错误");
        }
    }
    
    @Override
    public MqttMessage sendPersonDeleteRequest(AccessControlDevice device, String personId) {
        try {
            String messageId = UUID.randomUUID().toString();
            Map<String, Object> data = new HashMap<>();
            data.put("personId", personId);
            
            MqttMessage request = MqttMessage.createRequest("person.delete", messageId, data);
            
            String topic = "device/uface/" + device.getSerialNumber() + "/request";
            String requestJson = objectMapper.writeValueAsString(request);
            
            // 创建等待响应的Future
            CompletableFuture<MqttMessage> responseFuture = new CompletableFuture<>();
            pendingRequests.put(messageId, responseFuture);
            
            // 发送请求
            boolean sent = publishMessage(device, topic, requestJson);
            if (!sent) {
                pendingRequests.remove(messageId);
                return MqttMessage.createErrorResponse(messageId, 500, "消息发送失败");
            }
            
            // 等待响应（超时10秒）
            try {
                MqttMessage response = responseFuture.get(10, TimeUnit.SECONDS);
                pendingRequests.remove(messageId);
                return response;
            } catch (Exception e) {
                pendingRequests.remove(messageId);
                log.error("等待设备响应超时: {}", messageId);
                return MqttMessage.createErrorResponse(messageId, 408, "请求超时");
            }
            
        } catch (Exception e) {
            log.error("发送人员删除请求失败", e);
            return MqttMessage.createErrorResponse(UUID.randomUUID().toString(), 500, "内部服务器错误");
        }
    }
    
    @Override
    public MqttMessage sendActivationRequest(AccessControlDevice device, String password) {
        try {
            String messageId = UUID.randomUUID().toString();
            Map<String, Object> data = new HashMap<>();
            data.put("deviceNo", device.getSerialNumber());
            data.put("password", password); // 注意：实际应该加密
            
            MqttMessage request = MqttMessage.createRequest("activation", messageId, data);
            
            String topic = "device/uface/" + device.getSerialNumber() + "/request";
            String requestJson = objectMapper.writeValueAsString(request);
            
            // 创建等待响应的Future
            CompletableFuture<MqttMessage> responseFuture = new CompletableFuture<>();
            pendingRequests.put(messageId, responseFuture);
            
            // 发送请求
            boolean sent = publishMessage(device, topic, requestJson);
            if (!sent) {
                pendingRequests.remove(messageId);
                return MqttMessage.createErrorResponse(messageId, 500, "消息发送失败");
            }
            
            // 等待响应（超时10秒）
            try {
                MqttMessage response = responseFuture.get(10, TimeUnit.SECONDS);
                pendingRequests.remove(messageId);
                return response;
            } catch (Exception e) {
                pendingRequests.remove(messageId);
                log.error("等待设备响应超时: {}", messageId);
                return MqttMessage.createErrorResponse(messageId, 408, "请求超时");
            }
            
        } catch (Exception e) {
            log.error("发送设备激活请求失败", e);
            return MqttMessage.createErrorResponse(UUID.randomUUID().toString(), 500, "内部服务器错误");
        }
    }
    
    @Override
    public boolean isDeviceOnline(AccessControlDevice device) {
        return onlineDevices.containsKey(device.getSerialNumber());
    }
    
    /**
     * 处理接收到的MQTT消息
     */
    private void handleMessageArrived(String topic, org.eclipse.paho.client.mqttv3.MqttMessage message) {
        String payload = null;
        MqttMessage mqttMessage = null;
        
        try {
            payload = new String(message.getPayload());
            log.info("收到MQTT消息 - 主题: {}, 内容: {}", topic, payload);
            
            // 解析消息
            mqttMessage = objectMapper.readValue(payload, MqttMessage.class);
            
            // 广播消息到WebSocket客户端（在去重检查前，确保前端能收到所有消息）
            try {
                Map<String, Object> wsMessage = new HashMap<>();
                wsMessage.put("topic", topic);
                wsMessage.put("payload", payload);
                wsMessage.put("qos", message.getQos());
                wsMessage.put("retained", message.isRetained());
                wsMessage.put("timestamp", System.currentTimeMillis());
                
                webSocketHandler.broadcastMqttMessage(topic, wsMessage);
                log.debug("MQTT消息已广播到WebSocket客户端: 主题={}", topic);
            } catch (Exception e) {
                log.warn("广播MQTT消息到WebSocket失败: 主题={}", topic, e);
            }
            
            // 消息去重检查
            if (!isMessageProcessable(mqttMessage)) {
                // 对于重复消息，发送处理成功的响应而不是直接跳过
                handleDuplicateMessage(topic, mqttMessage);
                return; // 重复消息已处理并回复，直接返回
            }
            
            // 标记消息处理开始
            boolean processedSuccessfully = false;
            
            try {
                // 根据主题类型处理消息
                if (topic.endsWith("/event")) {
                    handleDeviceEvent(topic, mqttMessage);
                    processedSuccessfully = true;
                } else if (topic.endsWith("/reply")) {
                    handleDeviceReply(topic, mqttMessage);
                    processedSuccessfully = true;
                } else if (topic.equals("device/uface/online")) {
                    handleDeviceOnlineRequest(topic, mqttMessage);
                    processedSuccessfully = true;
                } else if (topic.endsWith("/upload")) {
                    handleDeviceUpload(topic, mqttMessage);
                    processedSuccessfully = true;
                } else {
                    log.warn("未知的MQTT主题: {}", topic);
                    processedSuccessfully = true; // 未知主题也标记为成功，避免重复日志
                }
                
                // 处理成功后统一发送成功回复并标记为已处理
                if (processedSuccessfully) {
                    sendUniversalSuccessResponse(topic, mqttMessage);
                    markMessageAsProcessed(mqttMessage);
                }
                
            } catch (Exception e) {
                log.error("处理MQTT消息时发生异常 - 主题: {}, 消息ID: {}", topic, mqttMessage.getId(), e);
                // 处理失败时也要发送错误回复，但不标记为已处理
                sendUniversalErrorResponse(topic, mqttMessage, e.getMessage());
                processedSuccessfully = false;
                // 不重新抛出异常，避免外层catch再次处理
            }
            
        } catch (Exception e) {
            log.error("处理MQTT消息失败 - 主题: {}, 解析错误", topic, e);
            // 消息解析失败时，尝试发送通用错误回复
            if (mqttMessage != null) {
                sendUniversalErrorResponse(topic, mqttMessage, "消息解析失败: " + e.getMessage());
            }
        }
    }
    
    /**
     * 处理重复消息 - 发送处理成功的响应
     */
    private void handleDuplicateMessage(String topic, MqttMessage message) {
        log.info("处理重复消息，发送成功响应: 主题={}, 消息ID={}", topic, message.getId());
        
        try {
            // 统一发送成功响应，不管什么类型的重复消息
            sendUniversalSuccessResponse(topic, message);
        } catch (Exception e) {
            log.warn("处理重复消息响应时发生异常: 主题={}, 消息ID={}", topic, message.getId(), e);
        }
    }
    
    /**
     * 统一发送成功回复消息
     * 根据主题自动判断设备并发送标准成功响应
     */
    private void sendUniversalSuccessResponse(String topic, MqttMessage message) {
        try {
            // 对于不需要回复的主题类型，直接记录日志并返回
            if (topic.endsWith("/reply")) {
                log.debug("设备回复消息不需要响应: 主题={}, 消息ID={}", topic, message.getId());
                return;
            }
            
            String deviceSn = null;
            
            // 根据不同主题类型提取设备序列号
            if (topic.equals("device/uface/online")) {
                // 从消息数据中提取设备序列号
                try {
                    DeviceOnlineRequest request = objectMapper.convertValue(message.getData(), DeviceOnlineRequest.class);
                    if (request != null && request.getDeviceNo() != null) {
                        deviceSn = request.getDeviceNo();
                    }
                } catch (Exception e) {
                    log.warn("解析设备上线消息失败: {}", e.getMessage());
                }
            } else if (topic.contains("/")) {
                // 从主题路径中提取设备序列号 (如: device/uface/E03C1CB47E075502/upload)
                deviceSn = extractDeviceSnFromTopic(topic);
            }
            
            // 如果无法提取设备序列号，记录日志并返回
            if (deviceSn == null || deviceSn.trim().isEmpty()) {
                log.debug("无法提取设备序列号，跳过回复: 主题={}, 消息ID={}", topic, message.getId());
                return;
            }
            
            // 查找设备信息
            AccessControlDevice device = findDeviceBySerialNumber(deviceSn);
            
            // 创建标准成功响应
            MqttMessage response = mqttMessageFactory.createDeviceSuccessResponse(message.getId());
            String responseTopic = String.format("device/uface/%s/response", deviceSn);
            String responseJson = objectMapper.writeValueAsString(response);
            
            // 发送响应
            if (device != null) {
                publishMessage(device, responseTopic, responseJson);
                log.info("统一成功回复已发送: 设备={}, 主题={}, 消息ID={}", device.getDeviceName(), topic, message.getId());
            } else {
                publishMessageWithoutDevice(responseTopic, responseJson);
                log.info("统一成功回复已发送: 设备SN={}, 主题={}, 消息ID={}", deviceSn, topic, message.getId());
            }
            
        } catch (Exception e) {
            log.error("发送统一成功回复失败: 主题={}, 消息ID={}", topic, message.getId(), e);
        }
    }
    
    /**
     * 统一发送错误回复消息
     * 根据主题自动判断设备并发送标准错误响应
     */
    private void sendUniversalErrorResponse(String topic, MqttMessage message, String errorMessage) {
        try {
            // 对于不需要回复的主题类型，直接记录日志并返回
            if (topic.endsWith("/reply")) {
                log.debug("设备回复消息不需要错误响应: 主题={}, 消息ID={}", topic, message.getId());
                return;
            }
            
            String deviceSn = null;
            
            // 根据不同主题类型提取设备序列号
            if (topic.equals("device/uface/online")) {
                // 从消息数据中提取设备序列号
                try {
                    DeviceOnlineRequest request = objectMapper.convertValue(message.getData(), DeviceOnlineRequest.class);
                    if (request != null && request.getDeviceNo() != null) {
                        deviceSn = request.getDeviceNo();
                    }
                } catch (Exception e) {
                    log.warn("解析设备上线消息失败: {}", e.getMessage());
                }
            } else if (topic.contains("/")) {
                // 从主题路径中提取设备序列号
                deviceSn = extractDeviceSnFromTopic(topic);
            }
            
            // 如果无法提取设备序列号，记录日志并返回
            if (deviceSn == null || deviceSn.trim().isEmpty()) {
                log.debug("无法提取设备序列号，跳过错误回复: 主题={}, 消息ID={}", topic, message.getId());
                return;
            }
            
            // 查找设备信息
            AccessControlDevice device = findDeviceBySerialNumber(deviceSn);
            
            // 创建标准错误响应
            MqttMessage response = mqttMessageFactory.createDeviceErrorResponse(message.getId(), 1, errorMessage);
            String responseTopic = String.format("device/uface/%s/response", deviceSn);
            String responseJson = objectMapper.writeValueAsString(response);
            
            // 发送响应
            if (device != null) {
                publishMessage(device, responseTopic, responseJson);
                log.info("统一错误回复已发送: 设备={}, 主题={}, 消息ID={}, 错误={}", device.getDeviceName(), topic, message.getId(), errorMessage);
            } else {
                publishMessageWithoutDevice(responseTopic, responseJson);
                log.info("统一错误回复已发送: 设备SN={}, 主题={}, 消息ID={}, 错误={}", deviceSn, topic, message.getId(), errorMessage);
            }
            
        } catch (Exception e) {
            log.error("发送统一错误回复失败: 主题={}, 消息ID={}, 原错误={}", topic, message.getId(), errorMessage, e);
        }
    }
    
    /**
     * 检查消息是否可以处理（基于消息ID+时间戳的去重检查，但不标记为已处理）
     */
    private boolean isMessageProcessable(MqttMessage message) {
        // 生成基于消息ID+时间戳的唯一标识
        String messageKey = generateMessageUniqueKey(message);
        if (messageKey == null) {
            log.warn("无法生成消息唯一标识，允许处理: messageId={}", message.getId());
            return true; // 如果无法生成唯一标识，允许处理
        }
        
        // 基于消息ID+时间戳的去重检查
        long currentTime = System.currentTimeMillis();
        Long processedTime = processedMessages.get(messageKey);
        if (processedTime != null) {
            if (currentTime - processedTime < MESSAGE_CACHE_EXPIRE_TIME) {
                duplicateMessageCount.incrementAndGet();
                log.info("消息已处理过，跳过: 消息标识={}, messageId={}, timestamp={}", 
                    messageKey, message.getId(), message.getTimestamp());
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * 生成消息唯一标识（消息ID+时间戳）
     */
    private String generateMessageUniqueKey(MqttMessage message) {
        String messageId = message.getId();
        Long timestamp = message.getTimestamp();
        
        // 如果消息ID为空，尝试使用内容哈希
        if (messageId == null || messageId.trim().isEmpty()) {
            messageId = "NO_ID_" + System.currentTimeMillis(); // 使用当前时间作为备用ID
        }
        
        // 如果时间戳为空，使用当前时间
        if (timestamp == null) {
            timestamp = System.currentTimeMillis();
        }
        
        // 组合消息ID和时间戳，形成唯一标识
        // 使用分钟级时间戳，忽略秒级差异，避免网络延迟导致的时间微小差异
        long minuteTimestamp = (timestamp / 60000) * 60000;
        return messageId + "_" + minuteTimestamp;
    }
    
    /**
     * 标记消息为已处理（只有在消息处理成功后调用）
     */
    private void markMessageAsProcessed(MqttMessage message) {
        long currentTime = System.currentTimeMillis();
        
        // 生成基于消息ID+时间戳的唯一标识并标记为已处理
        String messageKey = generateMessageUniqueKey(message);
        if (messageKey != null) {
            processedMessages.put(messageKey, currentTime);
        }
        
        totalProcessedMessageCount.incrementAndGet();
        log.debug("消息已标记为处理完成: messageKey={}, messageId={}, timestamp={}", 
            messageKey, message.getId(), message.getTimestamp());
    }
    
    /**
     * 生成消息内容的哈希值用于去重
     */
    private String generateMessageContentHash(MqttMessage message) {
        try {
            // 构建用于哈希的内容：方法名 + 数据内容 + 时间戳（忽略秒级差异）
            StringBuilder content = new StringBuilder();
            content.append(message.getMethod() != null ? message.getMethod() : "");
            
            if (message.getData() != null) {
                // 如果是识别记录，提取关键字段进行哈希
                if ("pushIdentifyRecord".equals(message.getMethod())) {
                    Map<String, Object> data = (Map<String, Object>) message.getData();
                    content.append(data.get("personId") != null ? data.get("personId").toString() : "");
                    content.append(data.get("recordId") != null ? data.get("recordId").toString() : "");
                    content.append(data.get("type") != null ? data.get("type").toString() : "");
                    content.append(data.get("result") != null ? data.get("result").toString() : "");
                    
                    // 时间戳取分钟级别，忽略秒级差异
                    Long createAt = (Long) data.get("createAt");
                    if (createAt != null) {
                        long minuteTimestamp = (createAt / 60000) * 60000; // 转换为分钟级时间戳
                        content.append(minuteTimestamp);
                    }
                } else {
                    content.append(objectMapper.writeValueAsString(message.getData()));
                }
            }
            
            // 使用MD5生成哈希
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashBytes = md.digest(content.toString().getBytes(StandardCharsets.UTF_8));
            StringBuilder hashString = new StringBuilder();
            for (byte b : hashBytes) {
                hashString.append(String.format("%02x", b));
            }
            return hashString.toString();
            
        } catch (Exception e) {
            log.warn("生成消息内容哈希失败", e);
            return null;
        }
    }
    
    /**
     * 启动消息缓存清理定时任务
     */
    private void startMessageCacheCleanup() {
        CompletableFuture.runAsync(() -> {
            while (true) {
                try {
                    Thread.sleep(60000); // 每分钟清理一次
                    cleanupExpiredMessages();
                } catch (InterruptedException e) {
                    log.warn("消息缓存清理任务被中断");
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                    log.error("消息缓存清理失败", e);
                }
            }
        });
    }
    
    /**
     * 清理过期的消息缓存（增强版）
     */
    @Scheduled(fixedRate = 60000) // 每60秒执行一次
    public void scheduledCleanupExpiredMessages() {
        try {
            cleanupExpiredMessages();
            
            // 检查缓存大小
            int totalCacheSize = processedMessages.size() + processedMessageContents.size();
            if (totalCacheSize > MAX_CACHE_SIZE * 0.8) {
                log.warn("消息缓存接近最大容量: 当前={}, 最大={}", totalCacheSize, MAX_CACHE_SIZE);
            }
            
            // 定期输出统计信息
            if (totalProcessedMessageCount.get() % 100 == 0 && totalProcessedMessageCount.get() > 0) {
                log.info("MQTT消息处理统计 - 总处理: {}, 重复: {}, ID缓存: {}, 内容缓存: {}", 
                    totalProcessedMessageCount.get(),
                    duplicateMessageCount.get(),
                    processedMessages.size(),
                    processedMessageContents.size());
            }
            
        } catch (Exception e) {
            log.error("定时清理消息缓存失败", e);
        }
    }
    
    /**
     * 清理过期的消息缓存
     */
    private void cleanupExpiredMessages() {
        long currentTime = System.currentTimeMillis();
        
        // 清理基于ID的缓存
        AtomicInteger removedIdCount = new AtomicInteger(0);
        processedMessages.entrySet().removeIf(entry -> {
            boolean expired = currentTime - entry.getValue() > MESSAGE_CACHE_EXPIRE_TIME;
            if (expired) {
                removedIdCount.incrementAndGet();
                messageIdToDeviceMap.remove(entry.getKey()); // 同时清理映射
            }
            return expired;
        });
        
        // 清理基于内容的缓存
        AtomicInteger removedContentCount = new AtomicInteger(0);
        processedMessageContents.entrySet().removeIf(entry -> {
            boolean expired = currentTime - entry.getValue() > MESSAGE_CACHE_EXPIRE_TIME;
            if (expired) {
                removedContentCount.incrementAndGet();
            }
            return expired;
        });
        
        if (removedIdCount.get() > 0 || removedContentCount.get() > 0) {
            log.debug("清理过期消息缓存: ID缓存={} 条, 内容缓存={} 条", 
                removedIdCount.get(), removedContentCount.get());
        }
    }
    
    /**
     * 处理设备事件
     */
    private void handleDeviceEvent(String topic, MqttMessage message) {
        log.info("处理设备事件: {}", message.getMethod());
        
        try {
            String method = message.getMethod();
            if ("pushIdentifyRecord".equals(method)) {
                handleIdentifyRecordPush(topic, message);
            } else if ("online".equals(method)) {
                handleDeviceOnlineRequest(topic, message);
            } else {
                log.warn("未知的设备事件类型: {}", method);
            }
        } catch (Exception e) {
            log.error("处理设备事件失败", e);
            // 重新抛出异常，确保上层知道处理失败
            throw new RuntimeException("设备事件处理失败", e);
        }
    }
    
    /**
     * 处理设备回复
     */
    private void handleDeviceReply(String topic, MqttMessage message) {
        log.info("处理设备回复: {}", message.getId());
        
        // 查找对应的等待响应的Future
        CompletableFuture<MqttMessage> responseFuture = pendingRequests.get(message.getId());
        if (responseFuture != null) {
            responseFuture.complete(message);
            pendingRequests.remove(message.getId()); // 移除已完成的请求
        } else {
            log.warn("未找到对应的请求: {}", message.getId());
        }
    }
    
    /**
     * 处理设备上传
     */
    private void handleDeviceUpload(String topic, MqttMessage message) {
        log.info("处理设备上传: 主题={}, 方法={}", topic, message.getMethod());
        
        try {
            String method = message.getMethod();
            if ("pushIdentifyRecord".equals(method)) {
                handleIdentifyRecordPush(topic, message);
            } else {
                log.warn("未知的设备上传方法: {}", method);
            }
        } catch (Exception e) {
            log.error("处理设备上传失败", e);
            // 重新抛出异常，确保上层知道处理失败
            throw new RuntimeException("设备上传处理失败", e);
        }
    }

    
    /**
     * 处理识别记录推送（增强版本）
     */
    private void handleIdentifyRecordPush(String topic, MqttMessage message) {
        log.info("处理识别记录推送: 主题={}, 消息ID={}", topic, message.getId());
        
        try {
            // 提取设备序列号
            String deviceSn = extractDeviceSnFromTopic(topic);
            if (deviceSn == null) {
                log.error("无法从主题中提取设备序列号: {}", topic);
                return;
            }
            
            // 查找设备信息
            AccessControlDevice device = findDeviceBySerialNumber(deviceSn);
            if (device == null) {
                log.error("设备不存在: {}", deviceSn);
                return;
            }
            
            // 解析识别记录数据
            MqttIdentifyRecord.PushIdentifyRecordRequest record = 
                objectMapper.convertValue(message.getData(), MqttIdentifyRecord.PushIdentifyRecordRequest.class);
            
            // 额外的业务级去重检查
            if (isDuplicateIdentifyRecord(record, deviceSn)) {
                log.warn("识别记录重复，跳过处理: 设备={}, 人员ID={}, 记录ID={}", 
                    deviceSn, record.getPersonId(), record.getRecordId());
                return;
            }
            
            // 发布识别记录事件
            String eventMessageId = message.getId() != null ? message.getId() : UUID.randomUUID().toString();
            IdentifyRecordEvent event = new IdentifyRecordEvent(device, record, topic, eventMessageId);
            eventPublisher.publishEvent(event);
            
            // 事件发布成功后，标记识别记录为已处理
            markIdentifyRecordAsProcessed(record, deviceSn);
            
            log.info("识别记录事件已发布: 设备={}, 人员ID={}, 消息ID={}", 
                deviceSn, record.getPersonId(), eventMessageId);
            
        } catch (Exception e) {
            log.error("处理识别记录推送失败: 主题={}, 消息ID={}", topic, message.getId(), e);
            // 重新抛出异常，确保上层知道处理失败
            throw new RuntimeException("识别记录推送处理失败", e);
        }
    }
    
    /**
     * 检查是否为重复的识别记录（业务级去重检查，不标记为已处理）
     */
    private boolean isDuplicateIdentifyRecord(MqttIdentifyRecord.PushIdentifyRecordRequest record, String deviceSn) {
        if (record == null || record.getPersonId() == null || record.getRecordId() == null) {
            return false;
        }
        
        // 构建业务级别的唯一标识
        String businessKey = String.format("%s_%s_%s_%s_%s", 
            deviceSn, 
            record.getPersonId(), 
            record.getRecordId(),
            record.getType(),
            record.getCreateAt() != null ? (record.getCreateAt() / 60000) * 60000 : "0" // 分钟级时间戳
        );
        
        long currentTime = System.currentTimeMillis();
        Long processedTime = processedMessageContents.get("IDENTIFY_" + businessKey);
        if (processedTime != null && currentTime - processedTime < MESSAGE_CACHE_EXPIRE_TIME) {
            return true; // 重复记录
        }
        
        // 注意：不再立即标记为已处理，需要在业务处理成功后手动标记
        return false;
    }
    
    /**
     * 标记识别记录为已处理（业务级去重标记）
     */
    private void markIdentifyRecordAsProcessed(MqttIdentifyRecord.PushIdentifyRecordRequest record, String deviceSn) {
        if (record == null || record.getPersonId() == null || record.getRecordId() == null) {
            return;
        }
        
        // 构建业务级别的唯一标识
        String businessKey = String.format("%s_%s_%s_%s_%s", 
            deviceSn, 
            record.getPersonId(), 
            record.getRecordId(),
            record.getType(),
            record.getCreateAt() != null ? (record.getCreateAt() / 60000) * 60000 : "0" // 分钟级时间戳
        );
        
        long currentTime = System.currentTimeMillis();
        processedMessageContents.put("IDENTIFY_" + businessKey, currentTime);
        log.debug("识别记录已标记为处理完成: businessKey={}", businessKey);
    }
    
    /**
     * 从主题中提取设备序列号
     */
    private String extractDeviceSnFromTopic(String topic) {
        // 主题格式: device/uface/{deviceSN}/upload 或 device/uface/{deviceSN}/event
        String[] parts = topic.split("/");
        if (parts.length >= 3) {
            return parts[2];
        }
        return null;
    }
    
    /**
     * 根据序列号查找设备
     */
    private AccessControlDevice findDeviceBySerialNumber(String serialNumber) {
        try {
            // 使用设备服务查找设备
            return accessControlDeviceService.list().stream()
                .filter(device -> serialNumber.equals(device.getSerialNumber()))
                .findFirst()
                .orElse(null);
        } catch (Exception e) {
            log.error("查找设备失败: {}", serialNumber, e);
            return null;
        }
    }
    
    /**
     * 处理设备上线请求
     */
    private void handleDeviceOnlineRequest(String topic, MqttMessage message) {
        log.info("处理设备上线请求: 主题={}, 消息ID={}", topic, message.getId());
        
        try {
            // 解析设备上线请求数据
            DeviceOnlineRequest request = objectMapper.convertValue(message.getData(), DeviceOnlineRequest.class);
            
            // 从消息数据中获取设备序列号，而不是从主题中
            String deviceSn = request.getDeviceNo();
            if (deviceSn == null || deviceSn.trim().isEmpty()) {
                log.error("设备上线请求中缺少设备序列号: {}", message.getData());
                throw new RuntimeException("设备序列号为空");
            }
            
            AccessControlDevice device = findDeviceBySerialNumber(deviceSn);
            if (device == null) {
                log.warn("未找到设备: {}，将创建临时设备信息用于响应", deviceSn);
                // 创建临时设备信息用于响应（可选：也可以选择直接返回错误）
            }
            
            // 处理设备上线
            MqttMessage response = deviceOnlineService.handleDeviceOnline(device, request, message.getId());
            
            // 发送响应给设备 - 对于online主题，响应主题应该是 device/uface/{deviceSn}/response
            String responseTopic = String.format("device/uface/%s/response", deviceSn);
            String responseJson = objectMapper.writeValueAsString(response);
            
            // 如果device为null，创建临时设备对象用于发送响应
            if (device == null) {
                // 使用设备序列号创建最小化的设备信息用于日志
                log.info("向未注册设备发送上线响应: 设备={}, 主题={}", deviceSn, responseTopic);
                // 直接发送消息，不依赖device对象
                publishMessageWithoutDevice(responseTopic, responseJson);
            } else {
                publishMessage(device, responseTopic, responseJson);
            }
            
            log.info("设备上线请求处理完成: 设备={}", deviceSn);
            
        } catch (Exception e) {
            log.error("处理设备上线请求失败", e);
            
            // 尝试发送错误响应
            try {
                String errorResponse = objectMapper.writeValueAsString(
                    mqttMessageFactory.createDeviceErrorResponse(message.getId(), 1, "处理设备上线失败: " + e.getMessage())
                );
                
                // 尝试从消息数据中获取设备序列号
                try {
                    DeviceOnlineRequest request = objectMapper.convertValue(message.getData(), DeviceOnlineRequest.class);
                    String deviceSn = request.getDeviceNo();
                    if (deviceSn != null && !deviceSn.trim().isEmpty()) {
                        String errorTopic = String.format("device/uface/%s/response", deviceSn);
                        publishMessageWithoutDevice(errorTopic, errorResponse);
                        log.info("已发送设备上线错误响应: 设备={}", deviceSn);
                    }
                } catch (Exception ex) {
                    log.error("发送设备上线错误响应失败", ex);
                }
            } catch (Exception ex) {
                log.error("发送设备上线错误响应失败", ex);
            }
            
            // 重新抛出异常，确保上层知道处理失败
            throw new RuntimeException("设备上线请求处理失败", e);
        }
    }
    
    /**
     * 发送MQTT消息（不依赖设备对象）
     */
    private boolean publishMessageWithoutDevice(String topic, String message) {
        try {
            if (mqttClient == null || !mqttClient.isConnected()) {
                log.error("MQTT客户端未连接");
                return false;
            }
            
            org.eclipse.paho.client.mqttv3.MqttMessage mqttMessage = new org.eclipse.paho.client.mqttv3.MqttMessage(message.getBytes());
            mqttMessage.setQos(1);
            mqttMessage.setRetained(false);
            
            mqttClient.publish(topic, mqttMessage);
            log.info("消息发送成功 - 主题: {}", topic);
            return true;
            
        } catch (MqttException e) {
            log.error("消息发送失败 - 主题: {}", topic, e);
            return false;
        }
    }
    
    /**
     * 获取消息处理统计信息
     */
    @Override
    public Map<String, Object> getMessageProcessingStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("总处理消息数", totalProcessedMessageCount.get());
        stats.put("重复消息数", duplicateMessageCount.get());
        stats.put("ID缓存大小", processedMessages.size());
        stats.put("内容缓存大小", processedMessageContents.size());
        stats.put("在线设备数", onlineDevices.size());
        stats.put("待处理请求数", pendingRequests.size());
        stats.put("统计时间", System.currentTimeMillis());
        return stats;
    }
    
    /**
     * 重置消息处理统计
     */
    public void resetMessageProcessingStats() {
        totalProcessedMessageCount.set(0);
        duplicateMessageCount.set(0);
        processedMessages.clear();
        processedMessageContents.clear();
        messageIdToDeviceMap.clear();
        log.info("MQTT消息处理统计已重置");
    }
} 