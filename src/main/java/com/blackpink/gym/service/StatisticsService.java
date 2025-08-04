package com.blackpink.gym.service;

import java.util.List;
import java.util.Map;

/**
 * 统计服务接口
 */
public interface StatisticsService {

    /**
     * 获取首页统计数据
     */
    Map<String, Object> getDashboardStats();

    /**
     * 获取会员增长趋势
     */
    List<Map<String, Object>> getMemberGrowthTrend(Integer days);

    /**
     * 获取收入趋势
     */
    List<Map<String, Object>> getRevenueTrend(Integer days);

    /**
     * 获取充值类型统计
     */
    List<Map<String, Object>> getRechargeTypeStats();

    /**
     * 获取会员类型分布
     */
    List<Map<String, Object>> getMemberTypeDistribution();

    /**
     * 获取今日数据概览
     */
    Map<String, Object> getTodayOverview();
} 