package com.blackpink.gym.service;

import com.blackpink.gym.dto.DeviceOnlineRequest;
import com.blackpink.gym.dto.DeviceOnlineResponse;
import com.blackpink.gym.dto.MqttMessage;
import com.blackpink.gym.entity.AccessControlDevice;

/**
 * 设备上线服务接口
 */
public interface DeviceOnlineService {
    
    /**
     * 处理设备上线请求
     * 
     * @param device 设备信息
     * @param request 上线请求
     * @param messageId 消息ID
     * @return 上线回复消息
     */
    MqttMessage handleDeviceOnline(AccessControlDevice device, DeviceOnlineRequest request, String messageId);
    
    /**
     * 记录设备上线信息
     * 
     * @param device 设备信息
     * @param request 上线请求
     */
    void recordDeviceOnline(AccessControlDevice device, DeviceOnlineRequest request);
    
    /**
     * 更新设备心跳时间
     * 
     * @param deviceSn 设备序列号
     */
    void updateDeviceHeartbeat(String deviceSn);
} 