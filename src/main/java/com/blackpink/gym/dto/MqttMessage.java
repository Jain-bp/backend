package com.blackpink.gym.dto;

import lombok.Data;
import java.util.Map;
import java.util.HashMap;

/**
 * MQTT消息DTO
 * 用于封装MQTT请求和响应消息
 */
@Data
public class MqttMessage {
    
    /**
     * 接口名
     */
    private String method;
    
    /**
     * UTC时间戳(单位ms)
     */
    private Long timestamp;
    
    /**
     * 消息ID
     */
    private String id;
    
    /**
     * 消息体
     */
    private Map<String, Object> data;
    
    /**
     * 错误码
     */
    private Integer code;
    
    /**
     * 错误信息
     */
    private String message;
    
    /**
     * 创建请求消息
     */
    public static MqttMessage createRequest(String method, String id, Map<String, Object> data) {
        MqttMessage message = new MqttMessage();
        message.setMethod(method);
        message.setTimestamp(System.currentTimeMillis());
        message.setId(id);
        message.setData(data);
        return message;
    }
    
    /**
     * 创建响应消息
     */
    public static MqttMessage createResponse(String id, Integer code, String message, Map<String, Object> data) {
        MqttMessage response = new MqttMessage();
        response.setTimestamp(System.currentTimeMillis());
        response.setId(id);
        response.setCode(code);
        response.setMessage(message);
        response.setData(data);
        return response;
    }
    
    /**
     * 创建成功响应
     */
    public static MqttMessage createSuccessResponse(String id, Map<String, Object> data) {
        return createResponse(id, 0, "success", data);
    }
    
    /**
     * 创建错误响应
     */
    public static MqttMessage createErrorResponse(String id, Integer code, String message) {
        return createResponse(id, code, message, null);
    }
    
    /**
     * 创建设备标准回复消息（符合协议规范）
     */
    public static MqttMessage createDeviceResponse(String id, Integer code, String message) {
        Map<String, Object> data = new HashMap<>();
        data.put("bind", false);                    // 是否开启绑定模式
        data.put("subscribedReply", true);          // 平台是否订阅了回复主题
        data.put("compress", false);                // 是否压缩数据
        data.put("requireQos", 0);                  // 要求的QoS等级
        data.put("platformKey", "123456789012345678901234");  // 平台Key
        data.put("platformName", "BlackPink健身房管理平台");      // 平台显示名字
        data.put("platformIV", "1234567890123456");          // 平台偏移量IV
        
        return createResponse(id, code, message, data);
    }
    
    /**
     * 创建设备成功回复消息
     */
    public static MqttMessage createDeviceSuccessResponse(String id) {
        return createDeviceResponse(id, 0, "success");
    }
    
    /**
     * 创建设备错误回复消息
     */
    public static MqttMessage createDeviceErrorResponse(String id, Integer code, String message) {
        return createDeviceResponse(id, code, message);
    }
} 