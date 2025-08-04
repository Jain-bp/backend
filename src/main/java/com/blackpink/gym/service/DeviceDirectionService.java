package com.blackpink.gym.service;

import com.blackpink.gym.entity.DeviceDirectionConfig;

import java.util.List;
import java.util.Map;

/**
 * 设备方向配置服务接口
 */
public interface DeviceDirectionService {

    /**
     * 获取所有设备方向配置
     */
    List<DeviceDirectionConfig> getAllConfigs();

    /**
     * 根据设备ID获取方向配置
     */
    DeviceDirectionConfig getByDeviceId(Long deviceId);

    /**
     * 保存设备方向配置
     */
    void saveConfig(DeviceDirectionConfig config);

    /**
     * 根据设备ID删除方向配置
     */
    void deleteByDeviceId(Long deviceId);

    /**
     * 为单个设备设置回调地址
     */
    boolean setDeviceCallback(Long deviceId, String callbackUrl, String callbackType, 
                             Boolean base64Enable, Integer heartbeatInterval);

    /**
     * 按方向批量设置回调地址
     */
    Map<String, Object> batchSetCallbackByDirection(String direction, String callbackUrl, 
                                                   String callbackType, Boolean base64Enable, 
                                                   Integer heartbeatInterval);

    /**
     * 测试设备回调连通性
     */
    Map<String, Object> testDeviceCallback(Long deviceId, String callbackType);

    /**
     * 获取设备当前回调配置
     */
    Map<String, Object> getDeviceCallbackConfig(Long deviceId);

    /**
     * 获取设备统计信息
     */
    Map<String, Object> getDeviceStatistics();
} 