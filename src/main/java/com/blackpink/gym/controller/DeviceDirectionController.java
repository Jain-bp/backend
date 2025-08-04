package com.blackpink.gym.controller;

import com.blackpink.gym.common.Result;
import com.blackpink.gym.entity.DeviceDirectionConfig;
import com.blackpink.gym.entity.AccessControlDevice;
import com.blackpink.gym.service.DeviceDirectionService;
import com.blackpink.gym.service.AccessControlDeviceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 设备方向配置控制器
 */
@RestController
@RequestMapping("/device-direction")
@RequiredArgsConstructor
@Slf4j
public class DeviceDirectionController {

    private final DeviceDirectionService deviceDirectionService;
    private final AccessControlDeviceService accessControlDeviceService;

    /**
     * 获取所有设备方向配置
     */
    @GetMapping("/list")
    public Result<List<DeviceDirectionConfig>> getDeviceDirectionList() {
        try {
            List<DeviceDirectionConfig> configs = deviceDirectionService.getAllConfigs();
            return Result.success(configs);
        } catch (Exception e) {
            log.error("获取设备方向配置失败", e);
            return Result.error("获取设备方向配置失败: " + e.getMessage());
        }
    }

    /**
     * 获取设备方向配置详情
     */
    @GetMapping("/{deviceId}")
    public Result<DeviceDirectionConfig> getDeviceDirection(@PathVariable Long deviceId) {
        try {
            DeviceDirectionConfig config = deviceDirectionService.getByDeviceId(deviceId);
            return Result.success(config);
        } catch (Exception e) {
            log.error("获取设备方向配置失败", e);
            return Result.error("获取设备方向配置失败: " + e.getMessage());
        }
    }

    /**
     * 保存设备方向配置
     */
    @PostMapping("/save")
    public Result<?> saveDeviceDirection(@RequestBody DeviceDirectionConfig config) {
        try {
            deviceDirectionService.saveConfig(config);
            return Result.success("保存成功");
        } catch (Exception e) {
            log.error("保存设备方向配置失败", e);
            return Result.error("保存失败: " + e.getMessage());
        }
    }

    /**
     * 删除设备方向配置
     */
    @DeleteMapping("/{deviceId}")
    public Result<?> deleteDeviceDirection(@PathVariable Long deviceId) {
        try {
            deviceDirectionService.deleteByDeviceId(deviceId);
            return Result.success("删除成功");
        } catch (Exception e) {
            log.error("删除设备方向配置失败", e);
            return Result.error("删除失败: " + e.getMessage());
        }
    }

    /**
     * 为单个设备设置回调地址
     */
    @PostMapping("/set-callback")
    public Result<?> setDeviceCallback(@RequestBody Map<String, Object> request) {
        try {
            Long deviceId = Long.valueOf(request.get("deviceId").toString());
            String callbackUrl = (String) request.get("callbackUrl");
            String callbackType = (String) request.get("callbackType"); // identify, heartbeat, status
            Boolean base64Enable = (Boolean) request.getOrDefault("base64Enable", false);
            Integer heartbeatInterval = (Integer) request.getOrDefault("heartbeatInterval", 60);

            boolean success = deviceDirectionService.setDeviceCallback(
                deviceId, callbackUrl, callbackType, base64Enable, heartbeatInterval);
            
            if (success) {
                return Result.success("回调地址设置成功");
            } else {
                return Result.error("回调地址设置失败");
            }
        } catch (Exception e) {
            log.error("设置设备回调地址失败", e);
            return Result.error("设置失败: " + e.getMessage());
        }
    }

    /**
     * 按方向批量设置回调地址
     */
    @PostMapping("/batch-set-callback")
    public Result<?> batchSetCallback(@RequestBody Map<String, Object> request) {
        try {
            String direction = (String) request.get("direction"); // ENTRY, EXIT, BOTH
            String callbackUrl = (String) request.get("callbackUrl");
            String callbackType = (String) request.get("callbackType");
            Boolean base64Enable = (Boolean) request.getOrDefault("base64Enable", false);
            Integer heartbeatInterval = (Integer) request.getOrDefault("heartbeatInterval", 60);

            Map<String, Object> result = deviceDirectionService.batchSetCallbackByDirection(
                direction, callbackUrl, callbackType, base64Enable, heartbeatInterval);
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("批量设置回调地址失败", e);
            return Result.error("批量设置失败: " + e.getMessage());
        }
    }

    /**
     * 测试设备回调连通性
     */
    @PostMapping("/test-callback")
    public Result<?> testCallback(@RequestBody Map<String, Object> request) {
        try {
            Long deviceId = Long.valueOf(request.get("deviceId").toString());
            String callbackType = (String) request.get("callbackType");

            Map<String, Object> result = deviceDirectionService.testDeviceCallback(deviceId, callbackType);
            return Result.success(result);
        } catch (Exception e) {
            log.error("测试设备回调失败", e);
            return Result.error("测试失败: " + e.getMessage());
        }
    }

    /**
     * 查询设备当前回调配置
     */
    @GetMapping("/callback-config/{deviceId}")
    public Result<?> getCallbackConfig(@PathVariable Long deviceId) {
        try {
            Map<String, Object> config = deviceDirectionService.getDeviceCallbackConfig(deviceId);
            return Result.success(config);
        } catch (Exception e) {
            log.error("查询设备回调配置失败", e);
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 获取设备统计信息
     */
    @GetMapping("/statistics")
    public Result<?> getDeviceStatistics() {
        try {
            Map<String, Object> statistics = deviceDirectionService.getDeviceStatistics();
            return Result.success(statistics);
        } catch (Exception e) {
            log.error("获取设备统计信息失败", e);
            return Result.error("获取统计信息失败: " + e.getMessage());
        }
    }

    /**
     * 获取可用设备列表（用于配置选择）
     */
    @GetMapping("/available-devices")
    public Result<List<AccessControlDevice>> getAvailableDevices() {
        try {
            List<AccessControlDevice> devices = accessControlDeviceService.getDeviceList(null, null, 1);
            return Result.success(devices);
        } catch (Exception e) {
            log.error("获取可用设备列表失败", e);
            return Result.error("获取设备列表失败: " + e.getMessage());
        }
    }
} 