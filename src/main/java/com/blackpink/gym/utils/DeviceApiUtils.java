package com.blackpink.gym.utils;

import com.blackpink.gym.dto.DeviceApiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * 设备API调用工具类
 * 统一处理设备API调用和响应解析
 */
@Slf4j
public class DeviceApiUtils {
    
    private static final RestTemplate restTemplate = new RestTemplate();
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * 发送POST请求到设备API
     * 
     * @param deviceIp 设备IP
     * @param devicePort 设备端口
     * @param apiPath API路径
     * @param password 设备密码
     * @param params 请求参数
     * @return 设备响应
     */
    public static DeviceApiResponse postToDevice(String deviceIp, Integer devicePort, String apiPath, 
                                               String password, Map<String, Object> params) {
        try {
            String deviceUrl = String.format("http://%s:%d%s", deviceIp, devicePort, apiPath);
            log.info("调用设备API: {}", deviceUrl);
            
            // 构建请求参数
            MultiValueMap<String, Object> formData = new LinkedMultiValueMap<>();
            formData.add("pass", password);
            
            if (params != null) {
                for (Map.Entry<String, Object> entry : params.entrySet()) {
                    Object value = entry.getValue();
                    if (value instanceof Map || value instanceof java.util.List) {
                        // 复杂对象转换为JSON字符串
                        formData.add(entry.getKey(), objectMapper.writeValueAsString(value));
                    } else {
                        formData.add(entry.getKey(), value);
                    }
                }
            }
            
            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            
            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(formData, headers);
            
            // 发送请求
            ResponseEntity<String> response = restTemplate.postForEntity(deviceUrl, requestEntity, String.class);
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return parseDeviceResponse(response.getBody());
            } else {
                log.error("设备API调用失败，HTTP状态码: {}", response.getStatusCode());
                return DeviceApiResponse.error("HTTP_ERROR", "设备API调用失败，HTTP状态码: " + response.getStatusCode());
            }
            
        } catch (org.springframework.web.client.ResourceAccessException e) {
            // 处理Spring RestTemplate的网络异常
            String message = e.getMessage();
            if (message.contains("Connection reset")) {
                log.error("设备连接重置: {}:{} - {}", deviceIp, devicePort, message);
                return DeviceApiResponse.error("CONNECTION_RESET", "设备连接被重置，请检查设备是否在线");
            } else if (message.contains("Connection refused")) {
                log.error("设备拒绝连接: {}:{} - {}", deviceIp, devicePort, message);
                return DeviceApiResponse.error("CONNECTION_REFUSED", "设备拒绝连接，请检查设备服务是否运行");
            } else if (message.contains("timeout")) {
                log.error("设备连接超时: {}:{} - {}", deviceIp, devicePort, message);
                return DeviceApiResponse.error("CONNECTION_TIMEOUT", "设备连接超时，请检查网络连接");
            } else {
                log.error("设备网络异常: {}:{} - {}", deviceIp, devicePort, message);
                return DeviceApiResponse.error("NETWORK_ERROR", "设备网络异常: " + message);
            }
        } catch (Exception e) {
            log.error("设备API调用异常: {}:{} - {}", deviceIp, devicePort, e.getMessage(), e);
            return DeviceApiResponse.error("UNKNOWN_ERROR", "设备API调用异常: " + e.getMessage());
        }
    }
    
    /**
     * 发送GET请求到设备API
     * 
     * @param deviceIp 设备IP
     * @param devicePort 设备端口
     * @param apiPath API路径
     * @param password 设备密码
     * @param params 请求参数
     * @return 设备响应
     */
    public static DeviceApiResponse getFromDevice(String deviceIp, Integer devicePort, String apiPath, 
                                                String password, Map<String, Object> params) {
        try {
            StringBuilder urlBuilder = new StringBuilder();
            urlBuilder.append(String.format("http://%s:%d%s", deviceIp, devicePort, apiPath));
            urlBuilder.append("?pass=").append(password);
            
            if (params != null) {
                for (Map.Entry<String, Object> entry : params.entrySet()) {
                    urlBuilder.append("&").append(entry.getKey()).append("=").append(entry.getValue());
                }
            }
            
            String deviceUrl = urlBuilder.toString();
            log.info("调用设备API: {}", deviceUrl);
            
            ResponseEntity<String> response = restTemplate.getForEntity(deviceUrl, String.class);
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return parseDeviceResponse(response.getBody());
            } else {
                log.error("设备API调用失败，HTTP状态码: {}", response.getStatusCode());
                return DeviceApiResponse.error("HTTP_ERROR", "设备API调用失败，HTTP状态码: " + response.getStatusCode());
            }
            
        } catch (Exception e) {
            log.error("设备API调用异常: {}", e.getMessage(), e);
            return DeviceApiResponse.error("NETWORK_ERROR", "设备API调用异常: " + e.getMessage());
        }
    }
    
    /**
     * 解析设备响应
     * 
     * @param responseBody 响应体
     * @return 解析后的设备响应
     */
    public static DeviceApiResponse parseDeviceResponse(String responseBody) {
        try {
            log.info("设备响应: {}", responseBody);
            
            // 尝试解析为标准的设备响应格式
            DeviceApiResponse deviceResponse = objectMapper.readValue(responseBody, DeviceApiResponse.class);
            
            // 验证和标准化响应字段
            if (deviceResponse.getResult() == null) {
                log.warn("设备响应缺少result字段，尝试从其他字段推断");
                // 根据code字段推断result
                if (deviceResponse.getCode() != null) {
                    if (deviceResponse.getCode().contains("SUS") || deviceResponse.getCode().equals("200")) {
                        deviceResponse.setResult(1);
                    } else if (deviceResponse.getCode().contains("ERR")) {
                        deviceResponse.setResult(0);
                    }
                }
            }
            
            return deviceResponse;
            
        } catch (Exception e) {
            log.error("解析设备响应失败: {}", e.getMessage());
            // 如果解析失败，尝试简单的字符串匹配
            return parseSimpleResponse(responseBody);
        }
    }
    
    /**
     * 简单解析响应（兜底方案）
     */
    private static DeviceApiResponse parseSimpleResponse(String responseBody) {
        DeviceApiResponse response = new DeviceApiResponse();
        
        // 简单的字符串匹配判断成功或失败
        if (responseBody.contains("\"success\":true") || 
            responseBody.contains("\"result\":1") ||
            responseBody.contains("SUS")) {
            response.setSuccess(true);
            response.setResult(1);
            response.setMsg("操作成功");
        } else {
            response.setSuccess(false);
            response.setResult(0);
            response.setMsg("操作失败");
        }
        
        // 尝试提取错误信息
        if (!response.isSuccess()) {
            if (responseBody.contains("\"msg\":")) {
                try {
                    int msgStart = responseBody.indexOf("\"msg\":\"") + 7;
                    int msgEnd = responseBody.indexOf("\"", msgStart);
                    if (msgEnd > msgStart) {
                        response.setMsg(responseBody.substring(msgStart, msgEnd));
                    }
                } catch (Exception e) {
                    log.warn("提取错误信息失败: {}", e.getMessage());
                }
            }
        }
        
        return response;
    }
    
    /**
     * 测试设备连接
     * 
     * @param deviceIp 设备IP
     * @param devicePort 设备端口
     * @param password 设备密码
     * @return 是否连接成功
     */
    public static boolean testDeviceConnection(String deviceIp, Integer devicePort, String password) {
        try {
            DeviceApiResponse response = getFromDevice(deviceIp, devicePort, "/system/info", password, null);
            return response.isSuccess();
        } catch (Exception e) {
            log.error("测试设备连接失败: {}", e.getMessage());
            return false;
        }
    }
} 