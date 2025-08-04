package com.blackpink.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blackpink.gym.entity.FitnessPlan;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 健身计划Mapper接口
 */
@Mapper
public interface FitnessPlanMapper extends BaseMapper<FitnessPlan> {

    /**
     * 分页查询健身计划（包含会员姓名）
     */
    @Select("SELECT fp.*, m.name as member_name FROM fitness_plan fp " +
            "LEFT JOIN member m ON fp.member_id = m.id " +
            "WHERE fp.deleted = 0 " +
            "AND (#{planName} IS NULL OR fp.plan_name LIKE CONCAT('%', #{planName}, '%')) " +
            "AND (#{memberName} IS NULL OR m.name LIKE CONCAT('%', #{memberName}, '%')) " +
            "AND (#{planType} IS NULL OR fp.plan_type = #{planType}) " +
            "AND (#{status} IS NULL OR fp.status = #{status}) " +
            "ORDER BY fp.create_time DESC")
    IPage<FitnessPlan> selectPageWithMember(Page<FitnessPlan> page,
                                          @Param("planName") String planName,
                                          @Param("memberName") String memberName,
                                          @Param("planType") String planType,
                                          @Param("status") String status);

    /**
     * 根据会员ID查询健身计划
     */
    @Select("SELECT fp.*, m.name as member_name FROM fitness_plan fp " +
            "LEFT JOIN member m ON fp.member_id = m.id " +
            "WHERE fp.member_id = #{memberId} AND fp.deleted = 0 " +
            "ORDER BY fp.create_time DESC")
    java.util.List<FitnessPlan> selectByMemberId(@Param("memberId") Long memberId);
} 