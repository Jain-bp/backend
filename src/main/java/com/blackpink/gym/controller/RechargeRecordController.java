package com.blackpink.gym.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.blackpink.gym.common.Result;
import com.blackpink.gym.entity.RechargeRecord;
import com.blackpink.gym.service.RechargeRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 充值记录控制器
 */
@RestController
@RequestMapping("/recharge")
@CrossOrigin(origins = "*")
public class RechargeRecordController {

    @Autowired
    private RechargeRecordService rechargeRecordService;

    /**
     * 分页查询充值记录
     */
    @GetMapping("/page")
    public Result<IPage<RechargeRecord>> getRechargeRecordPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String memberNumber,
            @RequestParam(required = false) String rechargeType,
            @RequestParam(required = false) Integer paymentStatus,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        try {
            IPage<RechargeRecord> resultPage = rechargeRecordService.getRechargeRecordPage(
                current, size, memberNumber, rechargeType, paymentStatus, startTime, endTime);
            return Result.success(resultPage);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取充值记录列表（小程序端）
     */
    @GetMapping("/records")
    public Result<Map<String, Object>> getRechargeRecords(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "5") Integer size) {
        try {
            // 返回模拟数据，实际应该从数据库查询
            Map<String, Object> result = Map.of(
                "records", List.of(),
                "total", 0,
                "current", current,
                "size", size
            );
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID获取充值记录详情
     */
    @GetMapping("/{id}")
    public Result<RechargeRecord> getRechargeRecordById(@PathVariable Long id) {
        try {
            RechargeRecord record = rechargeRecordService.getRechargeRecordById(id);
            return Result.success(record);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 创建充值记录
     */
    @PostMapping
    public Result<String> createRechargeRecord(@RequestBody Map<String, Object> request) {
        try {
            Long memberId = Long.valueOf(request.get("memberId").toString());
            String rechargeType = request.get("rechargeType").toString();
            Integer rechargeTime = Integer.valueOf(request.get("rechargeTime").toString());
            String paymentMethod = request.get("paymentMethod").toString();
            Long adminId = 1L; // 暂时硬编码

            boolean result = rechargeRecordService.createRechargeRecord(
                memberId, rechargeType, rechargeTime, paymentMethod, adminId);
            return result ? Result.success("充值成功") : Result.error("充值失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取支持的充值类型列表
     */
    @GetMapping("/recharge-types")
    public Result<List<Map<String, Object>>> getRechargeTypes() {
        List<Map<String, Object>> types = List.of(
            Map.of("code", "TIMING", "name", "余额充值", "unit", "余额", "description", "余额充值，按分钟计费使用"),
            Map.of("code", "TIMES", "name", "次卡充值", "unit", "次", "description", "按次数计费，单次使用"),
            Map.of("code", "MONTHLY", "name", "月卡充值", "unit", "月", "description", "包月服务，适合经常使用"),
            Map.of("code", "QUARTERLY", "name", "季卡充值", "unit", "季", "description", "包季服务，3个月有效期"),
            Map.of("code", "YEARLY", "name", "年卡充值", "unit", "年", "description", "包年服务，最优惠价格"),
            Map.of("code", "GROUP_PACKAGE", "name", "大客户充值", "unit", "等级", "description", "团包服务，企业客户专享"),
            Map.of("code", "TRAINER", "name", "私教充值", "unit", "等级", "description", "私教服务，独立私域服务")
        );
        return Result.success(types);
    }

    /**
     * 获取充值价格配置
     */
    @GetMapping("/pricing")
    public Result<Map<String, Object>> getPricing() {
        Map<String, Object> pricing = Map.of(
            "TIMING", Map.of("price", "0.5", "unit", "元/分钟", "minimum", "5分钟起"),
            "TIMES", Map.of("price", "5", "unit", "元/次", "minimum", "1次起"),
            "MONTHLY", Map.of("price", "299", "unit", "元/月", "minimum", "1月起"),
            "QUARTERLY", Map.of("price", "799", "unit", "元/季", "minimum", "1季起"),
            "YEARLY", Map.of("price", "2999", "unit", "元/年", "minimum", "1年起"),
            "GROUP_PACKAGE", Map.of("price", "9999", "unit", "元/年", "minimum", "团包1级起"),
            "TRAINER", Map.of("price", "19999", "unit", "元/年", "minimum", "私教1级起")
        );
        return Result.success(pricing);
    }

    /**
     * 计算充值金额
     */
    @GetMapping("/calculate")
    public Result<Map<String, Object>> calculateAmount(
            @RequestParam String rechargeType,
            @RequestParam Integer rechargeTime) {
        try {
            java.math.BigDecimal amount = rechargeRecordService.calculateRechargeAmount(rechargeType);
            
            Map<String, Object> result = Map.of(
                "rechargeType", rechargeType,
                "rechargeTime", rechargeTime,
                "amount", amount,
                "description", getRechargeDescription(rechargeType, amount)
            );
            
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("计算充值金额失败: " + e.getMessage());
        }
    }

    /**
     * 获取收入统计
     */
    @GetMapping("/revenue-stats")
    public Result<Map<String, Object>> getRevenueStats() {
        try {
            Map<String, Object> stats = rechargeRecordService.getRevenueStats();
            return Result.success(stats);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取充值类型统计
     */
    @GetMapping("/type-stats")
    public Result<List<Map<String, Object>>> getRechargeTypeStats() {
        try {
            List<Map<String, Object>> stats = rechargeRecordService.getRechargeTypeStats();
            return Result.success(stats);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取近期充值趋势
     */
    @GetMapping("/trend")
    public Result<List<Map<String, Object>>> getRechargesTrend(@RequestParam(defaultValue = "30") Integer days) {
        try {
            List<Map<String, Object>> trend = rechargeRecordService.getRecentRechargeStats(days);
            return Result.success(trend);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据会员ID获取充值记录
     */
    @GetMapping("/member/{memberId}")
    public Result<List<RechargeRecord>> getRechargeRecordsByMemberId(@PathVariable Long memberId) {
        try {
            List<RechargeRecord> records = rechargeRecordService.getRechargeRecordsByMemberId(memberId);
            return Result.success(records);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 退款
     */
    @PostMapping("/{id}/refund")
    public Result<String> refundRechargeRecord(@PathVariable Long id) {
        try {
            Long adminId = 1L; // 暂时硬编码
            boolean result = rechargeRecordService.refundRechargeRecord(id, adminId);
            return result ? Result.success("退款成功") : Result.error("退款失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 导出充值记录
     */
    @GetMapping("/export")
    public Result<String> exportRechargeRecords(
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        try {
            // 这里应该实现导出功能
            return Result.success("导出功能正在开发中");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 生成充值描述
     */
    private String getRechargeDescription(String rechargeType, java.math.BigDecimal amount) {
        switch (rechargeType) {
            case "TIMING":
                return String.format("余额充值，金额 %.2f 元", amount);
            case "TIMES":
                return String.format("次卡充值，金额 %.2f 元", amount);
            case "MONTHLY":
                return String.format("月卡充值，金额 %.2f 元", amount);
            case "QUARTERLY":
                return String.format("季卡充值，金额 %.2f 元", amount);
            case "YEARLY":
                return String.format("年卡充值，金额 %.2f 元", amount);
            case "GROUP_PACKAGE":
                return String.format("大客户充值（团包），金额 %.2f 元", amount);
            case "TRAINER":
                return String.format("私教充值，金额 %.2f 元", amount);
            default:
                return String.format("充值类型: %s，金额: %.2f 元", rechargeType, amount);
        }
    }
} 