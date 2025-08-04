package com.blackpink.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.blackpink.gym.entity.RechargeRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 充值记录Mapper接口
 */
@Mapper
public interface RechargeRecordMapper extends BaseMapper<RechargeRecord> {

    /**
     * 分页查询充值记录
     */
    @Select("SELECT r.*, m.name as memberName, m.phone as memberPhone " +
            "FROM recharge_record r " +
            "LEFT JOIN member m ON r.member_id = m.id " +
            "WHERE r.deleted = 0 " +
            "ORDER BY r.create_time DESC")
    IPage<RechargeRecord> selectPageWithCondition(IPage<RechargeRecord> page,
                                                 @Param("memberNumber") String memberNumber,
                                                 @Param("rechargeType") String rechargeType,
                                                 @Param("paymentStatus") Integer paymentStatus,
                                                 @Param("startTime") String startTime,
                                                 @Param("endTime") String endTime);

    /**
     * 根据会员ID查询充值记录
     */
    @Select("SELECT * FROM recharge_record WHERE member_id = #{memberId} AND deleted = 0 ORDER BY create_time DESC")
    List<RechargeRecord> selectByMemberId(@Param("memberId") Long memberId);

    /**
     * 统计总收入
     */
    @Select("SELECT COALESCE(SUM(amount), 0) FROM recharge_record WHERE deleted = 0 AND payment_status = 1")
    BigDecimal getTotalRevenue();

    /**
     * 统计今日收入
     */
    @Select("SELECT COALESCE(SUM(amount), 0) FROM recharge_record WHERE deleted = 0 AND payment_status = 1 AND DATE(create_time) = CURDATE()")
    BigDecimal getTodayRevenue();

    /**
     * 统计本月收入
     */
    @Select("SELECT COALESCE(SUM(amount), 0) FROM recharge_record WHERE deleted = 0 AND payment_status = 1 AND YEAR(create_time) = YEAR(NOW()) AND MONTH(create_time) = MONTH(NOW())")
    BigDecimal getMonthRevenue();

    /**
     * 统计充值类型分布
     */
    @Select("SELECT recharge_type, COUNT(*) as count, SUM(amount) as amount FROM recharge_record WHERE deleted = 0 AND payment_status = 1 GROUP BY recharge_type")
    List<Map<String, Object>> getRechargeTypeStats();

    /**
     * 获取近期充值趋势数据
     */
    @Select("SELECT DATE(create_time) as date, COUNT(*) as count, SUM(amount) as amount FROM recharge_record WHERE deleted = 0 AND payment_status = 1 AND create_time >= DATE_SUB(NOW(), INTERVAL #{days} DAY) GROUP BY DATE(create_time) ORDER BY date ASC")
    List<Map<String, Object>> getRecentRechargeStats(@Param("days") Integer days);
} 