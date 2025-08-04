package com.blackpink.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blackpink.gym.entity.Package;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 统一套餐Mapper接口
 */
@Mapper
public interface PackageMapper extends BaseMapper<Package> {
    
    /**
     * 根据套餐类型获取有效套餐列表
     */
    @Select("SELECT * FROM packages WHERE package_type = #{packageType} AND status = 1 ORDER BY sort_order ASC, create_time ASC")
    List<Package> selectByPackageType(String packageType);
    
    /**
     * 根据套餐类型和分类获取有效套餐列表
     */
    @Select("SELECT * FROM packages WHERE package_type = #{packageType} AND package_category = #{packageCategory} AND status = 1 ORDER BY sort_order ASC")
    List<Package> selectByTypeAndCategory(String packageType, String packageCategory);
    
    /**
     * 获取所有有效套餐列表
     */
    @Select("SELECT * FROM packages WHERE status = 1 ORDER BY package_type, sort_order ASC")
    List<Package> selectAllActive();
    
    /**
     * 获取推荐套餐列表
     */
    @Select("SELECT * FROM packages WHERE status = 1 AND is_recommended = 1 ORDER BY package_type, sort_order ASC")
    List<Package> selectRecommended();
} 