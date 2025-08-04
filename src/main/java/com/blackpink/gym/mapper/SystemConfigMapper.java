package com.blackpink.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blackpink.gym.entity.SystemConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 系统配置Mapper接口
 */
@Mapper
public interface SystemConfigMapper extends BaseMapper<SystemConfig> {
    
    /**
     * 根据配置键获取配置
     */
    @Select("SELECT * FROM system_config WHERE config_key = #{configKey}")
    SystemConfig selectByConfigKey(String configKey);
    
    /**
     * 根据分类获取配置列表
     */
    @Select("SELECT * FROM system_config WHERE category = #{category} ORDER BY config_key ASC")
    List<SystemConfig> selectByCategory(String category);
    
    /**
     * 获取所有业务配置
     */
    @Select("SELECT * FROM system_config WHERE is_system = 0 ORDER BY category, config_key ASC")
    List<SystemConfig> selectBusinessConfigs();
    
    /**
     * 获取所有系统配置
     */
    @Select("SELECT * FROM system_config WHERE is_system = 1 ORDER BY category, config_key ASC")
    List<SystemConfig> selectSystemConfigs();
} 