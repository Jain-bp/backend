package com.blackpink.gym.service;

import com.blackpink.gym.dto.DeviceIdentifyCallbackRequest;

/**
 * 设备识别服务接口
 */
public interface DeviceIdentifyService {
    
    /**
     * 处理设备识别回调
     * @param request 回调请求数据
     */
    void processIdentifyCallback(DeviceIdentifyCallbackRequest request);
    
    /**
     * 设置设备识别回调地址
     * @param deviceIp 设备IP
     * @param devicePort 设备端口
     * @param devicePassword 设备密码
     * @param callbackUrl 回调地址
     * @return 设置结果
     */
    boolean setDeviceCallbackUrl(String deviceIp, Integer devicePort, String devicePassword, String callbackUrl);
} 