package com.blackpink.gym.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blackpink.gym.common.Result;
import com.blackpink.gym.entity.RechargeRecord;
import com.blackpink.gym.mapper.RechargeRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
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
    private RechargeRecordMapper rechargeRecordMapper;

    /**
     * 分页查询充值记录
     */
    @GetMapping("/page")
    public Result<IPage<RechargeRecord>> getRechargeRecordPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String memberName,
            @RequestParam(required = false) String memberPhone,
            @RequestParam(required = false) String rechargeType,
            @RequestParam(required = false) Integer paymentStatus,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        
        Page<RechargeRecord> page = new Page<>(current, size);
        IPage<RechargeRecord> resultPage = rechargeRecordMapper.selectPageWithCondition(
            page, memberName, memberPhone, rechargeType, paymentStatus, startTime, endTime);
        return Result.success(resultPage);
    }

    /**
     * 根据ID获取充值记录详情
     */
    @GetMapping("/{id}")
    public Result<RechargeRecord> getRechargeRecordById(@PathVariable Long id) {
        try {
            RechargeRecord record = rechargeRecordMapper.selectById(id);
            return Result.success(record);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 创建充值记录
     */
    @PostMapping
    public Result<String> createRechargeRecord(@RequestBody RechargeRecord record) {
        try {
            int result = rechargeRecordMapper.insert(record);
            return result > 0 ? Result.success("创建成功") : Result.error("创建失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取收入统计
     */
    @GetMapping("/revenue-stats")
    public Result<Map<String, Object>> getRevenueStats() {
        try {
            Map<String, Object> stats = Map.of(
                "totalRevenue", rechargeRecordMapper.getTotalRevenue(),
                "todayRevenue", rechargeRecordMapper.getTodayRevenue(),
                "monthRevenue", rechargeRecordMapper.getMonthRevenue()
            );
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
            List<Map<String, Object>> stats = rechargeRecordMapper.getRechargeTypeStats();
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
            List<Map<String, Object>> trend = rechargeRecordMapper.getRecentRechargeStats(days);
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
            // 这里需要实现根据会员ID查询的方法
            return Result.success(List.of());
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
            RechargeRecord record = rechargeRecordMapper.selectById(id);
            if (record == null) {
                return Result.error("充值记录不存在");
            }
            
            if (record.getPaymentStatus() != 1) {
                return Result.error("该记录不可退款");
            }
            
            // 更新支付状态为已退款
            record.setPaymentStatus(2);
            rechargeRecordMapper.updateById(record);
            
            return Result.success("退款成功");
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
} 