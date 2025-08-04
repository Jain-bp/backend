package com.blackpink.gym.service.impl;

import com.blackpink.gym.service.QRCodeService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 二维码服务实现类
 */
@Service
public class QRCodeServiceImpl implements QRCodeService {

    private final ObjectMapper objectMapper = new ObjectMapper();
    
    // 存储设备二维码信息的内存缓存（生产环境建议使用Redis）
    private final Map<String, Map<String, Object>> deviceQRCache = new HashMap<>();

    @Override
    public Map<String, Object> generateDeviceAccessQR(String deviceKey, String deviceName) {
        try {
            // 生成二维码唯一标识
            String qrId = UUID.randomUUID().toString().replace("-", "");
            
            // 构建二维码数据
            Map<String, Object> qrData = new HashMap<>();
            qrData.put("type", "gym_access");
            qrData.put("deviceKey", deviceKey);
            qrData.put("deviceName", deviceName);
            qrData.put("qrId", qrId);
            qrData.put("timestamp", System.currentTimeMillis());
            qrData.put("expireTime", System.currentTimeMillis() + 24 * 60 * 60 * 1000); // 24小时有效
            
            // 转换为JSON字符串
            String qrContent = objectMapper.writeValueAsString(qrData);
            
            // Base64编码
            String qrBase64 = Base64.getEncoder().encodeToString(qrContent.getBytes());
            
            // 生成二维码信息
            Map<String, Object> result = new HashMap<>();
            result.put("qrId", qrId);
            result.put("deviceKey", deviceKey);
            result.put("deviceName", deviceName);
            result.put("qrContent", qrContent);
            result.put("qrBase64", qrBase64);
            result.put("createTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            result.put("expireTime", LocalDateTime.now().plusHours(24).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            
            // 缓存二维码信息
            deviceQRCache.put(deviceKey, result);
            
            return result;
        } catch (JsonProcessingException e) {
            throw new RuntimeException("生成二维码失败", e);
        }
    }

    @Override
    public Map<String, Object> getDeviceQRInfo(String deviceKey) {
        Map<String, Object> qrInfo = deviceQRCache.get(deviceKey);
        
        if (qrInfo == null) {
            // 如果缓存中没有，自动生成一个
            return generateDeviceAccessQR(deviceKey, "设备-" + deviceKey);
        }
        
        // 检查是否过期
        String expireTimeStr = (String) qrInfo.get("expireTime");
        LocalDateTime expireTime = LocalDateTime.parse(expireTimeStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        
        if (LocalDateTime.now().isAfter(expireTime)) {
            // 过期了，重新生成
            return generateDeviceAccessQR(deviceKey, (String) qrInfo.get("deviceName"));
        }
        
        return qrInfo;
    }

    @Override
    public Map<String, Object> refreshDeviceQR(String deviceKey) {
        Map<String, Object> oldQRInfo = deviceQRCache.get(deviceKey);
        String deviceName = oldQRInfo != null ? (String) oldQRInfo.get("deviceName") : "设备-" + deviceKey;
        
        // 重新生成二维码
        return generateDeviceAccessQR(deviceKey, deviceName);
    }
} 