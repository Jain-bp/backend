package com.blackpink.gym.controller;

import com.blackpink.gym.common.Result;
import com.blackpink.gym.dto.MqttMessage;
import com.blackpink.gym.entity.AccessControlDevice;
import com.blackpink.gym.service.AccessControlDeviceService;
import com.blackpink.gym.service.MqttService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * MQTT控制器
 */
@Slf4j
@RestController
@RequestMapping("/mqtt")
@RequiredArgsConstructor
public class MqttController {
    
    private final MqttService mqttService;
    private final AccessControlDeviceService accessControlDeviceService;
    
    /**
     * 连接MQTT服务器
     */
    @PostMapping("/connect")
    public Result<String> connect() {
        try {
            mqttService.connect();
            return Result.success("MQTT连接成功");
        } catch (Exception e) {
            log.error("MQTT连接失败", e);
            return Result.error("MQTT连接失败: " + e.getMessage());
        }
    }
    
    /**
     * 断开MQTT连接
     */
    @PostMapping("/disconnect")
    public Result<String> disconnect() {
        try {
            mqttService.disconnect();
            return Result.success("MQTT断开连接成功");
        } catch (Exception e) {
            log.error("MQTT断开连接失败", e);
            return Result.error("MQTT断开连接失败: " + e.getMessage());
        }
    }
    
    /**
     * 发送设备激活请求
     */
    @PostMapping("/activate/{deviceId}")
    public Result<MqttMessage> activateDevice(@PathVariable Long deviceId, @RequestParam String password) {
        try {
            AccessControlDevice device = accessControlDeviceService.getById(deviceId);
            if (device == null) {
                return Result.error("设备不存在");
            }
            
            MqttMessage response = mqttService.sendActivationRequest(device, password);
            return Result.success(response);
        } catch (Exception e) {
            log.error("设备激活失败", e);
            return Result.error("设备激活失败: " + e.getMessage());
        }
    }
    
    /**
     * 发送人员注册请求
     */
    @PostMapping("/person/register/{deviceId}")
    public Result<MqttMessage> registerPerson(@PathVariable Long deviceId, @RequestBody Map<String, Object> personData) {
        try {
            AccessControlDevice device = accessControlDeviceService.getById(deviceId);
            if (device == null) {
                return Result.error("设备不存在");
            }
            
            MqttMessage response = mqttService.sendPersonRegisterRequest(device, personData);
            return Result.success(response);
        } catch (Exception e) {
            log.error("人员注册失败", e);
            return Result.error("人员注册失败: " + e.getMessage());
        }
    }
    
    /**
     * 发送人员更新请求
     */
    @PostMapping("/person/update/{deviceId}")
    public Result<MqttMessage> updatePerson(@PathVariable Long deviceId, @RequestBody Map<String, Object> personData) {
        try {
            AccessControlDevice device = accessControlDeviceService.getById(deviceId);
            if (device == null) {
                return Result.error("设备不存在");
            }
            
            MqttMessage response = mqttService.sendPersonUpdateRequest(device, personData);
            return Result.success(response);
        } catch (Exception e) {
            log.error("人员更新失败", e);
            return Result.error("人员更新失败: " + e.getMessage());
        }
    }
    
    /**
     * 发送人员删除请求
     */
    @DeleteMapping("/person/delete/{deviceId}/{personId}")
    public Result<MqttMessage> deletePerson(@PathVariable Long deviceId, @PathVariable String personId) {
        try {
            AccessControlDevice device = accessControlDeviceService.getById(deviceId);
            if (device == null) {
                return Result.error("设备不存在");
            }
            
            MqttMessage response = mqttService.sendPersonDeleteRequest(device, personId);
            return Result.success(response);
        } catch (Exception e) {
            log.error("人员删除失败", e);
            return Result.error("人员删除失败: " + e.getMessage());
        }
    }
    
    /**
     * 检查设备在线状态
     */
    @GetMapping("/device/online/{deviceId}")
    public Result<Boolean> isDeviceOnline(@PathVariable Long deviceId) {
        try {
            AccessControlDevice device = accessControlDeviceService.getById(deviceId);
            if (device == null) {
                return Result.error("设备不存在");
            }
            
            boolean online = mqttService.isDeviceOnline(device);
            return Result.success(online);
        } catch (Exception e) {
            log.error("检查设备在线状态失败", e);
            return Result.error("检查设备在线状态失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取所有在线设备
     */
    @GetMapping("/devices/online")
    public Result<List<AccessControlDevice>> getOnlineDevices() {
        try {
            List<AccessControlDevice> devices = accessControlDeviceService.getEnabledDevices();
            // TODO: 过滤出在线设备
            return Result.success(devices);
        } catch (Exception e) {
            log.error("获取在线设备失败", e);
            return Result.error("获取在线设备失败: " + e.getMessage());
        }
    }
    

    
    /**
     * 获取MQTT状态信息
     */
    @GetMapping("/status")
    public Result<Map<String, Object>> getMqttStatus() {
        try {
            Map<String, Object> status = new HashMap<>();
            status.put("connected", true); // TODO: 检查实际连接状态
            status.put("server", "localhost:1883"); // TODO: 从配置获取
            status.put("clientId", "blackpink-gym-server");
            status.put("onlineDevices", 0); // TODO: 获取实际在线设备数量
            
            return Result.success(status);
        } catch (Exception e) {
            log.error("获取MQTT状态失败", e);
            return Result.error("获取MQTT状态失败: " + e.getMessage());
        }
    }
} 