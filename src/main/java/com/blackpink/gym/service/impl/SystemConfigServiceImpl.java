package com.blackpink.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.blackpink.gym.entity.SystemConfig;
import com.blackpink.gym.mapper.SystemConfigMapper;
import com.blackpink.gym.service.SystemConfigService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统配置服务实现类
 */
@Service
public class SystemConfigServiceImpl extends ServiceImpl<SystemConfigMapper, SystemConfig> implements SystemConfigService {

    @Override
    public List<SystemConfig> getConfigsByCategory(String category) {
        return baseMapper.selectByCategory(category);
    }

    @Override
    public List<SystemConfig> getBusinessConfigs() {
        return baseMapper.selectBusinessConfigs();
    }

    @Override
    public List<SystemConfig> getSystemConfigs() {
        return baseMapper.selectSystemConfigs();
    }

    @Override
    public String getConfigValue(String configKey) {
        SystemConfig config = baseMapper.selectByConfigKey(configKey);
        return config != null ? config.getConfigValue() : null;
    }

    @Override
    public String getConfigValue(String configKey, String defaultValue) {
        String value = getConfigValue(configKey);
        return value != null ? value : defaultValue;
    }

    @Override
    public Map<String, Object> getBillingConfig() {
        Map<String, Object> billingConfig = new HashMap<>();
        
        String perMinuteRate = getConfigValue("billing.per_minute_rate", "0.50");
        String minimumCharge = getConfigValue("billing.minimum_charge", "1.00");
        String freeMinutes = getConfigValue("billing.free_minutes", "5");
        
        billingConfig.put("perMinuteRate", new BigDecimal(perMinuteRate));
        billingConfig.put("minimumCharge", new BigDecimal(minimumCharge));
        billingConfig.put("freeMinutes", Integer.valueOf(freeMinutes));
        
        return billingConfig;
    }

    @Override
    public boolean updateBillingConfig(Map<String, Object> billingConfig) {
        try {
            if (billingConfig.containsKey("perMinuteRate")) {
                updateConfigValue("billing.per_minute_rate", billingConfig.get("perMinuteRate").toString());
            }
            if (billingConfig.containsKey("minimumCharge")) {
                updateConfigValue("billing.minimum_charge", billingConfig.get("minimumCharge").toString());
            }
            if (billingConfig.containsKey("freeMinutes")) {
                updateConfigValue("billing.free_minutes", billingConfig.get("freeMinutes").toString());
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public Map<String, Object> calculateFee(Integer minutes) {
        Map<String, Object> result = new HashMap<>();
        
        Map<String, Object> billingConfig = getBillingConfig();
        BigDecimal perMinuteRate = (BigDecimal) billingConfig.get("perMinuteRate");
        BigDecimal minimumCharge = (BigDecimal) billingConfig.get("minimumCharge");
        Integer freeMinutes = (Integer) billingConfig.get("freeMinutes");
        
        // 计算实际计费分钟数
        int billableMinutes = Math.max(0, minutes - freeMinutes);
        
        // 计算费用
        BigDecimal totalFee = perMinuteRate.multiply(new BigDecimal(billableMinutes));
        
        // 应用最低消费
        if (billableMinutes > 0 && totalFee.compareTo(minimumCharge) < 0) {
            totalFee = minimumCharge;
        }
        
        // 保留两位小数
        totalFee = totalFee.setScale(2, RoundingMode.HALF_UP);
        
        result.put("totalMinutes", minutes);
        result.put("freeMinutes", freeMinutes);
        result.put("billableMinutes", billableMinutes);
        result.put("perMinuteRate", perMinuteRate);
        result.put("minimumCharge", minimumCharge);
        result.put("totalFee", totalFee);
        
        return result;
    }

    @Override
    public boolean updateConfigValue(String configKey, String configValue) {
        SystemConfig config = baseMapper.selectByConfigKey(configKey);
        if (config != null) {
            config.setConfigValue(configValue);
            config.setUpdateTime(LocalDateTime.now());
            return updateById(config);
        } else {
            // 创建新配置
            SystemConfig newConfig = new SystemConfig();
            newConfig.setConfigKey(configKey);
            newConfig.setConfigValue(configValue);
            newConfig.setConfigType("STRING");
            newConfig.setCategory("GENERAL");
            newConfig.setIsSystem(0);
            newConfig.setCreateTime(LocalDateTime.now());
            newConfig.setUpdateTime(LocalDateTime.now());
            return save(newConfig);
        }
    }
} 