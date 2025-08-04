package com.blackpink.gym.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.blackpink.gym.entity.TimingBillingConfig;

import java.math.BigDecimal;

/**
 * 计时收费配置服务接口
 */
public interface TimingBillingConfigService extends IService<TimingBillingConfig> {

    /**
     * 获取当前生效的计时收费配置
     */
    TimingBillingConfig getCurrentEffectiveConfig();

    /**
     * 获取当前每分钟价格
     */
    BigDecimal getCurrentPricePerMinute();

    /**
     * 计算指定分钟数的费用
     */
    BigDecimal calculateTimingCost(Integer minutes);

    /**
     * 创建或更新计时收费配置
     */
    boolean saveOrUpdateConfig(TimingBillingConfig config);

    /**
     * 停用所有配置并启用新配置
     */
    boolean switchToNewConfig(TimingBillingConfig newConfig);
}