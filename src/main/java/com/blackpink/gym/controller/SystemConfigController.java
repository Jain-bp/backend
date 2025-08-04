package com.blackpink.gym.controller;

import com.blackpink.gym.common.Result;
import com.blackpink.gym.entity.SystemConfig;
import com.blackpink.gym.service.SystemConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 系统配置控制器
 */
@RestController
@RequestMapping("/system-config")
@CrossOrigin(origins = "*")
public class SystemConfigController {
    
    @Autowired
    private SystemConfigService systemConfigService;
    
    /**
     * 获取所有配置列表（管理端）
     */
    @GetMapping("/all")
    public Result<List<SystemConfig>> getAllConfigs() {
        try {
            List<SystemConfig> configs = systemConfigService.list();
            return Result.success(configs);
        } catch (Exception e) {
            return Result.error("获取配置列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据分类获取配置列表（管理端）
     */
    @GetMapping("/category/{category}")
    public Result<List<SystemConfig>> getConfigsByCategory(@PathVariable String category) {
        try {
            List<SystemConfig> configs = systemConfigService.getConfigsByCategory(category);
            return Result.success(configs);
        } catch (Exception e) {
            return Result.error("获取配置列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取业务配置列表（管理端）
     */
    @GetMapping("/business")
    public Result<List<SystemConfig>> getBusinessConfigs() {
        try {
            List<SystemConfig> configs = systemConfigService.getBusinessConfigs();
            return Result.success(configs);
        } catch (Exception e) {
            return Result.error("获取业务配置失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取计费相关配置（小程序端）
     */
    @GetMapping("/billing")
    public Result<Map<String, Object>> getBillingConfig() {
        try {
            Map<String, Object> billingConfig = systemConfigService.getBillingConfig();
            return Result.success(billingConfig);
        } catch (Exception e) {
            return Result.error("获取计费配置失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据配置键获取配置值
     */
    @GetMapping("/key/{configKey}")
    public Result<String> getConfigValue(@PathVariable String configKey) {
        try {
            String configValue = systemConfigService.getConfigValue(configKey);
            return Result.success(configValue);
        } catch (Exception e) {
            return Result.error("获取配置失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新配置（管理端）
     */
    @PutMapping("/{id}")
    public Result<String> updateConfig(@PathVariable Long id, @RequestBody SystemConfig config) {
        try {
            config.setId(id);
            boolean success = systemConfigService.updateById(config);
            if (success) {
                return Result.success("配置更新成功");
            } else {
                return Result.error("配置更新失败");
            }
        } catch (Exception e) {
            return Result.error("配置更新失败: " + e.getMessage());
        }
    }
    
    /**
     * 批量更新配置（管理端）
     */
    @PutMapping("/batch")
    public Result<String> updateConfigs(@RequestBody List<SystemConfig> configs) {
        try {
            boolean success = systemConfigService.updateBatchById(configs);
            if (success) {
                return Result.success("配置批量更新成功");
            } else {
                return Result.error("配置批量更新失败");
            }
        } catch (Exception e) {
            return Result.error("配置批量更新失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新计费配置（管理端）
     */
    @PutMapping("/billing")
    public Result<String> updateBillingConfig(@RequestBody Map<String, Object> billingConfig) {
        try {
            boolean success = systemConfigService.updateBillingConfig(billingConfig);
            if (success) {
                return Result.success("计费配置更新成功");
            } else {
                return Result.error("计费配置更新失败");
            }
        } catch (Exception e) {
            return Result.error("计费配置更新失败: " + e.getMessage());
        }
    }
    
    /**
     * 计算使用费用（小程序端）
     */
    @PostMapping("/calculate-fee")
    public Result<Map<String, Object>> calculateFee(@RequestBody Map<String, Object> request) {
        try {
            Integer minutes = Integer.valueOf(request.get("minutes").toString());
            Map<String, Object> result = systemConfigService.calculateFee(minutes);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("计算费用失败: " + e.getMessage());
        }
    }
    
    /**
     * 创建新配置（管理端）
     */
    @PostMapping
    public Result<String> createConfig(@RequestBody SystemConfig config) {
        try {
            boolean success = systemConfigService.save(config);
            if (success) {
                return Result.success("配置创建成功");
            } else {
                return Result.error("配置创建失败");
            }
        } catch (Exception e) {
            return Result.error("配置创建失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除配置（管理端）
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteConfig(@PathVariable Long id) {
        try {
            SystemConfig config = systemConfigService.getById(id);
            if (config != null && config.getIsSystem() == 1) {
                return Result.error("系统配置不能删除");
            }
            
            boolean success = systemConfigService.removeById(id);
            if (success) {
                return Result.success("配置删除成功");
            } else {
                return Result.error("配置删除失败");
            }
        } catch (Exception e) {
            return Result.error("配置删除失败: " + e.getMessage());
        }
    }
} 