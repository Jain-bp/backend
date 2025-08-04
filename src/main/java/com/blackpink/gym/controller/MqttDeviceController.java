package com.blackpink.gym.controller;

import com.blackpink.gym.common.Result;
import com.blackpink.gym.dto.MqttMessage;
import com.blackpink.gym.entity.AccessControlDevice;
import com.blackpink.gym.service.AccessControlDeviceService;
import com.blackpink.gym.service.MqttDeviceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * MQTT设备交互控制器
 * 提供MQTT协议下的设备交互API
 */
@Slf4j
@RestController
@RequestMapping("/mqtt-device")
@RequiredArgsConstructor
public class MqttDeviceController {
    
    private final MqttDeviceService mqttDeviceService;
    private final AccessControlDeviceService accessControlDeviceService;
    
    /**
     * 通过MQTT注册人员到设备
     */
    @PostMapping("/register-person/{deviceId}")
    public Result<MqttMessage> registerPersonToDevice(
            @PathVariable Long deviceId,
            @RequestParam Long memberId,
            @RequestParam(required = false) String faceImageData,
            @RequestBody(required = false) Map<String, Object> permissions) {
        try {
            AccessControlDevice device = accessControlDeviceService.getById(deviceId);
            if (device == null) {
                return Result.error("设备不存在");
            }
            
            if (!mqttDeviceService.isMqttSupported(device)) {
                return Result.error("设备不支持MQTT协议");
            }
            
            Map<String, Object> personData = mqttDeviceService.buildPersonRegisterData(memberId, faceImageData, permissions);
            MqttMessage response = mqttDeviceService.registerPersonToDevice(device, personData);
            
            return Result.success(response);
        } catch (Exception e) {
            log.error("MQTT注册人员失败", e);
            return Result.error("MQTT注册人员失败: " + e.getMessage());
        }
    }
    

    
    /**
     * 通过MQTT从设备删除人员
     */
    @DeleteMapping("/delete-person/{deviceId}")
    public Result<MqttMessage> deletePersonFromDevice(
            @PathVariable Long deviceId,
            @RequestParam String personId) {
        try {
            AccessControlDevice device = accessControlDeviceService.getById(deviceId);
            if (device == null) {
                return Result.error("设备不存在");
            }
            
            if (!mqttDeviceService.isMqttSupported(device)) {
                return Result.error("设备不支持MQTT协议");
            }
            
            MqttMessage response = mqttDeviceService.deletePersonFromDevice(device, personId);
            return Result.success(response);
        } catch (Exception e) {
            log.error("MQTT删除人员失败", e);
            return Result.error("MQTT删除人员失败: " + e.getMessage());
        }
    }
    
    /**
     * 通过MQTT激活设备
     */
    @PostMapping("/activate/{deviceId}")
    public Result<MqttMessage> activateDevice(
            @PathVariable Long deviceId,
            @RequestParam String password) {
        try {
            AccessControlDevice device = accessControlDeviceService.getById(deviceId);
            if (device == null) {
                return Result.error("设备不存在");
            }
            
            if (!mqttDeviceService.isMqttSupported(device)) {
                return Result.error("设备不支持MQTT协议");
            }
            
            MqttMessage response = mqttDeviceService.activateDevice(device, password);
            return Result.success(response);
        } catch (Exception e) {
            log.error("MQTT激活设备失败", e);
            return Result.error("MQTT激活设备失败: " + e.getMessage());
        }
    }
    
    /**
     * 检查设备是否支持MQTT
     */
    @GetMapping("/support/{deviceId}")
    public Result<Boolean> isMqttSupported(@PathVariable Long deviceId) {
        try {
            AccessControlDevice device = accessControlDeviceService.getById(deviceId);
            if (device == null) {
                return Result.error("设备不存在");
            }
            
            boolean supported = mqttDeviceService.isMqttSupported(device);
            return Result.success(supported);
        } catch (Exception e) {
            log.error("检查MQTT支持失败", e);
            return Result.error("检查MQTT支持失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取设备MQTT配置信息
     */
    @GetMapping("/config/{deviceId}")
    public Result<Map<String, Object>> getDeviceMqttConfig(@PathVariable Long deviceId) {
        try {
            AccessControlDevice device = accessControlDeviceService.getById(deviceId);
            if (device == null) {
                return Result.error("设备不存在");
            }
            
            Map<String, Object> config = new java.util.HashMap<>();
            config.put("deviceId", device.getId());
            config.put("deviceName", device.getDeviceName());
            config.put("serialNumber", device.getSerialNumber());
            config.put("protocolType", device.getProtocolType());
            config.put("mqttServer", device.getMqttServer());
            config.put("mqttPort", device.getMqttPort());
            config.put("mqttUsername", device.getMqttUsername());
            config.put("mqttClientId", device.getMqttClientId());
            config.put("mqttSupported", mqttDeviceService.isMqttSupported(device));
            
            return Result.success(config);
        } catch (Exception e) {
            log.error("获取设备MQTT配置失败", e);
            return Result.error("获取设备MQTT配置失败: " + e.getMessage());
        }
    }
} 