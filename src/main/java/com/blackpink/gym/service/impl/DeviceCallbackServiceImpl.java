package com.blackpink.gym.service.impl;

import com.blackpink.gym.service.DeviceCallbackService;
import com.blackpink.gym.service.MemberAccessService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 设备回调服务实现类
 * 集成会员进出场记录和计费逻辑
 */
@Slf4j
@Service
public class DeviceCallbackServiceImpl implements DeviceCallbackService {

    @Autowired
    private MemberAccessService memberAccessService;

    // 回调统计计数器
    private final AtomicLong faceRecognitionCount = new AtomicLong(0);
    private final AtomicLong accessRecordCount = new AtomicLong(0);
    private final AtomicLong deviceStatusCount = new AtomicLong(0);
    private final AtomicLong deviceAlarmCount = new AtomicLong(0);
    private final AtomicLong personVerificationCount = new AtomicLong(0);
    private final AtomicLong commonCallbackCount = new AtomicLong(0);
    private final AtomicLong testCallbackCount = new AtomicLong(0);

    @Override
    public Map<String, Object> processFaceRecognitionCallback(Map<String, Object> callbackData) {
        log.info("处理人脸识别回调: {}", callbackData);
        faceRecognitionCount.incrementAndGet();
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 验证回调数据
            if (!validateCallbackData(callbackData, "face_recognition")) {
                result.put("success", false);
                result.put("message", "回调数据格式错误");
                return result;
            }
            
            // 提取关键信息
            String deviceSn = (String) callbackData.get("deviceSn");
            String personId = (String) callbackData.get("personId");
            String verifyResult = (String) callbackData.get("verifyResult");
            String verifyTime = (String) callbackData.get("verifyTime");
            
            // 处理识别结果
            boolean verifySuccess = "1".equals(verifyResult) || "success".equalsIgnoreCase(verifyResult);
            
            if (verifySuccess) {
                log.info("人脸识别成功 - 设备: {}, 人员: {}", deviceSn, personId);
                
                // 调用会员进出场服务处理
                Map<String, Object> accessResult = memberAccessService.processIdentifyCallback(callbackData);
                
                // 合并结果
                result.putAll(accessResult);
                result.put("deviceSn", deviceSn);
                result.put("personId", personId);
                result.put("verifyTime", verifyTime);
                
            } else {
                log.warn("人脸识别失败 - 设备: {}, 人员ID: {}, 结果: {}", deviceSn, personId, verifyResult);
                result.put("success", false);
                result.put("message", "人脸识别失败");
                result.put("deviceSn", deviceSn);
                result.put("personId", personId);
                result.put("verifyTime", verifyTime);
            }
            
            // 记录回调日志
            logCallback("face_recognition", callbackData, result);
            
        } catch (Exception e) {
            log.error("处理人脸识别回调异常", e);
            result.put("success", false);
            result.put("message", "处理异常: " + e.getMessage());
        }
        
        return result;
    }

    @Override
    public Map<String, Object> processAccessRecordCallback(Map<String, Object> callbackData) {
        log.info("处理进出场记录回调: {}", callbackData);
        accessRecordCount.incrementAndGet();
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 验证回调数据
            if (!validateCallbackData(callbackData, "access_record")) {
                result.put("success", false);
                result.put("message", "回调数据格式错误");
                return result;
            }
            
            // 提取关键信息
            String deviceSn = (String) callbackData.get("deviceSn");
            String personId = (String) callbackData.get("personId");
            String accessType = (String) callbackData.get("accessType");
            String accessTime = (String) callbackData.get("accessTime");
            String verifyMode = (String) callbackData.get("verifyMode");
            
            log.info("进出场记录 - 设备: {}, 人员: {}, 类型: {}, 方式: {}, 时间: {}", 
                deviceSn, personId, accessType, verifyMode, accessTime);
            
            // 调用会员进出场服务处理
            Map<String, Object> accessResult = memberAccessService.processIdentifyCallback(callbackData);
            
            // 合并结果
            result.putAll(accessResult);
            result.put("deviceSn", deviceSn);
            result.put("personId", personId);
            result.put("accessType", accessType);
            result.put("verifyMode", verifyMode);
            result.put("accessTime", accessTime);
            
            if (!result.containsKey("success")) {
                result.put("success", true);
                result.put("message", "进出场记录处理成功");
            }
            
            // 记录回调日志
            logCallback("access_record", callbackData, result);
            
        } catch (Exception e) {
            log.error("处理进出场记录回调异常", e);
            result.put("success", false);
            result.put("message", "处理异常: " + e.getMessage());
        }
        
        return result;
    }

    @Override
    public Map<String, Object> processDeviceStatusCallback(Map<String, Object> callbackData) {
        log.info("处理设备状态回调: {}", callbackData);
        deviceStatusCount.incrementAndGet();
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "设备状态回调处理成功");
        
        logCallback("device_status", callbackData, result);
        return result;
    }

    @Override
    public Map<String, Object> processDeviceAlarmCallback(Map<String, Object> callbackData) {
        log.info("处理设备报警回调: {}", callbackData);
        deviceAlarmCount.incrementAndGet();
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "设备报警回调处理成功");
        
        logCallback("device_alarm", callbackData, result);
        return result;
    }

    @Override
    public Map<String, Object> processPersonVerificationCallback(Map<String, Object> callbackData) {
        log.info("处理人员验证回调: {}", callbackData);
        personVerificationCount.incrementAndGet();
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 验证回调数据
            if (!validateCallbackData(callbackData, "person_verification")) {
                result.put("success", false);
                result.put("message", "回调数据格式错误");
                return result;
            }
            
            // 提取验证结果
            String verifyResult = (String) callbackData.get("verifyResult");
            boolean verifySuccess = "1".equals(verifyResult) || "success".equalsIgnoreCase(verifyResult);
            
            if (verifySuccess) {
                // 验证成功，调用会员进出场服务处理
                Map<String, Object> accessResult = memberAccessService.processIdentifyCallback(callbackData);
                result.putAll(accessResult);
            } else {
                result.put("success", false);
                result.put("message", "人员验证失败");
            }
            
            logCallback("person_verification", callbackData, result);
            
        } catch (Exception e) {
            log.error("处理人员验证回调异常", e);
            result.put("success", false);
            result.put("message", "处理异常: " + e.getMessage());
        }
        
        return result;
    }



    @Override
    public Map<String, Object> processTestCallback(Map<String, Object> testData) {
        log.info("处理测试回调: {}", testData);
        testCallbackCount.incrementAndGet();
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "测试回调处理成功");
        result.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        result.put("receivedData", testData);
        
        logCallback("test", testData, result);
        return result;
    }

    @Override
    public Map<String, Object> getCallbackStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("faceRecognitionCount", faceRecognitionCount.get());
        stats.put("accessRecordCount", accessRecordCount.get());
        stats.put("deviceStatusCount", deviceStatusCount.get());
        stats.put("deviceAlarmCount", deviceAlarmCount.get());
        stats.put("personVerificationCount", personVerificationCount.get());
        stats.put("commonCallbackCount", commonCallbackCount.get());
        stats.put("testCallbackCount", testCallbackCount.get());
        
        long totalCount = faceRecognitionCount.get() + accessRecordCount.get() + 
                         deviceStatusCount.get() + deviceAlarmCount.get() + 
                         personVerificationCount.get() + commonCallbackCount.get() + 
                         testCallbackCount.get();
        stats.put("totalCount", totalCount);
        stats.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        
        return stats;
    }

    @Override
    public boolean validateCallbackData(Map<String, Object> callbackData, String callbackType) {
        if (callbackData == null || callbackData.isEmpty()) {
            return false;
        }
        
        // 基本验证：检查是否包含设备信息
        String deviceSn = (String) callbackData.get("deviceSn");
        String deviceKey = (String) callbackData.get("deviceKey");
        String deviceIp = (String) callbackData.get("deviceIp");
        
        if ((deviceSn == null || deviceSn.trim().isEmpty()) && 
            (deviceKey == null || deviceKey.trim().isEmpty()) &&
            (deviceIp == null || deviceIp.trim().isEmpty())) {
            log.warn("回调数据缺少设备标识信息");
            return false;
        }
        
        // 针对识别类回调的特殊验证
        if ("face_recognition".equals(callbackType) || "person_verification".equals(callbackType)) {
            String personId = (String) callbackData.get("personId");
            String memberNo = (String) callbackData.get("memberNo");
            
            if ((personId == null || personId.trim().isEmpty()) && 
                (memberNo == null || memberNo.trim().isEmpty())) {
                log.warn("识别回调数据缺少人员标识信息");
                return false;
            }
        }
        
        return true;
    }

    @Override
    public void logCallback(String callbackType, Map<String, Object> callbackData, Map<String, Object> result) {
        try {
            log.info("回调日志 - 类型: {}, 结果: {}", callbackType, result);
            
            // 可以在这里添加更详细的日志记录逻辑，比如保存到数据库
            // 记录关键信息用于后续分析和调试
            if (result.containsKey("success") && Boolean.TRUE.equals(result.get("success"))) {
                log.debug("回调处理成功 - 类型: {}, 设备: {}, 会员: {}", 
                    callbackType, 
                    callbackData.get("deviceSn"), 
                    result.get("memberNo"));
            } else {
                log.warn("回调处理失败 - 类型: {}, 原因: {}", callbackType, result.get("message"));
            }
        } catch (Exception e) {
            log.error("记录回调日志失败", e);
        }
    }

    // 私有辅助方法

    /**
     * 判断回调类型
     */
    private String determineCallbackType(Map<String, Object> callbackData) {
        // 根据回调数据中的字段判断类型
        if (callbackData.containsKey("verifyResult") || callbackData.containsKey("faceResult")) {
            return "face_recognition";
        }
        if (callbackData.containsKey("accessType") || callbackData.containsKey("inOut")) {
            return "access_record";
        }
        if (callbackData.containsKey("deviceStatus") || callbackData.containsKey("online")) {
            return "device_status";
        }
        if (callbackData.containsKey("alarmType") || callbackData.containsKey("alarm")) {
            return "device_alarm";
        }
        
        // 默认返回通用类型
        return "common";
    }

    /**
     * 检查是否包含识别数据
     */
    private boolean containsIdentifyData(Map<String, Object> callbackData) {
        return callbackData.containsKey("personId") || 
               callbackData.containsKey("memberNo") ||
               callbackData.containsKey("verifyResult") ||
               callbackData.containsKey("identifyResult");
    }
}
