package com.blackpink.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blackpink.gym.entity.TimingBillingConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 计时收费配置Mapper接口
 */
@Mapper
public interface TimingBillingConfigMapper extends BaseMapper<TimingBillingConfig> {

    /**
     * 获取当前生效的计时收费配置
     */
    @Select("SELECT * FROM timing_billing_config " +
            "WHERE status = 1 AND deleted = 0 " +
            "AND (effective_start_time IS NULL OR effective_start_time <= NOW()) " +
            "AND (effective_end_time IS NULL OR effective_end_time >= NOW()) " +
            "ORDER BY create_time DESC LIMIT 1")
    TimingBillingConfig getCurrentEffectiveConfig();
}