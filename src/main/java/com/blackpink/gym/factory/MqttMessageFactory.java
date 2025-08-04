package com.blackpink.gym.factory;

import com.blackpink.gym.config.PlatformCryptoConfig;
import com.blackpink.gym.dto.MqttMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * MQTT消息工厂类
 * 负责创建符合协议规范的MQTT消息，使用安全的加密配置
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MqttMessageFactory {
    
    private final PlatformCryptoConfig platformCryptoConfig;
    
    /**
     * 创建标准设备回复消息（符合协议规范）
     * 包含安全的platformKey和platformIV
     */
    public MqttMessage createDeviceResponse(String id, Integer code, String message) {
        Map<String, Object> data = new HashMap<>();
        data.put("bind", false);                                    // 是否开启绑定模式
        data.put("subscribedReply", true);                          // 平台是否订阅了回复主题
        data.put("compress", false);                                // 是否压缩数据
        data.put("requireQos", 0);                                  // 要求的QoS等级
        data.put("platformKey", platformCryptoConfig.getPlatformKey());      // 24字节安全密钥
        data.put("platformName", platformCryptoConfig.getPlatformName());    // 平台显示名字
        data.put("platformIV", platformCryptoConfig.getPlatformIV());        // 16字节安全IV
        
        MqttMessage response = new MqttMessage();
        response.setTimestamp(System.currentTimeMillis());
        response.setId(id);
        response.setCode(code);
        response.setMessage(message);
        response.setData(data);
        
        log.debug("创建设备回复消息: id={}, code={}, platformKey={}, platformIV={}", 
            id, code, 
            platformCryptoConfig.getSafePlatformKeyDisplay(),
            platformCryptoConfig.getSafePlatformIVDisplay());
        
        return response;
    }
    
    /**
     * 创建设备成功回复消息
     */
    public MqttMessage createDeviceSuccessResponse(String id) {
        return createDeviceResponse(id, 0, "success");
    }
    
    /**
     * 创建设备错误回复消息
     */
    public MqttMessage createDeviceErrorResponse(String id, Integer code, String message) {
        return createDeviceResponse(id, code, message);
    }
    
    /**
     * 创建普通响应消息（不包含设备特定字段）
     */
    public MqttMessage createResponse(String id, Integer code, String message, Map<String, Object> data) {
        MqttMessage response = new MqttMessage();
        response.setTimestamp(System.currentTimeMillis());
        response.setId(id);
        response.setCode(code);
        response.setMessage(message);
        response.setData(data);
        return response;
    }
    
    /**
     * 创建成功响应消息
     */
    public MqttMessage createSuccessResponse(String id, Map<String, Object> data) {
        return createResponse(id, 0, "success", data);
    }
    
    /**
     * 创建错误响应消息
     */
    public MqttMessage createErrorResponse(String id, Integer code, String message) {
        return createResponse(id, code, message, null);
    }
    
    /**
     * 创建请求消息
     */
    public MqttMessage createRequest(String method, String id, Map<String, Object> data) {
        MqttMessage message = new MqttMessage();
        message.setMethod(method);
        message.setTimestamp(System.currentTimeMillis());
        message.setId(id);
        message.setData(data);
        return message;
    }
    
    /**
     * 获取当前使用的加密配置信息（安全显示）
     */
    public String getCryptoConfigInfo() {
        return String.format("PlatformKey: %s, PlatformIV: %s, Enabled: %s", 
            platformCryptoConfig.getSafePlatformKeyDisplay(),
            platformCryptoConfig.getSafePlatformIVDisplay(),
            platformCryptoConfig.isEnabled());
    }
}