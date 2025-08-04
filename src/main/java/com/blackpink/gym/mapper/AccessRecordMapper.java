package com.blackpink.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.blackpink.gym.entity.AccessRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 进出场记录Mapper接口
 */
@Mapper
public interface AccessRecordMapper extends BaseMapper<AccessRecord> {

    /**
     * 分页查询进出场记录（带条件查询）
     */
    @Select("SELECT * FROM access_record WHERE deleted = 0 " +
            "AND (#{memberNumber} IS NULL OR member_number LIKE CONCAT('%', #{memberNumber}, '%')) " +
            "AND (#{memberName} IS NULL OR member_name LIKE CONCAT('%', #{memberName}, '%')) " +
            "AND (#{deviceId} IS NULL OR device_id = #{deviceId}) " +
            "AND (#{accessType} IS NULL OR access_type = #{accessType}) " +
            "AND (#{verifyResult} IS NULL OR verify_result = #{verifyResult}) " +
            "AND (#{startTime} IS NULL OR access_time >= #{startTime}) " +
            "AND (#{endTime} IS NULL OR access_time <= #{endTime}) " +
            "ORDER BY access_time DESC")
    IPage<AccessRecord> selectPageWithCondition(IPage<AccessRecord> page,
                                               @Param("memberNumber") String memberNumber,
                                               @Param("memberName") String memberName,
                                               @Param("deviceId") Long deviceId,
                                               @Param("accessType") Integer accessType,
                                               @Param("verifyResult") Integer verifyResult,
                                               @Param("startTime") String startTime,
                                               @Param("endTime") String endTime);

    /**
     * 根据会员ID查询进出场记录
     */
    @Select("SELECT * FROM access_record WHERE member_id = #{memberId} AND deleted = 0 " +
            "ORDER BY access_time DESC LIMIT #{limit}")
    List<AccessRecord> findByMemberId(@Param("memberId") Long memberId, @Param("limit") Integer limit);

    /**
     * 查询会员最后一次进场记录（未出场）
     */
    @Select("SELECT * FROM access_record WHERE member_id = #{memberId} AND access_type = 1 " +
            "AND entry_record_id IS NULL AND deleted = 0 ORDER BY access_time DESC LIMIT 1")
    AccessRecord findLastEntryRecord(@Param("memberId") Long memberId);

    /**
     * 查询会员今日进出场记录
     */
    @Select("SELECT * FROM access_record WHERE member_id = #{memberId} " +
            "AND DATE(access_time) = CURDATE() AND deleted = 0 ORDER BY access_time DESC")
    List<AccessRecord> findTodayRecords(@Param("memberId") Long memberId);

    /**
     * 统计会员总进场次数
     */
    @Select("SELECT COUNT(*) FROM access_record WHERE member_id = #{memberId} " +
            "AND access_type = 1 AND deleted = 0")
    Long countEntryByMemberId(@Param("memberId") Long memberId);

    /**
     * 统计会员总使用时长（分钟）
     */
    @Select("SELECT COALESCE(SUM(duration_minutes), 0) FROM access_record " +
            "WHERE member_id = #{memberId} AND duration_minutes IS NOT NULL AND deleted = 0")
    Long sumDurationByMemberId(@Param("memberId") Long memberId);

    /**
     * 统计今日进场人次
     */
    @Select("SELECT COUNT(*) FROM access_record WHERE access_type = 1 " +
            "AND DATE(access_time) = CURDATE() AND deleted = 0")
    Long countTodayEntry();

    /**
     * 统计当前在场人数
     */
    @Select("SELECT COUNT(DISTINCT member_id) FROM access_record ar1 " +
            "WHERE ar1.access_type = 1 AND ar1.deleted = 0 " +
            "AND NOT EXISTS (SELECT 1 FROM access_record ar2 " +
            "WHERE ar2.member_id = ar1.member_id AND ar2.access_type = 2 " +
            "AND ar2.access_time > ar1.access_time AND ar2.deleted = 0)")
    Long countCurrentPeople();

    /**
     * 统计各设备的使用次数
     */
    @Select("SELECT device_name, COUNT(*) as count FROM access_record " +
            "WHERE access_type = 1 AND deleted = 0 GROUP BY device_id, device_name " +
            "ORDER BY count DESC")
    List<Map<String, Object>> countByDevice();

    /**
     * 统计各时段的进场人次
     */
    @Select("SELECT HOUR(access_time) as hour, COUNT(*) as count FROM access_record " +
            "WHERE access_type = 1 AND DATE(access_time) >= DATE_SUB(CURDATE(), INTERVAL #{days} DAY) " +
            "AND deleted = 0 GROUP BY HOUR(access_time) ORDER BY hour")
    List<Map<String, Object>> countByHour(@Param("days") Integer days);

    /**
     * 统计近期进场趋势
     */
    @Select("SELECT DATE(access_time) as date, COUNT(*) as count FROM access_record " +
            "WHERE access_type = 1 AND DATE(access_time) >= DATE_SUB(CURDATE(), INTERVAL #{days} DAY) " +
            "AND deleted = 0 GROUP BY DATE(access_time) ORDER BY date")
    List<Map<String, Object>> countRecentEntry(@Param("days") Integer days);

    /**
     * 统计今日收入
     */
    @Select("SELECT COALESCE(SUM(billing_amount), 0) FROM access_record " +
            "WHERE billing_status = 1 AND DATE(billing_time) = CURDATE() AND deleted = 0")
    BigDecimal sumTodayRevenue();

    /**
     * 统计本月收入
     */
    @Select("SELECT COALESCE(SUM(billing_amount), 0) FROM access_record " +
            "WHERE billing_status = 1 AND YEAR(billing_time) = YEAR(NOW()) " +
            "AND MONTH(billing_time) = MONTH(NOW()) AND deleted = 0")
    BigDecimal sumMonthRevenue();

    /**
     * 查询未计费的记录
     */
    @Select("SELECT * FROM access_record WHERE billing_status = 0 AND access_type = 2 " +
            "AND duration_minutes IS NOT NULL AND deleted = 0 ORDER BY access_time ASC")
    List<AccessRecord> findUnbilledRecords();

    /**
     * 查询异常记录
     */
    @Select("SELECT * FROM access_record WHERE is_abnormal = 1 AND process_status = 0 " +
            "AND deleted = 0 ORDER BY access_time DESC")
    List<AccessRecord> findAbnormalRecords();

    /**
     * 更新计费状态
     */
    @Update("UPDATE access_record SET billing_status = #{billingStatus}, " +
            "billing_amount = #{billingAmount}, billing_time = #{billingTime} " +
            "WHERE id = #{id}")
    int updateBillingStatus(@Param("id") Long id,
                           @Param("billingStatus") Integer billingStatus,
                           @Param("billingAmount") BigDecimal billingAmount,
                           @Param("billingTime") String billingTime);

    /**
     * 关联入场记录
     */
    @Update("UPDATE access_record SET entry_record_id = #{entryRecordId}, " +
            "duration_minutes = #{durationMinutes} WHERE id = #{id}")
    int linkEntryRecord(@Param("id") Long id,
                       @Param("entryRecordId") Long entryRecordId,
                       @Param("durationMinutes") Integer durationMinutes);

    /**
     * 标记异常记录
     */
    @Update("UPDATE access_record SET is_abnormal = 1, abnormal_reason = #{reason} " +
            "WHERE id = #{id}")
    int markAsAbnormal(@Param("id") Long id, @Param("reason") String reason);

    /**
     * 处理异常记录
     */
    @Update("UPDATE access_record SET process_status = 1, process_time = #{processTime}, " +
            "process_user_id = #{processUserId}, process_remark = #{processRemark} " +
            "WHERE id = #{id}")
    int processAbnormalRecord(@Param("id") Long id,
                             @Param("processTime") String processTime,
                             @Param("processUserId") Long processUserId,
                             @Param("processRemark") String processRemark);
} 