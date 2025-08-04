package com.blackpink.gym.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

/**
 * 设备API标准响应格式
 * 
 * 示例响应：
 * {
 *   "code": "LAN_SUS-0",
 *   "data": {
 *     "antiTamper": 2,
 *     "comModContent": "hello",
 *     ...
 *   },
 *   "msg": "设置成功",
 *   "result": 1,
 *   "success": true
 * }
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeviceApiResponse {
    
    /**
     * 响应代码，如 "LAN_SUS-0"
     */
    private String code;
    
    /**
     * 业务数据，包含主要的API业务字段
     * 可能是字符串、对象或其他类型
     */
    private Object data;
    
    /**
     * 响应消息
     */
    private String msg;
    
    /**
     * 结果代码，1表示成功，0表示失败
     */
    private Integer result;
    
    /**
     * 是否成功，true表示成功，false表示失败
     */
    private Boolean success;
    
    /**
     * 判断响应是否成功
     * 主要根据success字段判断，result字段作为辅助
     */
    public boolean isSuccess() {
        return success != null && success && (result == null || result == 1);
    }
    
    /**
     * 获取错误信息
     * 优先返回msg字段，如果为空则返回默认错误信息
     */
    public String getErrorMessage() {
        if (msg != null && !msg.trim().isEmpty()) {
            return msg;
        }
        if (code != null && !code.trim().isEmpty()) {
            return "设备错误: " + code;
        }
        return "设备操作失败";
    }
    
    /**
     * 获取data字段作为字符串
     */
    public String getDataAsString() {
        if (data instanceof String) {
            return (String) data;
        }
        return data != null ? data.toString() : null;
    }
    
    /**
     * 获取data字段作为Map
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> getDataAsMap() {
        if (data instanceof Map) {
            return (Map<String, Object>) data;
        }
        return null;
    }
    
    /**
     * 创建成功响应
     */
    public static DeviceApiResponse success(String msg, Object data) {
        DeviceApiResponse response = new DeviceApiResponse();
        response.success = true;
        response.result = 1;
        response.msg = msg;
        response.data = data;
        response.code = "LAN_SUS-0";
        return response;
    }
    
    /**
     * 创建失败响应
     */
    public static DeviceApiResponse error(String code, String msg) {
        DeviceApiResponse response = new DeviceApiResponse();
        response.success = false;
        response.result = 0;
        response.msg = msg;
        response.code = code;
        return response;
    }
} 