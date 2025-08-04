package com.blackpink.gym.controller;

import com.blackpink.gym.common.Result;
import com.blackpink.gym.entity.AccessControlDevice;
import com.blackpink.gym.service.AccessControlDeviceService;
import com.blackpink.gym.annotation.RequirePermission;
// import io.swagger.v3.oas.annotations.Operation;
// import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 闸机设备管理控制器
 */
// @Tag(name = "闸机设备管理", description = "闸机设备管理相关接口")
@Slf4j
@RestController
@RequestMapping("/access-control-device")
@RequiredArgsConstructor
public class AccessControlDeviceController {

    private final AccessControlDeviceService accessControlDeviceService;

    // @Operation(summary = "获取设备列表")
    @GetMapping("/list")
    @RequirePermission("device:view")
    public Result<List<AccessControlDevice>> getDeviceList(
            @RequestParam(required = false) String deviceName,
            @RequestParam(required = false) String deviceIp,
            @RequestParam(required = false) Integer status) {
        List<AccessControlDevice> devices = accessControlDeviceService.getDeviceList(deviceName, deviceIp, status);
        return Result.success(devices);
    }

    // @Operation(summary = "获取启用的设备列表")
    @GetMapping("/enabled")
    @RequirePermission("device:view")
    public Result<List<AccessControlDevice>> getEnabledDevices() {
        List<AccessControlDevice> devices = accessControlDeviceService.getEnabledDevices();
        return Result.success(devices);
    }

    // @Operation(summary = "添加设备")
    @PostMapping("/add")
    @RequirePermission("device:add")
    public Result<Void> addDevice(@RequestBody AccessControlDevice device) {
        boolean success = accessControlDeviceService.save(device);
        return success ? Result.success() : Result.error("设备添加失败");
    }

    // @Operation(summary = "更新设备")
    @PutMapping("/update")
    @RequirePermission("device:edit")
    public Result<Void> updateDevice(@RequestBody AccessControlDevice device) {
        boolean success = accessControlDeviceService.updateById(device);
        return success ? Result.success() : Result.error("设备更新失败");
    }

    // @Operation(summary = "删除设备")
    @DeleteMapping("/{id}")
    @RequirePermission("device:delete")
    public Result<Void> deleteDevice(@PathVariable Long id) {
        boolean success = accessControlDeviceService.removeById(id);
        return success ? Result.success() : Result.error("设备删除失败");
    }

    // @Operation(summary = "测试设备连接")
    @PostMapping("/testConnection/{id}")
    @RequirePermission("device:test")
    public Result<Boolean> testDeviceConnection(@PathVariable Long id) {
        boolean connected = accessControlDeviceService.testDeviceConnection(id);
        return Result.success(connected);
    }

    // @Operation(summary = "同步会员到所有设备")
    @PostMapping("/sync-member/{memberId}")
    @RequirePermission("device:sync")
    public Result<Void> syncMemberToAllDevices(@PathVariable Long memberId, @RequestParam String faceBase64) {
        boolean success = accessControlDeviceService.syncMemberToAllDevices(memberId, faceBase64);
        return success ? Result.success() : Result.error("会员同步失败");
    }

    // @Operation(summary = "从所有设备删除会员")
    @PostMapping("/delete-member/{memberId}")
    @RequirePermission("device:sync")
    public Result<Void> deleteMemberFromAllDevices(@PathVariable Long memberId) {
        boolean success = accessControlDeviceService.deleteMemberFromAllDevices(memberId);
        return success ? Result.success() : Result.error("会员删除失败");
    }

    // @Operation(summary = "设备心跳")
    @PostMapping("/heartbeat/{id}")
    public Result<Boolean> deviceHeartbeat(@PathVariable Long id) {
        boolean success = accessControlDeviceService.deviceHeartbeat(id);
        return Result.success(success);
    }

    // @Operation(summary = "远程开门")
    @PostMapping("/open-door/{id}")
    @RequirePermission("device:control")
    public Result<Void> openDoor(@PathVariable Long id, 
                                 @RequestParam(defaultValue = "1") Integer type,
                                 @RequestParam(defaultValue = "") String content) {
        boolean success = accessControlDeviceService.openDoor(id, type, content);
        return success ? Result.success() : Result.error("开门指令发送失败");
    }





    // @Operation(summary = "获取设备序列号")
    @PostMapping("/get-serial/{id}")
    @RequirePermission("device:view")
    public Result<String> getDeviceSerial(@PathVariable Long id) {
        String serialNumber = accessControlDeviceService.getDeviceSerialNumber(id);
        return serialNumber != null ? Result.success(serialNumber) : Result.error("获取序列号失败");
    }

    // @Operation(summary = "获取设备序列号 - 根据IP端口密码")
    @PostMapping("/get-serial-by-ip")
    @RequirePermission("device:view")
    public Result<String> getDeviceSerialByIp(@RequestParam String deviceIp,
                                              @RequestParam Integer devicePort,
                                              @RequestParam String devicePassword) {
        String serialNumber = accessControlDeviceService.getDeviceSerialNumberByIp(deviceIp, devicePort, devicePassword);
        return serialNumber != null ? Result.success(serialNumber) : Result.error("获取序列号失败");
    }

    // @Operation(summary = "获取设备配置")
    @PostMapping("/get-config")
    @RequirePermission("device:view")
    public Result<Map<String, Object>> getDeviceConfig(@RequestParam String deviceIp,
                                                       @RequestParam Integer devicePort,
                                                       @RequestParam String devicePassword) {
        try {
            // 直接调用设备API获取配置
            String url = String.format("http://%s:%d/device/config?pass=%s", deviceIp, devicePort,devicePassword);
            
            // 使用RestTemplate调用设备API
            RestTemplate restTemplate = new RestTemplate();
            


            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                String responseBody = response.getBody();
                
                // 解析设备响应，检查是否包含错误信息
                if (responseBody != null && responseBody.contains("\"success\":false")) {
                    // 尝试解析错误信息
                    try {
                        ObjectMapper objectMapper = new ObjectMapper();
                        JsonNode jsonNode = objectMapper.readTree(responseBody);
                        String errorMsg = jsonNode.has("msg") ? jsonNode.get("msg").asText() : "设备返回错误";
                        String errorCode = jsonNode.has("code") ? jsonNode.get("code").asText() : "UNKNOWN";
                        return Result.error("设备操作失败 [" + errorCode + "]: " + errorMsg);
                    } catch (Exception parseEx) {
                        // 如果解析失败，返回原始错误信息
                        return Result.error("设备操作失败: " + responseBody);
                    }
                }
                
                // 成功响应，解析并返回配置数据
                try {
                    ObjectMapper objectMapper = new ObjectMapper();
                    JsonNode jsonNode = objectMapper.readTree(responseBody);
                    
                    // 检查是否有data字段，通常设备配置在data字段中
                    if (jsonNode.has("data")) {
                        JsonNode dataNode = jsonNode.get("data");
                        Map<String, Object> configData = objectMapper.convertValue(dataNode, Map.class);
                        return Result.success(configData);
                    } else {
                        // 如果没有data字段，尝试解析整个响应
                        Map<String, Object> responseData = objectMapper.readValue(responseBody, Map.class);
                        return Result.success(responseData);
                    }
                } catch (Exception parseEx) {
                    // 如果解析失败，返回原始响应
                    Map<String, Object> result = new HashMap<>();
                    result.put("rawResponse", responseBody);
                    return Result.success(result);
                }
            } else {
                return Result.error("获取设备配置失败");
            }
        } catch (Exception e) {
            return Result.error("获取设备配置失败: " + e.getMessage());
        }
    }

    // @Operation(summary = "保存设备配置")
    @PostMapping("/save-config")
    @RequirePermission("device:edit")
    public Result<Map<String, Object>> saveDeviceConfig(@RequestParam String deviceIp,
                                                        @RequestParam Integer devicePort,
                                                        @RequestParam String devicePassword,
                                                        @RequestBody Map<String, Object> config) {
        try {
            // 直接调用设备API保存配置
            String url = String.format("http://%s:%d/setConfig", deviceIp, devicePort);
            
            // 使用RestTemplate调用设备API
            RestTemplate restTemplate = new RestTemplate();
            
            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            
            // 构建form-data请求体
            MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
            formData.add("pass", devicePassword);
            
            // 将配置转换为JSON字符串
            ObjectMapper objectMapper = new ObjectMapper();
            String configJson = objectMapper.writeValueAsString(config);
            formData.add("config", configJson);
            
            HttpEntity<MultiValueMap<String, String>> requestEntity = new HttpEntity<>(formData, headers);
            
            ResponseEntity<String> response = restTemplate.postForEntity(url, requestEntity, String.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                // 简单解析响应，返回原始数据
                Map<String, Object> result = new HashMap<>();
                result.put("rawResponse", response.getBody());
                return Result.success(result);
            } else {
                return Result.error("保存设备配置失败");
            }
        } catch (Exception e) {
            return Result.error("保存设备配置失败: " + e.getMessage());
        }
    }

    // @Operation(summary = "重置设备配置为默认值")
    @PostMapping("/reset-config")
    @RequirePermission("device:edit")
    public Result<Map<String, Object>> resetDeviceConfig(@RequestParam String deviceIp,
                                                         @RequestParam Integer devicePort,
                                                         @RequestParam String devicePassword) {
        try {
            // 直接调用设备API重置配置
            String url = String.format("http://%s:%d/setConfig", deviceIp, devicePort);
            
            // 使用RestTemplate调用设备API
            RestTemplate restTemplate = new RestTemplate();
            
            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            
            // 构建form-data请求体，传入空配置对象将恢复默认值
            MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
            formData.add("pass", devicePassword);
            formData.add("config", "{}"); // 空配置对象表示恢复默认值
            
            HttpEntity<MultiValueMap<String, String>> requestEntity = new HttpEntity<>(formData, headers);
            
            ResponseEntity<String> response = restTemplate.postForEntity(url, requestEntity, String.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                // 简单解析响应，返回原始数据
                Map<String, Object> result = new HashMap<>();
                result.put("rawResponse", response.getBody());
                return Result.success(result);
            } else {
                return Result.error("重置设备配置失败");
            }
        } catch (Exception e) {
            return Result.error("重置设备配置失败: " + e.getMessage());
        }
    }

} 