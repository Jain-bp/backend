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
    @Select("<script>" +
            "SELECT * FROM gym_recharge_record WHERE deleted = 0 " +
            "<if test='memberName != null and memberName != \"\"'>" +
            "AND member_name LIKE CONCAT('%', #{memberName}, '%') " +
            "</if>" +
            "<if test='memberPhone != null and memberPhone != \"\"'>" +
            "AND member_phone LIKE CONCAT('%', #{memberPhone}, '%') " +
            "</if>" +
            "<if test='rechargeType != null and rechargeType != \"\"'>" +
            "AND recharge_type = #{rechargeType} " +
            "</if>" +
            "<if test='paymentStatus != null'>" +
            "AND payment_status = #{paymentStatus} " +
            "</if>" +
            "<if test='startTime != null and startTime != \"\"'>" +
            "AND create_time >= #{startTime} " +
            "</if>" +
            "<if test='endTime != null and endTime != \"\"'>" +
            "AND create_time <= #{endTime} " +
            "</if>" +
            "ORDER BY create_time DESC" +
            "</script>")
    IPage<RechargeRecord> selectPageWithCondition(IPage<RechargeRecord> page,
                                                 @Param("memberName") String memberName,
                                                 @Param("memberPhone") String memberPhone,
                                                 @Param("rechargeType") String rechargeType,
                                                 @Param("paymentStatus") Integer paymentStatus,
                                                 @Param("startTime") String startTime,
                                                 @Param("endTime") String endTime);

    /**
     * 统计总收入
     */
    @Select("SELECT COALESCE(SUM(recharge_amount), 0) FROM gym_recharge_record WHERE deleted = 0 AND payment_status = 1")
    BigDecimal getTotalRevenue();

    /**
     * 统计今日收入
     */
    @Select("SELECT COALESCE(SUM(recharge_amount), 0) FROM gym_recharge_record WHERE deleted = 0 AND payment_status = 1 AND DATE(create_time) = CURDATE()")
    BigDecimal getTodayRevenue();

    /**
     * 统计本月收入
     */
    @Select("SELECT COALESCE(SUM(recharge_amount), 0) FROM gym_recharge_record WHERE deleted = 0 AND payment_status = 1 AND YEAR(create_time) = YEAR(NOW()) AND MONTH(create_time) = MONTH(NOW())")
    BigDecimal getMonthRevenue();

    /**
     * 统计充值类型分布
     */
    @Select("SELECT recharge_type, COUNT(*) as count, SUM(recharge_amount) as amount FROM gym_recharge_record WHERE deleted = 0 AND payment_status = 1 GROUP BY recharge_type")
    List<Map<String, Object>> getRechargeTypeStats();

    /**
     * 获取近期充值趋势数据
     */
    @Select("SELECT DATE(create_time) as date, COUNT(*) as count, SUM(recharge_amount) as amount FROM gym_recharge_record WHERE deleted = 0 AND payment_status = 1 AND create_time >= DATE_SUB(NOW(), INTERVAL #{days} DAY) GROUP BY DATE(create_time) ORDER BY date ASC")
    List<Map<String, Object>> getRecentRechargeStats(@Param("days") Integer days);
} 