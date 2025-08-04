package com.blackpink.gym.controller;

import com.blackpink.gym.common.Result;
import com.blackpink.gym.service.MemberAccessService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 会员进出场识别回调控制器
 * 专门处理设备识别回调，实现会员进出场记录和计费逻辑
 */
@Slf4j
@RestController
@RequestMapping("/api/member-access")
public class MemberAccessCallbackController {

    @Autowired
    private MemberAccessService memberAccessService;

    /**
     * 处理设备识别回调
     * 统一入口，处理所有类型的设备识别回调
     * 
     * @param callbackData 回调数据
     * @return 处理结果
     */
    @PostMapping("/identify-callback")
    public Result<Map<String, Object>> handleIdentifyCallback(@RequestBody Map<String, Object> callbackData) {
        log.info("收到设备识别回调: {}", callbackData);
        
        try {
            Map<String, Object> result = memberAccessService.processIdentifyCallback(callbackData);
            
            if (Boolean.TRUE.equals(result.get("success"))) {
                log.info("设备识别回调处理成功: {}", result);
                return Result.success(result);
            } else {
                log.warn("设备识别回调处理失败: {}", result);
                return Result.error(result.get("message").toString());
            }
            
        } catch (Exception e) {
            log.error("处理设备识别回调异常", e);
            return Result.error("处理设备识别回调异常: " + e.getMessage());
        }
    }

    /**
     * 处理人脸识别回调
     * 兼容原有的人脸识别回调接口
     * 
     * @param callbackData 回调数据
     * @return 处理结果
     */
    @PostMapping("/face-callback")
    public Result<Map<String, Object>> handleFaceCallback(@RequestBody Map<String, Object> callbackData) {
        log.info("收到人脸识别回调: {}", callbackData);
        return handleIdentifyCallback(callbackData);
    }

    /**
     * 处理刷卡识别回调
     * 
     * @param callbackData 回调数据
     * @return 处理结果
     */
    @PostMapping("/card-callback")
    public Result<Map<String, Object>> handleCardCallback(@RequestBody Map<String, Object> callbackData) {
        log.info("收到刷卡识别回调: {}", callbackData);
        return handleIdentifyCallback(callbackData);
    }

    /**
     * 处理指纹识别回调
     * 
     * @param callbackData 回调数据
     * @return 处理结果
     */
    @PostMapping("/finger-callback")
    public Result<Map<String, Object>> handleFingerCallback(@RequestBody Map<String, Object> callbackData) {
        log.info("收到指纹识别回调: {}", callbackData);
        return handleIdentifyCallback(callbackData);
    }

    /**
     * 处理二维码识别回调
     * 
     * @param callbackData 回调数据
     * @return 处理结果
     */
    @PostMapping("/qr-callback")
    public Result<Map<String, Object>> handleQrCallback(@RequestBody Map<String, Object> callbackData) {
        log.info("收到二维码识别回调: {}", callbackData);
        return handleIdentifyCallback(callbackData);
    }

    /**
     * 获取会员当前状态
     * 
     * @param memberNo 会员编号
     * @return 会员状态
     */
    @GetMapping("/status/{memberNo}")
    public Result<?> getMemberStatus(@PathVariable String memberNo) {
        try {
            var status = memberAccessService.getMemberPresenceStatus(memberNo);
            return Result.success(status);
        } catch (Exception e) {
            log.error("获取会员状态异常: memberNo={}", memberNo, e);
            return Result.error("获取会员状态失败: " + e.getMessage());
        }
    }

    /**
     * 手动更新会员状态
     * 用于管理员手动修正会员状态
     * 
     * @param memberNo 会员编号
     * @param request 更新请求
     * @return 更新结果
     */
    @PostMapping("/status/{memberNo}")
    public Result<?> updateMemberStatus(@PathVariable String memberNo, 
                                       @RequestBody Map<String, Object> request) {
        try {
            String status = (String) request.get("status");
            Long deviceId = Long.valueOf(request.get("deviceId").toString());
            String deviceName = (String) request.get("deviceName");
            
            var presenceStatus = "IN".equals(status) ? 
                com.blackpink.gym.entity.MemberPresenceStatus.PresenceStatus.IN :
                com.blackpink.gym.entity.MemberPresenceStatus.PresenceStatus.OUT;
            
            memberAccessService.updateMemberPresenceStatus(memberNo, presenceStatus, deviceId, deviceName);
            
            return Result.success("会员状态更新成功");
        } catch (Exception e) {
            log.error("更新会员状态异常: memberNo={}", memberNo, e);
            return Result.error("更新会员状态失败: " + e.getMessage());
        }
    }

    /**
     * 测试回调接口
     * 用于测试设备回调功能
     * 
     * @param testData 测试数据
     * @return 测试结果
     */
    @PostMapping("/test-callback")
    public Result<Map<String, Object>> testCallback(@RequestBody Map<String, Object> testData) {
        log.info("收到测试识别回调: {}", testData);
        
        try {
            // 添加测试标识
            testData.put("isTest", true);
            testData.put("testTime", System.currentTimeMillis());
            
            Map<String, Object> result = memberAccessService.processIdentifyCallback(testData);
            result.put("testMode", true);
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("处理测试识别回调异常", e);
            return Result.error("处理测试识别回调异常: " + e.getMessage());
        }
    }

    /**
     * 健康检查接口
     * 
     * @return 健康状态
     */
    @GetMapping("/health")
    public Result<String> healthCheck() {
        return Result.success("会员进出场识别服务正常运行");
    }

    /**
     * 获取服务统计信息
     * 
     * @return 统计信息
     */
    @GetMapping("/stats")
    public Result<?> getStats() {
        try {
            // TODO: 实现统计信息获取逻辑
            // 可以包括：今日进出场次数、当前在场人数、计费统计等
            
            Map<String, Object> stats = Map.of(
                "timestamp", System.currentTimeMillis(),
                "message", "统计信息功能待实现"
            );
            
            return Result.success(stats);
        } catch (Exception e) {
            log.error("获取统计信息异常", e);
            return Result.error("获取统计信息失败: " + e.getMessage());
        }
    }
} 