package com.blackpink.gym.controller;

import com.blackpink.gym.common.Result;
import com.blackpink.gym.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 统计分析控制器
 */
@RestController
@RequestMapping("/statistics")
@CrossOrigin(origins = "*")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    /**
     * 获取首页统计数据
     */
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> getDashboardStats() {
        try {
            Map<String, Object> stats = statisticsService.getDashboardStats();
            return Result.success(stats);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取今日数据概览
     */
    @GetMapping("/today")
    public Result<Map<String, Object>> getTodayOverview() {
        try {
            Map<String, Object> overview = statisticsService.getTodayOverview();
            return Result.success(overview);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取会员增长趋势
     */
    @GetMapping("/member-growth")
    public Result<List<Map<String, Object>>> getMemberGrowthTrend(
            @RequestParam(defaultValue = "30") Integer days) {
        try {
            List<Map<String, Object>> trend = statisticsService.getMemberGrowthTrend(days);
            return Result.success(trend);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取收入趋势
     */
    @GetMapping("/revenue-trend")
    public Result<List<Map<String, Object>>> getRevenueTrend(
            @RequestParam(defaultValue = "30") Integer days) {
        try {
            List<Map<String, Object>> trend = statisticsService.getRevenueTrend(days);
            return Result.success(trend);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取充值类型统计
     */
    @GetMapping("/recharge-type")
    public Result<List<Map<String, Object>>> getRechargeTypeStats() {
        try {
            List<Map<String, Object>> stats = statisticsService.getRechargeTypeStats();
            return Result.success(stats);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取会员类型分布
     */
    @GetMapping("/member-type")
    public Result<List<Map<String, Object>>> getMemberTypeDistribution() {
        try {
            List<Map<String, Object>> distribution = statisticsService.getMemberTypeDistribution();
            return Result.success(distribution);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取综合报表数据
     */
    @GetMapping("/report")
    public Result<Map<String, Object>> getComprehensiveReport(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            // 综合报表，包含多种统计数据
            Map<String, Object> report = Map.of(
                "dashboard", statisticsService.getDashboardStats(),
                "memberGrowth", statisticsService.getMemberGrowthTrend(30),
                "revenueTrend", statisticsService.getRevenueTrend(30),
                "rechargeType", statisticsService.getRechargeTypeStats(),
                "memberType", statisticsService.getMemberTypeDistribution()
            );
            return Result.success(report);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取实时数据
     */
    @GetMapping("/realtime")
    public Result<Map<String, Object>> getRealtimeData() {
        try {
            // 实时数据，包含当前状态信息
            Map<String, Object> realtime = Map.of(
                "onlineMembers", 0, // 当前在线会员数
                "todayCheckins", 0, // 今日签到数
                "currentHourRevenue", 0, // 当前小时收入
                "systemStatus", "正常" // 系统状态
            );
            return Result.success(realtime);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
} 