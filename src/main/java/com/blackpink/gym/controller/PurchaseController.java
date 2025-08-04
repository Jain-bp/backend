package com.blackpink.gym.controller;

import com.blackpink.gym.common.Result;
import com.blackpink.gym.service.PurchaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 购买控制器
 */
@RestController
@RequestMapping("/purchase")
@CrossOrigin(origins = "*")
public class PurchaseController {
    
    @Autowired
    private PurchaseService purchaseService;
    
    /**
     * 购买余额充值套餐
     */
    @PostMapping("/balance")
    public Result<String> purchaseBalancePackage(@RequestBody Map<String, Object> request) {
        try {
            Long packageId = Long.valueOf(request.get("packageId").toString());
            Long memberId = getMemberIdFromRequest(request);
            
            boolean success = purchaseService.purchaseBalancePackage(memberId, packageId);
            if (success) {
                return Result.success("余额充值成功");
            } else {
                return Result.error("余额充值失败");
            }
        } catch (Exception e) {
            return Result.error("余额充值失败: " + e.getMessage());
        }
    }
    
    /**
     * 购买会员卡
     */
    @PostMapping("/member-card")
    public Result<String> purchaseMemberCard(@RequestBody Map<String, Object> request) {
        try {
            Long packageId = Long.valueOf(request.get("packageId").toString());
            Long memberId = getMemberIdFromRequest(request);
            
            boolean success = purchaseService.purchaseMemberCard(memberId, packageId);
            if (success) {
                return Result.success("会员卡购买成功");
            } else {
                return Result.error("会员卡购买失败");
            }
        } catch (Exception e) {
            return Result.error("会员卡购买失败: " + e.getMessage());
        }
    }
    
    /**
     * 购买私教套餐
     */
    @PostMapping("/trainer")
    public Result<String> purchaseTrainerPackage(@RequestBody Map<String, Object> request) {
        try {
            Long packageId = Long.valueOf(request.get("packageId").toString());
            Long memberId = getMemberIdFromRequest(request);
            Long trainerId = request.get("trainerId") != null ? 
                Long.valueOf(request.get("trainerId").toString()) : null;
            
            boolean success = purchaseService.purchaseTrainerPackage(memberId, packageId, trainerId);
            if (success) {
                return Result.success("私教套餐购买成功");
            } else {
                return Result.error("私教套餐购买失败");
            }
        } catch (Exception e) {
            return Result.error("私教套餐购买失败: " + e.getMessage());
        }
    }
    
    /**
     * 从请求中获取会员ID（这里简化处理，实际应该从JWT token中获取）
     */
    private Long getMemberIdFromRequest(Map<String, Object> request) {
        // 这里应该从JWT token中解析会员ID
        // 暂时使用请求中的memberId或默认值
        if (request.containsKey("memberId")) {
            return Long.valueOf(request.get("memberId").toString());
        }
        return 1L; // 默认会员ID，实际应用中需要从token获取
    }
} 