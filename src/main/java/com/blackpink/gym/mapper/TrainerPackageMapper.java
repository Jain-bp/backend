package com.blackpink.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blackpink.gym.entity.TrainerPackage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 私教套餐Mapper接口
 */
@Mapper
public interface TrainerPackageMapper extends BaseMapper<TrainerPackage> {
    
    /**
     * 获取有效的私教套餐列表
     */
    @Select("SELECT * FROM trainer_packages WHERE status = 1 ORDER BY sort_order ASC, create_time ASC")
    List<TrainerPackage> selectActivePackages();
    
    /**
     * 根据套餐类型获取套餐列表
     */
    @Select("SELECT * FROM trainer_packages WHERE package_type = #{packageType} AND status = 1 ORDER BY sort_order ASC")
    List<TrainerPackage> selectByPackageType(String packageType);
} 