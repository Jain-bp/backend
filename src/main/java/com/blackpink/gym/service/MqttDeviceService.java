package com.blackpink.gym.service;

import com.blackpink.gym.dto.MqttMessage;
import com.blackpink.gym.entity.AccessControlDevice;

import java.util.Map;

/**
 * MQTT设备交互服务接口
 * 专门处理MQTT协议下的设备交互
 */
public interface MqttDeviceService {
    
    /**
     * 通过MQTT注册人员到设备
     * 
     * @param device 设备信息
     * @param personData 人员数据
     * @return 注册结果
     */
    MqttMessage registerPersonToDevice(AccessControlDevice device, Map<String, Object> personData);
    

    
    /**
     * 通过MQTT从设备删除人员
     * 
     * @param device 设备信息
     * @param personId 人员ID
     * @return 删除结果
     */
    MqttMessage deletePersonFromDevice(AccessControlDevice device, String personId);
    
    /**
     * 通过MQTT激活设备
     * 
     * @param device 设备信息
     * @param password 设备密码
     * @return 激活结果
     */
    MqttMessage activateDevice(AccessControlDevice device, String password);
    
    /**
     * 检查设备是否支持MQTT协议
     * 
     * @param device 设备信息
     * @return 是否支持MQTT
     */
    boolean isMqttSupported(AccessControlDevice device);
    
    /**
     * 构建人员注册数据
     * 
     * @param memberId 会员ID
     * @param faceImageData 人脸图片数据
     * @param permissions 权限设置
     * @return 人员数据
     */
    Map<String, Object> buildPersonRegisterData(Long memberId, String faceImageData, Map<String, Object> permissions);
    

} 