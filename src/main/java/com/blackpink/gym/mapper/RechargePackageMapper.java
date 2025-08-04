package com.blackpink.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blackpink.gym.entity.RechargePackage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 充值套餐Mapper接口
 */
@Mapper
public interface RechargePackageMapper extends BaseMapper<RechargePackage> {

    /**
     * 根据平台和状态查询套餐列表
     */
    @Select("SELECT * FROM recharge_package " +
            "WHERE deleted = 0 AND status = 1 " +
            "AND (platform = #{platform} OR platform = 'ALL') " +
            "ORDER BY sort_order ASC, create_time DESC")
    List<RechargePackage> selectByPlatform(@Param("platform") String platform);

    /**
     * 根据类型查询套餐列表
     */
    @Select("SELECT * FROM recharge_package " +
            "WHERE deleted = 0 AND status = 1 AND type = #{type} " +
            "ORDER BY sort_order ASC, create_time DESC")
    List<RechargePackage> selectByType(@Param("type") String type);

    /**
     * 查询推荐套餐
     */
    @Select("SELECT * FROM recharge_package " +
            "WHERE deleted = 0 AND status = 1 AND is_recommended = 1 " +
            "AND (platform = #{platform} OR platform = 'ALL') " +
            "ORDER BY sort_order ASC, create_time DESC")
    List<RechargePackage> selectRecommended(@Param("platform") String platform);

    /**
     * 查询热门套餐
     */
    @Select("SELECT * FROM recharge_package " +
            "WHERE deleted = 0 AND status = 1 AND is_popular = 1 " +
            "AND (platform = #{platform} OR platform = 'ALL') " +
            "ORDER BY sort_order ASC, create_time DESC")
    List<RechargePackage> selectPopular(@Param("platform") String platform);
} 