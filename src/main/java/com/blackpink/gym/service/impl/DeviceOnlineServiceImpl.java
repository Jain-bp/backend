package com.blackpink.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.blackpink.gym.dto.DeviceOnlineRequest;
import com.blackpink.gym.dto.DeviceOnlineResponse;
import com.blackpink.gym.dto.MqttMessage;
import com.blackpink.gym.entity.AccessControlDevice;
import com.blackpink.gym.entity.DeviceOnlineRecord;
import com.blackpink.gym.mapper.DeviceOnlineRecordMapper;
import com.blackpink.gym.service.AccessControlDeviceService;
import com.blackpink.gym.service.DeviceOnlineService;
import com.blackpink.gym.factory.MqttMessageFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 设备上线服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceOnlineServiceImpl implements DeviceOnlineService {
    
    private final DeviceOnlineRecordMapper deviceOnlineRecordMapper;
    private final AccessControlDeviceService accessControlDeviceService;
    private final ObjectMapper objectMapper;
    private final MqttMessageFactory mqttMessageFactory;
    
    @Override
    @Transactional
    public MqttMessage handleDeviceOnline(AccessControlDevice device, DeviceOnlineRequest request, String messageId) {
        try {
            log.info("处理设备上线请求: 设备={}, IP={}, 型号={}", 
                request.getDeviceNo(), request.getDeviceIP(), request.getDeviceModel());
            
            // 1. 记录设备上线信息
            recordDeviceOnline(device, request);
            
            // 2. 更新设备心跳时间和状态
            updateDeviceHeartbeat(request.getDeviceNo());
            
            // 3. 更新设备IP地址（如果有变化）
            if (device != null && !request.getDeviceIP().equals(device.getDeviceIp())) {
                LambdaUpdateWrapper<AccessControlDevice> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.eq(AccessControlDevice::getSerialNumber, request.getDeviceNo())
                           .set(AccessControlDevice::getDeviceIp, request.getDeviceIP())
                           .set(AccessControlDevice::getUpdateTime, LocalDateTime.now());
                accessControlDeviceService.update(updateWrapper);
                log.info("设备IP地址已更新: {} -> {}", device.getDeviceIp(), request.getDeviceIP());
            }
            
            // 4. 创建标准设备回复消息（符合协议规范）
            log.info("设备上线处理完成: 设备={}", request.getDeviceNo());
            return mqttMessageFactory.createDeviceSuccessResponse(messageId);
            
        } catch (Exception e) {
            log.error("处理设备上线请求失败: 设备={}", request.getDeviceNo(), e);
            return mqttMessageFactory.createDeviceErrorResponse(messageId, 1, "设备上线处理失败: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional
    public void recordDeviceOnline(AccessControlDevice device, DeviceOnlineRequest request) {
        try {
            DeviceOnlineRecord record = new DeviceOnlineRecord();
            record.setDeviceNo(request.getDeviceNo());
            record.setDeviceName(request.getDeviceName());
            record.setDeviceIp(request.getDeviceIP());
            record.setDeviceModel(request.getDeviceModel());
            record.setProductVersion(request.getProductVersion());
            record.setProtocolVersion(request.getProtocolVersion());
            record.setKernelVersion(request.getKernelVersion());
            record.setSystemVersion(request.getSystemVersion());
            record.setReplyTopic(request.getReplyTopic());
            record.setUpdateQos(request.getUpdateQos());
            record.setEnableCompress(request.getEnableCompress());
            
            // 设置算法版本信息
            if (request.getFeatVersion() != null) {
                record.setFaceVersion(request.getFeatVersion().getFace());
                record.setFingerVersion(request.getFeatVersion().getFinger());
            }
            
            if (request.getAlgSDKVersion() != null) {
                record.setFaceSdkVersion(request.getAlgSDKVersion().getFace());
                record.setFingerSdkVersion(request.getAlgSDKVersion().getFinger());
            }
            
            // 设置SIM卡信息
            if (request.getSimCard() != null) {
                record.setSimCardName(request.getSimCard().getName());
                record.setSimCardIccid(request.getSimCard().getIccid());
            }
            
            record.setOnlineTime(LocalDateTime.now());
            record.setCreateTime(LocalDateTime.now());
            record.setUpdateTime(LocalDateTime.now());
            record.setDeleted(0);
            
            deviceOnlineRecordMapper.insert(record);
            log.info("设备上线记录已保存: 设备={}", request.getDeviceNo());
            
        } catch (Exception e) {
            log.error("保存设备上线记录失败: 设备={}", request.getDeviceNo(), e);
            throw new RuntimeException("保存设备上线记录失败", e);
        }
    }
    
    @Override
    public void updateDeviceHeartbeat(String deviceSn) {
        try {
            LambdaUpdateWrapper<AccessControlDevice> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(AccessControlDevice::getSerialNumber, deviceSn)
                       .set(AccessControlDevice::getLastHeartbeat, LocalDateTime.now())
                       .set(AccessControlDevice::getStatus, 1) // 设置为在线状态
                       .set(AccessControlDevice::getUpdateTime, LocalDateTime.now());
            
            boolean updated = accessControlDeviceService.update(updateWrapper);
            if (updated) {
                log.debug("设备心跳时间已更新: 设备={}", deviceSn);
            } else {
                log.warn("设备心跳时间更新失败，设备可能不存在: 设备={}", deviceSn);
            }
            
        } catch (Exception e) {
            log.error("更新设备心跳时间失败: 设备={}", deviceSn, e);
        }
    }
} 