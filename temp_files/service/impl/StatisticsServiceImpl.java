package com.blackpink.gym.service.impl;

import com.blackpink.gym.mapper.AdminMapper;
import com.blackpink.gym.mapper.MemberMapper;
import com.blackpink.gym.mapper.RechargeRecordMapper;
import com.blackpink.gym.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 统计服务实现类
 */
@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Autowired
    private MemberMapper memberMapper;

    @Autowired
    private RechargeRecordMapper rechargeRecordMapper;

    @Autowired
    private AdminMapper adminMapper;

    @Override
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // 会员总数
        Long totalMembers = memberMapper.countTotal();
        stats.put("totalMembers", totalMembers);
        
        // 今日收入
        BigDecimal todayRevenue = rechargeRecordMapper.getTodayRevenue();
        stats.put("todayRevenue", todayRevenue);
        
        // 本月收入
        BigDecimal monthRevenue = rechargeRecordMapper.getMonthRevenue();
        stats.put("monthRevenue", monthRevenue);
        
        // 总收入
        BigDecimal totalRevenue = rechargeRecordMapper.getTotalRevenue();
        stats.put("totalRevenue", totalRevenue);
        
        // 活跃会员数（状态为1的会员）
        Long activeMembers = adminMapper.countByStatus(1);
        stats.put("activeMembers", activeMembers);
        
        // 管理员数量
        Long adminCount = adminMapper.countByStatus(1);
        stats.put("adminCount", adminCount);
        
        return stats;
    }

    @Override
    public List<Map<String, Object>> getMemberGrowthTrend(Integer days) {
        // 这里应该实现会员增长趋势查询
        // 暂时返回模拟数据
        return List.of(
            Map.of("date", "2025-06-01", "count", 100),
            Map.of("date", "2025-06-02", "count", 105),
            Map.of("date", "2025-06-03", "count", 110),
            Map.of("date", "2025-06-04", "count", 115),
            Map.of("date", "2025-06-05", "count", 120),
            Map.of("date", "2025-06-06", "count", 125)
        );
    }

    @Override
    public List<Map<String, Object>> getRevenueTrend(Integer days) {
        return rechargeRecordMapper.getRecentRechargeStats(days);
    }

    @Override
    public List<Map<String, Object>> getRechargeTypeStats() {
        return rechargeRecordMapper.getRechargeTypeStats();
    }

    @Override
    public List<Map<String, Object>> getMemberTypeDistribution() {
        return memberMapper.countByMembershipType(1); // 只统计正常状态的会员
    }

    @Override
    public Map<String, Object> getTodayOverview() {
        Map<String, Object> overview = new HashMap<>();
        
        // 今日收入
        BigDecimal todayRevenue = rechargeRecordMapper.getTodayRevenue();
        overview.put("todayRevenue", todayRevenue);
        
        // 今日新增会员（这里需要新的查询方法，暂时用0）
        overview.put("newMembersToday", 0);
        
        // 今日充值次数（这里需要新的查询方法，暂时用0）
        overview.put("rechargeCountToday", 0);
        
        // 活跃会员数
        Long activeMembers = memberMapper.countTotal();
        overview.put("activeMembers", activeMembers);
        
        return overview;
    }
} 