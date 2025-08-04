package com.blackpink.gym.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.blackpink.gym.entity.RechargeRecord;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 充值记录服务接口
 */
public interface RechargeRecordService {

    /**
     * 分页查询充值记录
     */
    IPage<RechargeRecord> getRechargeRecordPage(Integer current, Integer size, String memberNumber, 
                                               String rechargeType, Integer paymentStatus, 
                                               String startTime, String endTime);

    /**
     * 根据ID获取充值记录
     */
    RechargeRecord getRechargeRecordById(Long id);

    /**
     * 根据会员ID获取充值记录
     */
    List<RechargeRecord> getRechargeRecordsByMemberId(Long memberId);

    /**
     * 创建充值记录
     */
    boolean createRechargeRecord(Long memberId, String rechargeType, Integer rechargeTime, 
                                String paymentMethod, Long adminId);

    /**
     * 退款处理
     */
    boolean refundRechargeRecord(Long id, Long adminId);

    /**
     * 获取收入统计
     */
    Map<String, Object> getRevenueStats();

    /**
     * 获取充值类型统计
     */
    List<Map<String, Object>> getRechargeTypeStats();

    /**
     * 获取近期充值趋势
     */
    List<Map<String, Object>> getRecentRechargeStats(Integer days);

    /**
     * 计算充值金额
     */
    BigDecimal calculateRechargeAmount(String rechargeType);

    /**
     * 生成订单号
     */
    String generateOrderNo();

    /**
     * 验证充值参数
     */
    void validateRechargeParams(String rechargeType, String paymentMethod);
} 