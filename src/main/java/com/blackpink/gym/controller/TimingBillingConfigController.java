package com.blackpink.gym.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blackpink.gym.common.Result;
import com.blackpink.gym.entity.TimingBillingConfig;
import com.blackpink.gym.service.TimingBillingConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 计时收费配置控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/timing-billing-config")
@RequiredArgsConstructor
public class TimingBillingConfigController {

    private final TimingBillingConfigService timingBillingConfigService;

    /**
     * 分页查询计时收费配置
     */
    @GetMapping("/page")
    public Result<Page<TimingBillingConfig>> getConfigPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String configName,
            @RequestParam(required = false) Integer status) {
        
        Page<TimingBillingConfig> page = new Page<>(current, size);
        LambdaQueryWrapper<TimingBillingConfig> wrapper = new LambdaQueryWrapper<>();
        
        if (configName != null && !configName.trim().isEmpty()) {
            wrapper.like(TimingBillingConfig::getConfigName, configName);
        }
        if (status != null) {
            wrapper.eq(TimingBillingConfig::getStatus, status);
        }
        
        wrapper.orderByDesc(TimingBillingConfig::getCreateTime);
        
        Page<TimingBillingConfig> result = timingBillingConfigService.page(page, wrapper);
        return Result.success(result);
    }

    /**
     * 获取当前生效的配置
     */
    @GetMapping("/current")
    public Result<TimingBillingConfig> getCurrentConfig() {
        TimingBillingConfig config = timingBillingConfigService.getCurrentEffectiveConfig();
        return Result.success(config);
    }

    /**
     * 获取当前每分钟价格
     */
    @GetMapping("/current-price")
    public Result<Map<String, Object>> getCurrentPrice() {
        BigDecimal pricePerMinute = timingBillingConfigService.getCurrentPricePerMinute();
        TimingBillingConfig config = timingBillingConfigService.getCurrentEffectiveConfig();
        
        Map<String, Object> result = new HashMap<>();
        result.put("pricePerMinute", pricePerMinute);
        result.put("configName", config != null ? config.getConfigName() : "默认配置");
        result.put("minimumMinutes", config != null ? config.getMinimumMinutes() : 0);
        result.put("minimumAmount", config != null ? config.getMinimumAmount() : BigDecimal.ZERO);
        
        return Result.success(result);
    }

    /**
     * 计算指定分钟数的费用
     */
    @GetMapping("/calculate")
    public Result<Map<String, Object>> calculateCost(@RequestParam Integer minutes) {
        BigDecimal cost = timingBillingConfigService.calculateTimingCost(minutes);
        
        Map<String, Object> result = new HashMap<>();
        result.put("minutes", minutes);
        result.put("cost", cost);
        result.put("pricePerMinute", timingBillingConfigService.getCurrentPricePerMinute());
        
        return Result.success(result);
    }

    /**
     * 创建新的计时收费配置
     */
    @PostMapping
    public Result<String> createConfig(@RequestBody TimingBillingConfig config) {
        try {
            config.setCreatedBy(1L); // TODO: 从当前用户上下文获取
            config.setCreateTime(LocalDateTime.now());
            config.setUpdateTime(LocalDateTime.now());
            
            boolean success = timingBillingConfigService.save(config);
            if (success) {
                log.info("创建计时收费配置成功: {}", config.getConfigName());
                return Result.success("创建成功");
            } else {
                return Result.error("创建失败");
            }
        } catch (Exception e) {
            log.error("创建计时收费配置失败", e);
            return Result.error("创建失败: " + e.getMessage());
        }
    }

    /**
     * 更新计时收费配置
     */
    @PutMapping("/{id}")
    public Result<String> updateConfig(@PathVariable Long id, @RequestBody TimingBillingConfig config) {
        try {
            config.setId(id);
            config.setUpdatedBy(1L); // TODO: 从当前用户上下文获取
            config.setUpdateTime(LocalDateTime.now());
            
            boolean success = timingBillingConfigService.updateById(config);
            if (success) {
                log.info("更新计时收费配置成功: {}", config.getConfigName());
                return Result.success("更新成功");
            } else {
                return Result.error("更新失败");
            }
        } catch (Exception e) {
            log.error("更新计时收费配置失败", e);
            return Result.error("更新失败: " + e.getMessage());
        }
    }

    /**
     * 启用指定配置（停用其他所有配置）
     */
    @PutMapping("/{id}/activate")
    public Result<String> activateConfig(@PathVariable Long id) {
        try {
            TimingBillingConfig config = timingBillingConfigService.getById(id);
            if (config == null) {
                return Result.error("配置不存在");
            }
            
            boolean success = timingBillingConfigService.switchToNewConfig(config);
            if (success) {
                log.info("启用计时收费配置成功: {}", config.getConfigName());
                return Result.success("启用成功");
            } else {
                return Result.error("启用失败");
            }
        } catch (Exception e) {
            log.error("启用计时收费配置失败", e);
            return Result.error("启用失败: " + e.getMessage());
        }
    }

    /**
     * 停用配置
     */
    @PutMapping("/{id}/deactivate")
    public Result<String> deactivateConfig(@PathVariable Long id) {
        try {
            TimingBillingConfig config = new TimingBillingConfig();
            config.setId(id);
            config.setStatus(0);
            config.setUpdateTime(LocalDateTime.now());
            config.setUpdatedBy(1L); // TODO: 从当前用户上下文获取
            
            boolean success = timingBillingConfigService.updateById(config);
            if (success) {
                log.info("停用计时收费配置成功: id={}", id);
                return Result.success("停用成功");
            } else {
                return Result.error("停用失败");
            }
        } catch (Exception e) {
            log.error("停用计时收费配置失败", e);
            return Result.error("停用失败: " + e.getMessage());
        }
    }

    /**
     * 删除配置
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteConfig(@PathVariable Long id) {
        try {
            // 检查是否为当前生效配置
            TimingBillingConfig currentConfig = timingBillingConfigService.getCurrentEffectiveConfig();
            if (currentConfig != null && currentConfig.getId().equals(id)) {
                return Result.error("不能删除当前生效的配置");
            }
            
            boolean success = timingBillingConfigService.removeById(id);
            if (success) {
                log.info("删除计时收费配置成功: id={}", id);
                return Result.success("删除成功");
            } else {
                return Result.error("删除失败");
            }
        } catch (Exception e) {
            log.error("删除计时收费配置失败", e);
            return Result.error("删除失败: " + e.getMessage());
        }
    }
}