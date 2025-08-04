package com.blackpink.gym.service.impl;

import com.blackpink.gym.dto.MqttMessage;
import com.blackpink.gym.entity.AccessControlDevice;
import com.blackpink.gym.entity.Member;
import com.blackpink.gym.mapper.MemberMapper;
import com.blackpink.gym.service.FaceRecognitionService;
import com.blackpink.gym.service.MqttDeviceService;
import com.blackpink.gym.service.MqttService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * MQTT设备交互服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MqttDeviceServiceImpl implements MqttDeviceService {
    
    private final MqttService mqttService;
    private final MemberMapper memberMapper;
    private final FaceRecognitionService faceRecognitionService;
    
    @Override
    public MqttMessage registerPersonToDevice(AccessControlDevice device, Map<String, Object> personData) {
        try {
            log.info("通过MQTT注册人员到设备: {}", device.getDeviceName());
            return mqttService.sendPersonRegisterRequest(device, personData);
        } catch (Exception e) {
            log.error("MQTT注册人员失败", e);
            return MqttMessage.createErrorResponse(
                java.util.UUID.randomUUID().toString(), 
                500, 
                "MQTT注册人员失败: " + e.getMessage()
            );
        }
    }
    

    
    @Override
    public MqttMessage deletePersonFromDevice(AccessControlDevice device, String personId) {
        try {
            log.info("通过MQTT从设备删除人员: {}, 人员ID: {}", device.getDeviceName(), personId);
            return mqttService.sendPersonDeleteRequest(device, personId);
        } catch (Exception e) {
            log.error("MQTT删除人员失败", e);
            return MqttMessage.createErrorResponse(
                java.util.UUID.randomUUID().toString(), 
                500, 
                "MQTT删除人员失败: " + e.getMessage()
            );
        }
    }
    
    @Override
    public MqttMessage activateDevice(AccessControlDevice device, String password) {
        try {
            log.info("通过MQTT激活设备: {}", device.getDeviceName());
            return mqttService.sendActivationRequest(device, password);
        } catch (Exception e) {
            log.error("MQTT激活设备失败", e);
            return MqttMessage.createErrorResponse(
                java.util.UUID.randomUUID().toString(), 
                500, 
                "MQTT激活设备失败: " + e.getMessage()
            );
        }
    }
    
    @Override
    public boolean isMqttSupported(AccessControlDevice device) {
        // 检查设备是否配置了MQTT相关参数
        return device != null && 
               StringUtils.hasText(device.getMqttServer()) && 
               device.getMqttPort() != null &&
               "MQTT".equalsIgnoreCase(device.getProtocolType());
    }
    
    @Override
    public Map<String, Object> buildPersonRegisterData(Long memberId, String faceImageData, Map<String, Object> permissions) {
        try {
            // 获取会员信息
            Member member = memberMapper.selectById(memberId);
            if (member == null) {
                throw new RuntimeException("会员不存在: " + memberId);
            }
            
            // 构建人员数据
            Map<String, Object> personData = new HashMap<>();
            
            // 基本信息
            personData.put("personId", member.getMemberNumber());
            personData.put("name", member.getName());
            personData.put("phone", member.getPhone());
            personData.put("idCard", member.getIdCard());
            personData.put("gender", member.getGender());
            
            // 权限设置
            if (permissions != null) {
                personData.putAll(permissions);
            }
            
            // 人脸数据
            if (StringUtils.hasText(faceImageData)) {
                Map<String, Object> faceData = new HashMap<>();
                faceData.put("faceId", "face_" + member.getMemberNumber());
                faceData.put("imgBase64", cleanBase64Data(faceImageData));
                faceData.put("isEasyWay", false);
                personData.put("face", faceData);
            }
            
            // 有效期设置
            if (member.getExpiryDate() != null) {
                personData.put("startTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                personData.put("endTime", member.getExpiryDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            }
            
            log.info("构建人员注册数据成功: {}", member.getMemberNumber());
            return personData;
            
        } catch (Exception e) {
            log.error("构建人员注册数据失败", e);
            throw new RuntimeException("构建人员注册数据失败: " + e.getMessage());
        }
    }
    

    
    /**
     * 清理Base64数据，确保返回纯base64编码（移除data URL前缀）
     */
    private String cleanBase64Data(String base64Data) {
        if (base64Data == null || base64Data.isEmpty()) {
            return base64Data;
        }
        
        // 如果包含data URL前缀，移除它
        if (base64Data.startsWith("data:image/")) {
            int commaIndex = base64Data.indexOf(",");
            if (commaIndex != -1) {
                return base64Data.substring(commaIndex + 1);
            }
        }
        
        return base64Data;
    }
} 