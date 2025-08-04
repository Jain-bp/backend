package com.blackpink.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.blackpink.gym.entity.TimingBillingConfig;
import com.blackpink.gym.mapper.TimingBillingConfigMapper;
import com.blackpink.gym.service.TimingBillingConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 计时收费配置服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TimingBillingConfigServiceImpl extends ServiceImpl<TimingBillingConfigMapper, TimingBillingConfig>
        implements TimingBillingConfigService {

    private final TimingBillingConfigMapper timingBillingConfigMapper;

    @Override
    public TimingBillingConfig getCurrentEffectiveConfig() {
        return timingBillingConfigMapper.getCurrentEffectiveConfig();
    }

    @Override
    public BigDecimal getCurrentPricePerMinute() {
        TimingBillingConfig config = getCurrentEffectiveConfig();
        if (config != null && config.getPricePerMinute() != null) {
            return config.getPricePerMinute();
        }
        
        // 默认价格：0.5元/分钟
        log.warn("未找到有效的计时收费配置，使用默认价格：0.5元/分钟");
        return new BigDecimal("0.5");
    }

    @Override
    public BigDecimal calculateTimingCost(Integer minutes) {
        if (minutes == null || minutes <= 0) {
            return BigDecimal.ZERO;
        }

        TimingBillingConfig config = getCurrentEffectiveConfig();
        BigDecimal pricePerMinute = getCurrentPricePerMinute();
        BigDecimal totalCost = pricePerMinute.multiply(new BigDecimal(minutes));

        // 检查最低消费
        if (config != null) {
            // 检查最低消费时间
            if (config.getMinimumMinutes() != null && minutes < config.getMinimumMinutes()) {
                totalCost = pricePerMinute.multiply(new BigDecimal(config.getMinimumMinutes()));
            }
            
            // 检查最低消费金额
            if (config.getMinimumAmount() != null && totalCost.compareTo(config.getMinimumAmount()) < 0) {
                totalCost = config.getMinimumAmount();
            }
        }

        return totalCost;
    }

    @Override
    @Transactional
    public boolean saveOrUpdateConfig(TimingBillingConfig config) {
        if (config.getId() == null) {
            // 新增配置
            config.setCreateTime(LocalDateTime.now());
            config.setUpdateTime(LocalDateTime.now());
            return save(config);
        } else {
            // 更新配置
            config.setUpdateTime(LocalDateTime.now());
            return updateById(config);
        }
    }

    @Override
    @Transactional
    public boolean switchToNewConfig(TimingBillingConfig newConfig) {
        try {
            // 1. 停用所有现有配置
            LambdaUpdateWrapper<TimingBillingConfig> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.set(TimingBillingConfig::getStatus, 0)
                        .set(TimingBillingConfig::getUpdateTime, LocalDateTime.now())
                        .eq(TimingBillingConfig::getStatus, 1)
                        .eq(TimingBillingConfig::getDeleted, 0);
            
            update(updateWrapper);
            
            // 2. 启用新配置
            newConfig.setStatus(1);
            newConfig.setEffectiveStartTime(LocalDateTime.now());
            
            return saveOrUpdateConfig(newConfig);
            
        } catch (Exception e) {
            log.error("切换计时收费配置失败", e);
            throw new RuntimeException("切换计时收费配置失败: " + e.getMessage());
        }
    }
}