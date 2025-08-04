package com.blackpink.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blackpink.gym.entity.MemberEntryExitRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 用户进出场记录Mapper接口
 */
@Mapper
public interface MemberEntryExitRecordMapper extends BaseMapper<MemberEntryExitRecord> {

    /**
     * 分页查询进出场记录（简化版本，避免XML格式问题）
     */
    @Select("SELECT * FROM member_entry_exit_records ORDER BY record_time DESC")
    IPage<MemberEntryExitRecord> selectPageWithConditions(Page<MemberEntryExitRecord> page);

    /**
     * 根据会员编号查询记录
     */
    @Select("SELECT * FROM member_entry_exit_records WHERE member_no = #{memberNo} ORDER BY record_time DESC")
    List<MemberEntryExitRecord> selectByMemberNo(@Param("memberNo") String memberNo);

    /**
     * 获取会员最后一次进场记录（未出场）
     */
    @Select("SELECT * FROM member_entry_exit_records " +
            "WHERE member_no = #{memberNo} AND record_type = 'ENTRY' " +
            "AND identify_result = 'SUCCESS' " +
            "ORDER BY record_time DESC LIMIT 1")
    MemberEntryExitRecord selectLastEntryRecord(@Param("memberNo") String memberNo);

    /**
     * 统计指定时间段内的进出场次数
     */
    @Select("SELECT " +
            "COUNT(CASE WHEN record_type = 'ENTRY' AND identify_result = 'SUCCESS' THEN 1 END) as entryCount, " +
            "COUNT(CASE WHEN record_type = 'EXIT' AND identify_result = 'SUCCESS' THEN 1 END) as exitCount " +
            "FROM member_entry_exit_records " +
            "WHERE record_time BETWEEN #{startTime} AND #{endTime}")
    Map<String, Object> selectEntryExitStatistics(@Param("startTime") LocalDateTime startTime,
                                                  @Param("endTime") LocalDateTime endTime);

    /**
     * 获取当前在场人数
     */
    @Select("SELECT COUNT(DISTINCT member_no) FROM member_entry_exit_records " +
            "WHERE record_type = 'ENTRY' AND identify_result = 'SUCCESS' " +
            "AND record_time > COALESCE(" +
            "  (SELECT MAX(record_time) FROM member_entry_exit_records sub " +
            "   WHERE sub.member_no = member_entry_exit_records.member_no " +
            "   AND record_type = 'EXIT' AND identify_result = 'SUCCESS'), '1900-01-01 00:00:00'" +
            ")")
    Integer selectCurrentPresentCount();

    /**
     * 根据时间范围查询记录
     */
    @Select("SELECT * FROM member_entry_exit_records " +
            "WHERE record_time BETWEEN #{startTime} AND #{endTime} " +
            "ORDER BY record_time DESC")
    List<MemberEntryExitRecord> selectByTimeRange(@Param("startTime") LocalDateTime startTime,
                                                  @Param("endTime") LocalDateTime endTime);

    /**
     * 获取会员的进出场统计（简化版本）
     */
    @Select("SELECT " +
            "member_no, " +
            "member_name, " +
            "COUNT(CASE WHEN record_type = 'ENTRY' AND identify_result = 'SUCCESS' THEN 1 END) as entryCount, " +
            "COUNT(CASE WHEN record_type = 'EXIT' AND identify_result = 'SUCCESS' THEN 1 END) as exitCount, " +
            "COALESCE(SUM(duration_minutes), 0) as totalDurationMinutes, " +
            "COALESCE(SUM(billing_amount), 0) as totalBillingAmount " +
            "FROM member_entry_exit_records " +
            "WHERE record_time BETWEEN #{startTime} AND #{endTime} " +
            "GROUP BY member_no, member_name " +
            "ORDER BY entryCount DESC")
    List<Map<String, Object>> selectMemberStatistics(@Param("startTime") LocalDateTime startTime,
                                                     @Param("endTime") LocalDateTime endTime);

    /**
     * 根据会员编号获取统计信息
     */
    @Select("SELECT " +
            "member_no, " +
            "member_name, " +
            "COUNT(CASE WHEN record_type = 'ENTRY' AND identify_result = 'SUCCESS' THEN 1 END) as entryCount, " +
            "COUNT(CASE WHEN record_type = 'EXIT' AND identify_result = 'SUCCESS' THEN 1 END) as exitCount, " +
            "COALESCE(SUM(duration_minutes), 0) as totalDurationMinutes, " +
            "COALESCE(SUM(billing_amount), 0) as totalBillingAmount " +
            "FROM member_entry_exit_records " +
            "WHERE member_no = #{memberNo} AND record_time BETWEEN #{startTime} AND #{endTime} " +
            "GROUP BY member_no, member_name")
    Map<String, Object> selectMemberStatisticsByMemberNo(@Param("memberNo") String memberNo,
                                                         @Param("startTime") LocalDateTime startTime,
                                                         @Param("endTime") LocalDateTime endTime);
} 