package com.blackpink.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blackpink.gym.entity.BodyMeasurement;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 体测记录Mapper接口
 */
@Mapper
public interface BodyMeasurementMapper extends BaseMapper<BodyMeasurement> {

    /**
     * 分页查询体测记录（包含会员信息）
     */
    @Select("SELECT bm.*, m.name as member_name, fp.plan_name as plan_name FROM body_measurement bm " +
            "LEFT JOIN member m ON bm.member_id = m.id " +
            "LEFT JOIN fitness_plan fp ON bm.plan_id = fp.id " +
            "WHERE bm.deleted = 0 " +
            "AND (#{memberName} IS NULL OR m.name LIKE CONCAT('%', #{memberName}, '%')) " +
            "AND (#{measurementType} IS NULL OR bm.measurement_type = #{measurementType}) " +
            "ORDER BY bm.measurement_date DESC, bm.create_time DESC")
    IPage<BodyMeasurement> selectPageWithMember(Page<BodyMeasurement> page,
                                              @Param("memberName") String memberName,
                                              @Param("measurementType") String measurementType);

    /**
     * 根据会员ID查询体测记录
     */
    @Select("SELECT bm.*, m.name as member_name, fp.plan_name as plan_name FROM body_measurement bm " +
            "LEFT JOIN member m ON bm.member_id = m.id " +
            "LEFT JOIN fitness_plan fp ON bm.plan_id = fp.id " +
            "WHERE bm.member_id = #{memberId} AND bm.deleted = 0 " +
            "ORDER BY bm.measurement_date DESC")
    java.util.List<BodyMeasurement> selectByMemberId(@Param("memberId") Long memberId);

    /**
     * 根据计划ID查询体测记录
     */
    @Select("SELECT bm.*, m.name as member_name, fp.plan_name as plan_name FROM body_measurement bm " +
            "LEFT JOIN member m ON bm.member_id = m.id " +
            "LEFT JOIN fitness_plan fp ON bm.plan_id = fp.id " +
            "WHERE bm.plan_id = #{planId} AND bm.deleted = 0 " +
            "ORDER BY bm.measurement_date DESC")
    java.util.List<BodyMeasurement> selectByPlanId(@Param("planId") Long planId);
} 