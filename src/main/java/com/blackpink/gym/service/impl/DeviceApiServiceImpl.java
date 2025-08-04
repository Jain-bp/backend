package com.blackpink.gym.service.impl;

import com.blackpink.gym.dto.DeviceApiResponse;
import com.blackpink.gym.entity.AccessControlDevice;
import com.blackpink.gym.mapper.AccessControlDeviceMapper;
import com.blackpink.gym.utils.DeviceApiUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 设备API服务实现类
 * 展示如何使用新的DeviceApiResponse和DeviceApiUtils
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceApiServiceImpl {
    
    private final AccessControlDeviceMapper accessControlDeviceMapper;
    
    /**
     * 测试设备连接
     * 使用新的DeviceApiUtils
     */
    public boolean testDeviceConnection(Long deviceId) {
        try {
            AccessControlDevice device = accessControlDeviceMapper.selectById(deviceId);
            if (device == null) {
                log.error("设备不存在: {}", deviceId);
                return false;
            }
            
            // 使用新的DeviceApiUtils测试连接
            DeviceApiResponse response = DeviceApiUtils.getFromDevice(
                device.getDeviceIp(), 
                device.getDevicePort(), 
                "/system/info", 
                device.getDevicePassword(), 
                null
            );
            
            if (response.isSuccess()) {
                log.info("设备连接测试成功: {}", deviceId);
                return true;
            } else {
                log.warn("设备连接测试失败: {} - {}", deviceId, response.getErrorMessage());
                return false;
            }
            
        } catch (Exception e) {
            log.error("设备连接测试异常: {}", deviceId, e);
            return false;
        }
    }
    
    /**
     * 获取设备序列号
     * 使用新的DeviceApiUtils
     */
    public String getDeviceSerialNumber(Long deviceId) {
        try {
            AccessControlDevice device = accessControlDeviceMapper.selectById(deviceId);
            if (device == null) {
                log.error("设备不存在: {}", deviceId);
                return null;
            }
            
            // 使用新的DeviceApiUtils获取序列号
            DeviceApiResponse response = DeviceApiUtils.postToDevice(
                device.getDeviceIp(), 
                device.getDevicePort(), 
                "/getDeviceKey", 
                device.getDevicePassword(), 
                null
            );
            
            if (response.isSuccess() && response.getData() != null) {
                String serialNumber = response.getDataAsString();
                if (serialNumber != null && !serialNumber.trim().isEmpty()) {
                    log.info("获取设备序列号成功: {} - {}", deviceId, serialNumber);
                    return serialNumber;
                }
            }
            
            log.warn("获取设备序列号失败: {} - {}", deviceId, response.getErrorMessage());
            return null;
            
        } catch (Exception e) {
            log.error("获取设备序列号异常: {}", deviceId, e);
            return null;
        }
    }
    
    /**
     * 设置设备配置
     * 使用新的DeviceApiUtils
     */
    public boolean setDeviceConfig(Long deviceId, Map<String, Object> config) {
        try {
            AccessControlDevice device = accessControlDeviceMapper.selectById(deviceId);
            if (device == null) {
                log.error("设备不存在: {}", deviceId);
                return false;
            }
            
            // 使用新的DeviceApiUtils设置配置
            DeviceApiResponse response = DeviceApiUtils.postToDevice(
                device.getDeviceIp(), 
                device.getDevicePort(), 
                "/system/config", 
                device.getDevicePassword(), 
                config
            );
            
            if (response.isSuccess()) {
                log.info("设备配置设置成功: {}", deviceId);
                return true;
            } else {
                log.warn("设备配置设置失败: {} - {}", deviceId, response.getErrorMessage());
                return false;
            }
            
        } catch (Exception e) {
            log.error("设备配置设置异常: {}", deviceId, e);
            return false;
        }
    }
    
    /**
     * 获取设备配置
     * 使用新的DeviceApiUtils
     */
    public Map<String, Object> getDeviceConfig(Long deviceId) {
        try {
            AccessControlDevice device = accessControlDeviceMapper.selectById(deviceId);
            if (device == null) {
                log.error("设备不存在: {}", deviceId);
                return null;
            }
            
            // 使用新的DeviceApiUtils获取配置
            DeviceApiResponse response = DeviceApiUtils.getFromDevice(
                device.getDeviceIp(), 
                device.getDevicePort(), 
                "/system/config", 
                device.getDevicePassword(), 
                null
            );
            
            if (response.isSuccess()) {
                log.info("获取设备配置成功: {}", deviceId);
                return response.getDataAsMap();
            } else {
                log.warn("获取设备配置失败: {} - {}", deviceId, response.getErrorMessage());
                return null;
            }
            
        } catch (Exception e) {
            log.error("获取设备配置异常: {}", deviceId, e);
            return null;
        }
    }
    
    /**
     * 向设备注册人员
     * 使用新的DeviceApiUtils
     */
    public boolean registerPersonToDevice(Long deviceId, Map<String, Object> personData) {
        try {
            AccessControlDevice device = accessControlDeviceMapper.selectById(deviceId);
            if (device == null) {
                log.error("设备不存在: {}", deviceId);
                return false;
            }
            
            // 使用新的DeviceApiUtils注册人员
            DeviceApiResponse response = DeviceApiUtils.postToDevice(
                device.getDeviceIp(), 
                device.getDevicePort(), 
                "/person/create", 
                device.getDevicePassword(), 
                personData
            );
            
            if (response.isSuccess()) {
                log.info("人员注册成功: {}", deviceId);
                return true;
            } else {
                log.warn("人员注册失败: {} - {}", deviceId, response.getErrorMessage());
                return false;
            }
            
        } catch (Exception e) {
            log.error("人员注册异常: {}", deviceId, e);
            return false;
        }
    }
    
    /**
     * 从设备删除人员
     * 使用新的DeviceApiUtils
     */
    public boolean deletePersonFromDevice(Long deviceId, String personId) {
        try {
            AccessControlDevice device = accessControlDeviceMapper.selectById(deviceId);
            if (device == null) {
                log.error("设备不存在: {}", deviceId);
                return false;
            }
            
            Map<String, Object> params = new HashMap<>();
            params.put("id", personId);
            
            // 使用新的DeviceApiUtils删除人员
            DeviceApiResponse response = DeviceApiUtils.postToDevice(
                device.getDeviceIp(), 
                device.getDevicePort(), 
                "/person/delete", 
                device.getDevicePassword(), 
                params
            );
            
            if (response.isSuccess()) {
                log.info("人员删除成功: {} - {}", deviceId, personId);
                return true;
            } else {
                log.warn("人员删除失败: {} - {} - {}", deviceId, personId, response.getErrorMessage());
                return false;
            }
            
        } catch (Exception e) {
            log.error("人员删除异常: {} - {}", deviceId, personId, e);
            return false;
        }
    }
    
    /**
     * 设备开门
     * 使用新的DeviceApiUtils
     */
    public boolean openDoor(Long deviceId) {
        try {
            AccessControlDevice device = accessControlDeviceMapper.selectById(deviceId);
            if (device == null) {
                log.error("设备不存在: {}", deviceId);
                return false;
            }
            
            // 使用新的DeviceApiUtils开门
            DeviceApiResponse response = DeviceApiUtils.postToDevice(
                device.getDeviceIp(), 
                device.getDevicePort(), 
                "/door/open", 
                device.getDevicePassword(), 
                null
            );
            
            if (response.isSuccess()) {
                log.info("开门指令发送成功: {}", deviceId);
                return true;
            } else {
                log.warn("开门指令发送失败: {} - {}", deviceId, response.getErrorMessage());
                return false;
            }
            
        } catch (Exception e) {
            log.error("开门指令发送异常: {}", deviceId, e);
            return false;
        }
    }
    
    /**
     * 设备重启
     * 使用新的DeviceApiUtils
     */
    public boolean rebootDevice(Long deviceId) {
        try {
            AccessControlDevice device = accessControlDeviceMapper.selectById(deviceId);
            if (device == null) {
                log.error("设备不存在: {}", deviceId);
                return false;
            }
            
            // 使用新的DeviceApiUtils重启设备
            DeviceApiResponse response = DeviceApiUtils.postToDevice(
                device.getDeviceIp(), 
                device.getDevicePort(), 
                "/device/reboot", 
                device.getDevicePassword(), 
                null
            );
            
            if (response.isSuccess()) {
                log.info("设备重启指令发送成功: {}", deviceId);
                return true;
            } else {
                log.warn("设备重启指令发送失败: {} - {}", deviceId, response.getErrorMessage());
                return false;
            }
            
        } catch (Exception e) {
            log.error("设备重启指令发送异常: {}", deviceId, e);
            return false;
        }
    }
} 