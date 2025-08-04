package com.blackpink.gym.controller;

import com.blackpink.gym.common.Result;
import com.blackpink.gym.service.DeviceCallbackService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 设备回调控制器
 * 处理人脸识别设备的回调请求
 */
@Slf4j
@RestController
@RequestMapping("/device-callback")
public class DeviceCallbackController {

    @Autowired
    private DeviceCallbackService deviceCallbackService;

    /**
     * 处理人脸识别结果回调
     * 设备在进行人脸识别后，会向这个接口发送识别结果
     * 
     * @param callbackData 回调数据
     * @return 处理结果
     */
    @PostMapping("/face-recognition")
    public Result<Map<String, Object>> handleFaceRecognitionCallback(@RequestBody Map<String, Object> callbackData) {
        log.info("收到人脸识别回调: {}", callbackData);
        
        try {
            Map<String, Object> result = deviceCallbackService.processFaceRecognitionCallback(callbackData);
            log.info("人脸识别回调处理结果: {}", result);
            return Result.success(result);
        } catch (Exception e) {
            log.error("处理人脸识别回调失败", e);
            return Result.error("处理人脸识别回调失败: " + e.getMessage());
        }
    }

    /**
     * 处理进出场记录回调
     * 设备在检测到人员进出时，会向这个接口发送进出场记录
     * 
     * @param callbackData 回调数据
     * @return 处理结果
     */
    @PostMapping("/access-record")
    public Result<Map<String, Object>> handleAccessRecordCallback(@RequestBody Map<String, Object> callbackData) {
        log.info("收到进出场记录回调: {}", callbackData);
        
        try {
            Map<String, Object> result = deviceCallbackService.processAccessRecordCallback(callbackData);
            log.info("进出场记录回调处理结果: {}", result);
            return Result.success(result);
        } catch (Exception e) {
            log.error("处理进出场记录回调失败", e);
            return Result.error("处理进出场记录回调失败: " + e.getMessage());
        }
    }

    /**
     * 处理设备状态回调
     * 设备会定期向这个接口发送设备状态信息
     * 
     * @param callbackData 回调数据
     * @return 处理结果
     */
    @PostMapping("/device-status")
    public Result<Map<String, Object>> handleDeviceStatusCallback(@RequestBody Map<String, Object> callbackData) {
        log.info("收到设备状态回调: {}", callbackData);
        
        try {
            Map<String, Object> result = deviceCallbackService.processDeviceStatusCallback(callbackData);
            log.info("设备状态回调处理结果: {}", result);
            return Result.success(result);
        } catch (Exception e) {
            log.error("处理设备状态回调失败", e);
            return Result.error("处理设备状态回调失败: " + e.getMessage());
        }
    }

    /**
     * 处理设备报警回调
     * 设备在检测到异常时，会向这个接口发送报警信息
     * 
     * @param callbackData 回调数据
     * @return 处理结果
     */
    @PostMapping("/device-alarm")
    public Result<Map<String, Object>> handleDeviceAlarmCallback(@RequestBody Map<String, Object> callbackData) {
        log.info("收到设备报警回调: {}", callbackData);
        
        try {
            Map<String, Object> result = deviceCallbackService.processDeviceAlarmCallback(callbackData);
            log.info("设备报警回调处理结果: {}", result);
            return Result.success(result);
        } catch (Exception e) {
            log.error("处理设备报警回调失败", e);
            return Result.error("处理设备报警回调失败: " + e.getMessage());
        }
    }

    /**
     * 处理人员验证回调
     * 设备在验证人员身份时，会向这个接口发送验证结果
     * 
     * @param callbackData 回调数据
     * @return 处理结果
     */
    @PostMapping("/person-verification")
    public Result<Map<String, Object>> handlePersonVerificationCallback(@RequestBody Map<String, Object> callbackData) {
        log.info("收到人员验证回调: {}", callbackData);
        
        try {
            Map<String, Object> result = deviceCallbackService.processPersonVerificationCallback(callbackData);
            log.info("人员验证回调处理结果: {}", result);
            return Result.success(result);
        } catch (Exception e) {
            log.error("处理人员验证回调失败", e);
            return Result.error("处理人员验证回调失败: " + e.getMessage());
        }
    }


    /**
     * 获取回调统计信息
     * 
     * @return 回调统计信息
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getCallbackStats() {
        try {
            Map<String, Object> stats = deviceCallbackService.getCallbackStats();
            return Result.success(stats);
        } catch (Exception e) {
            log.error("获取回调统计信息失败", e);
            return Result.error("获取回调统计信息失败: " + e.getMessage());
        }
    }

    /**
     * 健康检查接口
     * 设备可以通过这个接口检查回调服务是否正常
     * 
     * @return 健康状态
     */
    @GetMapping("/health")
    public Result<String> healthCheck() {
        return Result.success("回调服务正常运行");
    }

    /**
     * 测试回调接口
     * 用于测试设备回调功能
     * 
     * @param testData 测试数据
     * @return 测试结果
     */
    @PostMapping("/test")
    public Result<Map<String, Object>> testCallback(@RequestBody Map<String, Object> testData) {
        log.info("收到测试回调: {}", testData);
        
        try {
            Map<String, Object> result = deviceCallbackService.processTestCallback(testData);
            log.info("测试回调处理结果: {}", result);
            return Result.success(result);
        } catch (Exception e) {
            log.error("处理测试回调失败", e);
            return Result.error("处理测试回调失败: " + e.getMessage());
        }
    }
} 