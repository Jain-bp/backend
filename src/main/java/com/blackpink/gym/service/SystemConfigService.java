package com.blackpink.gym.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.blackpink.gym.entity.SystemConfig;

import java.util.List;
import java.util.Map;

/**
 * 系统配置服务接口
 */
public interface SystemConfigService extends IService<SystemConfig> {
    
    /**
     * 根据分类获取配置列表
     */
    List<SystemConfig> getConfigsByCategory(String category);
    
    /**
     * 获取业务配置列表
     */
    List<SystemConfig> getBusinessConfigs();
    
    /**
     * 获取系统配置列表
     */
    List<SystemConfig> getSystemConfigs();
    
    /**
     * 根据配置键获取配置值
     */
    String getConfigValue(String configKey);
    
    /**
     * 根据配置键获取配置值（带默认值）
     */
    String getConfigValue(String configKey, String defaultValue);
    
    /**
     * 获取计费相关配置
     */
    Map<String, Object> getBillingConfig();
    
    /**
     * 更新计费配置
     */
    boolean updateBillingConfig(Map<String, Object> billingConfig);
    
    /**
     * 计算使用费用
     */
    Map<String, Object> calculateFee(Integer minutes);
    
    /**
     * 更新配置值
     */
    boolean updateConfigValue(String configKey, String configValue);
} 