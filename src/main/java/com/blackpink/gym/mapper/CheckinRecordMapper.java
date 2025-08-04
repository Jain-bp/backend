package com.blackpink.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blackpink.gym.entity.CheckinRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 签到记录Mapper接口
 */
@Mapper
public interface CheckinRecordMapper extends BaseMapper<CheckinRecord> {
    
    /**
     * 查询会员今日是否已签到
     */
    @Select("SELECT COUNT(*) FROM checkin_record WHERE member_id = #{memberId} " +
            "AND DATE(checkin_time) = CURDATE() AND status = 1 AND deleted = 0")
    int countTodayCheckin(@Param("memberId") Long memberId);
    
    /**
     * 查询今日总签到数
     */
    @Select("SELECT COUNT(*) FROM checkin_record WHERE DATE(checkin_time) = CURDATE() " +
            "AND status = 1 AND deleted = 0")
    int countTodayCheckinTotal();
    
    /**
     * 查询今日签到统计
     */
    @Select("SELECT " +
            "COUNT(*) as totalCheckins, " +
            "SUM(CASE WHEN checkin_type = 'FACE' THEN 1 ELSE 0 END) as faceCheckins, " +
            "SUM(CASE WHEN checkin_type = 'NORMAL' THEN 1 ELSE 0 END) as normalCheckins " +
            "FROM checkin_record WHERE DATE(checkin_time) = CURDATE() AND status = 1 AND deleted = 0")
    Map<String, Object> getTodayStats();
    
    /**
     * 查询会员最近签到记录
     */
    @Select("SELECT * FROM checkin_record WHERE member_id = #{memberId} AND deleted = 0 " +
            "ORDER BY checkin_time DESC LIMIT #{limit}")
    List<CheckinRecord> selectRecentByMemberId(@Param("memberId") Long memberId, @Param("limit") Integer limit);
    
    /**
     * 查询指定时间范围内的签到统计
     */
    @Select("SELECT DATE(checkin_time) as date, COUNT(*) as count " +
            "FROM checkin_record WHERE checkin_time BETWEEN #{startTime} AND #{endTime} " +
            "AND status = 1 AND deleted = 0 GROUP BY DATE(checkin_time) ORDER BY date")
    List<Map<String, Object>> getCheckinStatsByDateRange(@Param("startTime") LocalDateTime startTime, 
                                                         @Param("endTime") LocalDateTime endTime);
    
    /**
     * 查询签到类型统计
     */
    @Select("SELECT checkin_type, COUNT(*) as count FROM checkin_record " +
            "WHERE DATE(checkin_time) = CURDATE() AND status = 1 AND deleted = 0 " +
            "GROUP BY checkin_type")
    List<Map<String, Object>> getCheckinTypeStats();
} 