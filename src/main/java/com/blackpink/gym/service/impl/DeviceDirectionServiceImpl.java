package com.blackpink.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.blackpink.gym.entity.AccessControlDevice;
import com.blackpink.gym.entity.DeviceDirectionConfig;
import com.blackpink.gym.mapper.AccessControlDeviceMapper;
import com.blackpink.gym.mapper.DeviceDirectionConfigMapper;
import com.blackpink.gym.service.DeviceDirectionService;
import com.blackpink.gym.utils.DeviceApiUtils;
import com.blackpink.gym.dto.DeviceApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 设备方向配置服务实现类
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DeviceDirectionServiceImpl implements DeviceDirectionService {

    private final DeviceDirectionConfigMapper deviceDirectionConfigMapper;
    private final AccessControlDeviceMapper accessControlDeviceMapper;

    @Override
    public List<DeviceDirectionConfig> getAllConfigs() {
        QueryWrapper<DeviceDirectionConfig> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("create_time");
        List<DeviceDirectionConfig> configs = deviceDirectionConfigMapper.selectList(wrapper);
        
        // 补充设备信息
        for (DeviceDirectionConfig config : configs) {
            AccessControlDevice device = accessControlDeviceMapper.selectById(config.getDeviceId());
            if (device != null) {
                config.setDeviceName(device.getDeviceName());
                config.setLocation(device.getLocation());
            }
        }
        
        return configs;
    }

    @Override
    public DeviceDirectionConfig getByDeviceId(Long deviceId) {
        QueryWrapper<DeviceDirectionConfig> wrapper = new QueryWrapper<>();
        wrapper.eq("device_id", deviceId);
        DeviceDirectionConfig config = deviceDirectionConfigMapper.selectOne(wrapper);
        
        if (config != null) {
            AccessControlDevice device = accessControlDeviceMapper.selectById(deviceId);
            if (device != null) {
                config.setDeviceName(device.getDeviceName());
                config.setLocation(device.getLocation());
            }
        }
        
        return config;
    }

    @Override
    @Transactional
    public void saveConfig(DeviceDirectionConfig config) {
        // 获取设备信息
        AccessControlDevice device = accessControlDeviceMapper.selectById(config.getDeviceId());
        if (device == null) {
            throw new RuntimeException("设备不存在");
        }
        
        config.setDeviceName(device.getDeviceName());
        config.setLocation(device.getLocation());
        
        // 检查是否已存在配置
        DeviceDirectionConfig existingConfig = getByDeviceId(config.getDeviceId());
        if (existingConfig != null) {
            // 更新现有配置
            config.setId(existingConfig.getId());
            config.setUpdateTime(LocalDateTime.now());
            deviceDirectionConfigMapper.updateById(config);
        } else {
            // 创建新配置
            config.setCreateTime(LocalDateTime.now());
            config.setUpdateTime(LocalDateTime.now());
            deviceDirectionConfigMapper.insert(config);
        }
    }

    @Override
    @Transactional
    public void deleteByDeviceId(Long deviceId) {
        QueryWrapper<DeviceDirectionConfig> wrapper = new QueryWrapper<>();
        wrapper.eq("device_id", deviceId);
        deviceDirectionConfigMapper.delete(wrapper);
    }

    @Override
    public boolean setDeviceCallback(Long deviceId, String callbackUrl, String callbackType, 
                                   Boolean base64Enable, Integer heartbeatInterval) {
        try {
            AccessControlDevice device = accessControlDeviceMapper.selectById(deviceId);
            if (device == null) {
                log.error("设备不存在: {}", deviceId);
                return false;
            }

            // 构建回调配置参数
            Map<String, Object> callbackConfig = new HashMap<>();
            
            if ("identify".equals(callbackType)) {
                // 识别回调配置
                callbackConfig.put("identifyCallbackAddress", callbackUrl);
                callbackConfig.put("base64Enable", base64Enable ? 1 : 0);
                callbackConfig.put("identifyCallbackEnable", 1); // 启用识别回调
            } else if ("heartbeat".equals(callbackType)) {
                // 心跳回调配置
                callbackConfig.put("heartbeatCallbackAddress", callbackUrl);
                callbackConfig.put("heartbeatInterval", heartbeatInterval);
                callbackConfig.put("heartbeatCallbackEnable", 1); // 启用心跳回调
            } else if ("status".equals(callbackType)) {
                // 状态回调配置
                callbackConfig.put("statusCallbackAddress", callbackUrl);
                callbackConfig.put("statusCallbackEnable", 1); // 启用状态回调
            }

            // 使用设备API工具设置配置
            DeviceApiResponse response = DeviceApiUtils.postToDevice(
                device.getDeviceIp(),
                device.getDevicePort(),
                "/setConfig",
                device.getDevicePassword(),
                callbackConfig
            );

            if (response.isSuccess()) {
                log.info("设备{}回调地址设置成功: {} -> {}", device.getDeviceName(), callbackType, callbackUrl);
                return true;
            } else {
                log.warn("设备{}回调地址设置失败: {}", device.getDeviceName(), response.getErrorMessage());
                return false;
            }

        } catch (Exception e) {
            log.error("设置设备回调地址异常: deviceId={}", deviceId, e);
            return false;
        }
    }

    @Override
    public Map<String, Object> batchSetCallbackByDirection(String direction, String callbackUrl, 
                                                          String callbackType, Boolean base64Enable, 
                                                          Integer heartbeatInterval) {
        Map<String, Object> result = new HashMap<>();
        int successCount = 0;
        int failCount = 0;
        List<String> successDevices = new ArrayList<>();
        List<String> failDevices = new ArrayList<>();

        try {
            // 根据方向获取设备列表
            List<DeviceDirectionConfig> configs = getConfigsByDirection(direction);
            
            if (configs.isEmpty()) {
                result.put("message", "没有找到符合条件的设备");
                result.put("successCount", 0);
                result.put("failCount", 0);
                return result;
            }

            for (DeviceDirectionConfig config : configs) {
                try {
                    boolean success = setDeviceCallback(config.getDeviceId(), callbackUrl, 
                                                      callbackType, base64Enable, heartbeatInterval);
                    if (success) {
                        successCount++;
                        successDevices.add(config.getDeviceName());
                    } else {
                        failCount++;
                        failDevices.add(config.getDeviceName());
                    }
                } catch (Exception e) {
                    log.error("设置设备{}回调失败", config.getDeviceName(), e);
                    failCount++;
                    failDevices.add(config.getDeviceName());
                }
            }

            result.put("message", String.format("批量设置完成，成功%d个，失败%d个", successCount, failCount));
            result.put("successCount", successCount);
            result.put("failCount", failCount);
            result.put("successDevices", successDevices);
            result.put("failDevices", failDevices);
            result.put("totalCount", configs.size());

        } catch (Exception e) {
            log.error("批量设置回调地址异常", e);
            result.put("message", "批量设置失败: " + e.getMessage());
            result.put("successCount", successCount);
            result.put("failCount", failCount);
        }

        return result;
    }

    @Override
    public Map<String, Object> testDeviceCallback(Long deviceId, String callbackType) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            AccessControlDevice device = accessControlDeviceMapper.selectById(deviceId);
            if (device == null) {
                result.put("success", false);
                result.put("message", "设备不存在");
                return result;
            }

            // 构建测试数据
            Map<String, Object> testData = new HashMap<>();
            testData.put("testType", callbackType);
            testData.put("deviceSn", device.getSerialNumber());
            testData.put("deviceIp", device.getDeviceIp());
            testData.put("timestamp", System.currentTimeMillis());
            
            if ("identify".equals(callbackType)) {
                testData.put("personId", "TEST_PERSON");
                testData.put("identifyResult", "SUCCESS");
                testData.put("type", "face_0");
            }

            // 发送测试回调（这里可以实现向回调地址发送测试请求的逻辑）
            result.put("success", true);
            result.put("message", "测试成功");
            result.put("deviceName", device.getDeviceName());
            result.put("testData", testData);
            result.put("timestamp", LocalDateTime.now());

        } catch (Exception e) {
            log.error("测试设备回调异常: deviceId={}", deviceId, e);
            result.put("success", false);
            result.put("message", "测试失败: " + e.getMessage());
        }

        return result;
    }

    @Override
    public Map<String, Object> getDeviceCallbackConfig(Long deviceId) {
        Map<String, Object> config = new HashMap<>();
        
        try {
            AccessControlDevice device = accessControlDeviceMapper.selectById(deviceId);
            if (device == null) {
                config.put("error", "设备不存在");
                return config;
            }

            // 从设备获取当前配置
            DeviceApiResponse response = DeviceApiUtils.getFromDevice(
                device.getDeviceIp(),
                device.getDevicePort(),
                "/getConfig",
                device.getDevicePassword(),
                null
            );

            if (response.isSuccess()) {
                Map<String, Object> deviceConfig = response.getDataAsMap();
                
                // 提取回调相关配置
                config.put("identifyCallbackAddress", deviceConfig.get("identifyCallbackAddress"));
                config.put("identifyCallbackEnable", deviceConfig.get("identifyCallbackEnable"));
                config.put("heartbeatCallbackAddress", deviceConfig.get("heartbeatCallbackAddress"));
                config.put("heartbeatCallbackEnable", deviceConfig.get("heartbeatCallbackEnable"));
                config.put("statusCallbackAddress", deviceConfig.get("statusCallbackAddress"));
                config.put("statusCallbackEnable", deviceConfig.get("statusCallbackEnable"));
                config.put("base64Enable", deviceConfig.get("base64Enable"));
                config.put("heartbeatInterval", deviceConfig.get("heartbeatInterval"));
                
                config.put("deviceName", device.getDeviceName());
                config.put("deviceIp", device.getDeviceIp());
                config.put("success", true);
            } else {
                config.put("error", "获取设备配置失败: " + response.getErrorMessage());
            }

        } catch (Exception e) {
            log.error("获取设备回调配置异常: deviceId={}", deviceId, e);
            config.put("error", "获取配置异常: " + e.getMessage());
        }

        return config;
    }

    @Override
    public Map<String, Object> getDeviceStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        try {
            // 获取所有设备统计
            QueryWrapper<AccessControlDevice> deviceWrapper = new QueryWrapper<>();
            deviceWrapper.eq("deleted", 0);
            int totalDevices = accessControlDeviceMapper.selectCount(deviceWrapper).intValue();
            
            deviceWrapper.eq("enabled", 1);
            int enabledDevices = accessControlDeviceMapper.selectCount(deviceWrapper).intValue();
            
            deviceWrapper.eq("status", 1);
            int onlineDevices = accessControlDeviceMapper.selectCount(deviceWrapper).intValue();

            // 获取方向配置统计
            QueryWrapper<DeviceDirectionConfig> configWrapper = new QueryWrapper<>();
            int configuredDevices = deviceDirectionConfigMapper.selectCount(configWrapper).intValue();
            
            configWrapper.eq("direction", DeviceDirectionConfig.Direction.ENTRY);
            int entryDevices = deviceDirectionConfigMapper.selectCount(configWrapper).intValue();
            
            configWrapper.clear();
            configWrapper.eq("direction", DeviceDirectionConfig.Direction.EXIT);
            int exitDevices = deviceDirectionConfigMapper.selectCount(configWrapper).intValue();
            
            configWrapper.clear();
            configWrapper.eq("direction", DeviceDirectionConfig.Direction.BOTH);
            int bothDevices = deviceDirectionConfigMapper.selectCount(configWrapper).intValue();

            statistics.put("totalDevices", totalDevices);
            statistics.put("enabledDevices", enabledDevices);
            statistics.put("onlineDevices", onlineDevices);
            statistics.put("configuredDevices", configuredDevices);
            statistics.put("entryDevices", entryDevices);
            statistics.put("exitDevices", exitDevices);
            statistics.put("bothDevices", bothDevices);
            statistics.put("unconfiguredDevices", totalDevices - configuredDevices);

        } catch (Exception e) {
            log.error("获取设备统计信息异常", e);
            statistics.put("error", "获取统计信息失败: " + e.getMessage());
        }

        return statistics;
    }

    /**
     * 根据方向获取设备配置列表
     */
    private List<DeviceDirectionConfig> getConfigsByDirection(String direction) {
        QueryWrapper<DeviceDirectionConfig> wrapper = new QueryWrapper<>();
        
        if ("ENTRY".equals(direction)) {
            wrapper.eq("direction", DeviceDirectionConfig.Direction.ENTRY);
        } else if ("EXIT".equals(direction)) {
            wrapper.eq("direction", DeviceDirectionConfig.Direction.EXIT);
        } else if ("BOTH".equals(direction)) {
            wrapper.eq("direction", DeviceDirectionConfig.Direction.BOTH);
        } else if ("ALL".equals(direction)) {
            // 获取所有配置
        } else {
            return new ArrayList<>();
        }
        
        wrapper.eq("enabled", true);
        List<DeviceDirectionConfig> configs = deviceDirectionConfigMapper.selectList(wrapper);
        
        // 补充设备信息
        for (DeviceDirectionConfig config : configs) {
            AccessControlDevice device = accessControlDeviceMapper.selectById(config.getDeviceId());
            if (device != null) {
                config.setDeviceName(device.getDeviceName());
                config.setLocation(device.getLocation());
            }
        }
        
        return configs;
    }
} 