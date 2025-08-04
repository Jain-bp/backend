package com.blackpink.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blackpink.gym.entity.DeviceDirectionConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 设备方向配置Mapper接口
 */
@Mapper
public interface DeviceDirectionConfigMapper extends BaseMapper<DeviceDirectionConfig> {

    /**
     * 根据设备ID查询方向配置
     */
    @Select("SELECT * FROM device_direction_config WHERE device_id = #{deviceId} AND enabled = 1")
    DeviceDirectionConfig selectByDeviceId(@Param("deviceId") Long deviceId);
} 