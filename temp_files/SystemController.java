package com.blackpink.gym.controller;

import com.blackpink.gym.common.Result;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * 系统管理控制器
 */
@RestController
@RequestMapping("/system")
@CrossOrigin(origins = "*")
public class SystemController {

    /**
     * 获取系统配置
     */
    @GetMapping("/config")
    public Result<Map<String, Object>> getSystemConfig() {
        try {
            Map<String, Object> config = Map.of(
                "gymName", "BlackPink 24H健身房",
                "version", "1.0.0",
                "theme", "blackpink",
                "businessHours", "24小时营业",
                "contactPhone", "400-BLACKPINK",
                "address", "K-POP Avenue, Seoul",
                "maxMembers", 10000,
                "supportedPayments", List.of("CASH", "ALIPAY", "WECHAT", "CARD")
            );
            return Result.success(config);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取充值套餐列表
     */
    @GetMapping("/packages")
    public Result<List<Map<String, Object>>> getRechargePackages() {
        try {
            List<Map<String, Object>> packages = List.of(
                Map.of(
                    "type", "MINUTE",
                    "name", "按分钟计费",
                    "description", "灵活计费，适合偶尔健身",
                    "price", 0.5,
                    "unit", "元/分钟",
                    "popular", false
                ),
                Map.of(
                    "type", "WEEK",
                    "name", "周卡",
                    "description", "7天有效期",
                    "price", 99.0,
                    "unit", "元/周",
                    "popular", false
                ),
                Map.of(
                    "type", "MONTH",
                    "name", "月卡",
                    "description", "30天有效期",
                    "price", 299.0,
                    "unit", "元/月",
                    "popular", true
                ),
                Map.of(
                    "type", "YEAR",
                    "name", "年卡",
                    "description", "365天有效期",
                    "price", 2999.0,
                    "unit", "元/年",
                    "popular", false
                )
            );
            return Result.success(packages);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取支付方式列表
     */
    @GetMapping("/payment-methods")
    public Result<List<Map<String, Object>>> getPaymentMethods() {
        try {
            List<Map<String, Object>> methods = List.of(
                Map.of("code", "CASH", "name", "现金支付", "icon", "cash"),
                Map.of("code", "ALIPAY", "name", "支付宝", "icon", "alipay"),
                Map.of("code", "WECHAT", "name", "微信支付", "icon", "wechat"),
                Map.of("code", "CARD", "name", "银行卡", "icon", "card")
            );
            return Result.success(methods);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取会员状态选项
     */
    @GetMapping("/member-status")
    public Result<List<Map<String, Object>>> getMemberStatusOptions() {
        try {
            List<Map<String, Object>> options = List.of(
                Map.of("value", 0, "label", "禁用", "color", "danger"),
                Map.of("value", 1, "label", "正常", "color", "success"),
                Map.of("value", 2, "label", "过期", "color", "warning")
            );
            return Result.success(options);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取管理员角色选项
     */
    @GetMapping("/admin-roles")
    public Result<List<Map<String, Object>>> getAdminRoles() {
        try {
            List<Map<String, Object>> roles = List.of(
                Map.of("value", "SUPER_ADMIN", "label", "超级管理员", "permissions", List.of("*")),
                Map.of("value", "ADMIN", "label", "管理员", "permissions", List.of("member:*", "recharge:*", "statistics:read")),
                Map.of("value", "STAFF", "label", "员工", "permissions", List.of("member:read", "recharge:create"))
            );
            return Result.success(roles);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 系统健康检查
     */
    @GetMapping("/health")
    public Result<Map<String, Object>> systemHealth() {
        try {
            Map<String, Object> health = Map.of(
                "status", "UP",
                "timestamp", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                "services", Map.of(
                    "database", "UP",
                    "redis", "UP",
                    "application", "UP"
                ),
                "version", "1.0.0",
                "uptime", "24h"
            );
            return Result.success(health);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取字典数据
     */
    @GetMapping("/dictionaries")
    public Result<Map<String, List<Map<String, Object>>>> getDictionaries() {
        try {
            Map<String, List<Map<String, Object>>> dictionaries = Map.of(
                "membershipTypes", List.of(
                    Map.of("value", "MINUTE", "label", "按分钟"),
                    Map.of("value", "WEEK", "label", "周卡"),
                    Map.of("value", "MONTH", "label", "月卡"),
                    Map.of("value", "YEAR", "label", "年卡")
                ),
                "genders", List.of(
                    Map.of("value", 0, "label", "女"),
                    Map.of("value", 1, "label", "男")
                ),
                "paymentMethods", List.of(
                    Map.of("value", "CASH", "label", "现金"),
                    Map.of("value", "ALIPAY", "label", "支付宝"),
                    Map.of("value", "WECHAT", "label", "微信"),
                    Map.of("value", "CARD", "label", "银行卡")
                )
            );
            return Result.success(dictionaries);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取BlackPink主题配置
     */
    @GetMapping("/theme")
    public Result<Map<String, Object>> getThemeConfig() {
        try {
            Map<String, Object> theme = Map.of(
                "name", "BlackPink",
                "primaryColor", "#FF69B4",
                "secondaryColor", "#FFB6C1",
                "accentColor", "#FF1493",
                "backgroundGradient", "linear-gradient(135deg, #FF69B4 0%, #FF1493 100%)",
                "logo", "/logo/blackpink-logo.png",
                "members", List.of(
                    Map.of("name", "Jennie", "position", "Main Rapper", "color", "#FF69B4"),
                    Map.of("name", "Lisa", "position", "Main Dancer", "color", "#FFD700"),
                    Map.of("name", "Rosé", "position", "Main Vocalist", "color", "#FF1493"),
                    Map.of("name", "Jisoo", "position", "Lead Vocalist", "color", "#DDA0DD")
                )
            );
            return Result.success(theme);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
} 