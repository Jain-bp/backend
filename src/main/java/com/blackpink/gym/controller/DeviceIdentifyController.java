package com.blackpink.gym.controller;

import com.blackpink.gym.dto.DeviceIdentifyCallbackRequest;
import com.blackpink.gym.service.DeviceIdentifyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 设备识别回调控制器
 */
@RestController
@RequestMapping("/device-identify")
@RequiredArgsConstructor
@Slf4j
public class DeviceIdentifyController {
    
    private final DeviceIdentifyService deviceIdentifyService;
    
    /**
     * 设备识别回调接口
     * 接收设备发送的识别数据，进行会员计时计费处理
     */
    @PostMapping("/callback")
    public Map<String, Object> identifyCallback(@RequestBody DeviceIdentifyCallbackRequest request) {
        log.info("收到设备识别回调: deviceKey={}, personId={}, type={}, time={}", 
                request.getDeviceKey(), request.getPersonId(), request.getType(), request.getTime());
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 处理识别回调
            deviceIdentifyService.processIdentifyCallback(request);
            
            // 返回成功响应，设备要求的格式
            response.put("result", 1);
            response.put("success", true);
            response.put("message", "处理成功");
            
        } catch (Exception e) {
            log.error("处理设备识别回调失败", e);
            response.put("result", 0);
            response.put("success", false);
            response.put("message", "处理失败: " + e.getMessage());
        }
        
        return response;
    }
    
    /**
     * 设置设备识别回调地址
     */
    @PostMapping("/set-callback-url")
    public Map<String, Object> setCallbackUrl(@RequestParam String deviceIp,
                                              @RequestParam Integer devicePort,
                                              @RequestParam String devicePassword,
                                              @RequestParam String callbackUrl) {
        log.info("设置设备回调地址: {}:{} -> {}", deviceIp, devicePort, callbackUrl);
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean success = deviceIdentifyService.setDeviceCallbackUrl(deviceIp, devicePort, devicePassword, callbackUrl);
            if (success) {
                response.put("result", 1);
                response.put("success", true);
                response.put("message", "设置回调地址成功");
            } else {
                response.put("result", 0);
                response.put("success", false);
                response.put("message", "设置回调地址失败");
            }
        } catch (Exception e) {
            log.error("设置设备回调地址失败", e);
            response.put("result", 0);
            response.put("success", false);
            response.put("message", "设置失败: " + e.getMessage());
        }
        
        return response;
    }
} 