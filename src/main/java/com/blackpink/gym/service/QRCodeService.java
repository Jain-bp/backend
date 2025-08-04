package com.blackpink.gym.service;

import java.util.Map;

/**
 * 二维码服务接口
 */
public interface QRCodeService {
    
    /**
     * 生成设备进出二维码
     */
    Map<String, Object> generateDeviceAccessQR(String deviceKey, String deviceName);
    
    /**
     * 获取设备二维码信息
     */
    Map<String, Object> getDeviceQRInfo(String deviceKey);
    
    /**
     * 刷新设备二维码
     */
    Map<String, Object> refreshDeviceQR(String deviceKey);
} 