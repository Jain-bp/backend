package com.blackpink.gym.config;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.springframework.context.annotation.Configuration;

/**
 * 权限配置类
 */
@Configuration
public class PermissionConfig {

    /**
     * 角色权限映射
     */
    private static final Map<String, Set<String>> ROLE_PERMISSIONS = new HashMap<>();

    static {
        // 超级管理员权限
        Set<String> superAdminPermissions = new HashSet<>();
        superAdminPermissions.add("admin:create");
        superAdminPermissions.add("admin:update");
        superAdminPermissions.add("admin:delete");
        superAdminPermissions.add("admin:view");
        superAdminPermissions.add("admin:reset-password");
        superAdminPermissions.add("admin:toggle-status");
        superAdminPermissions.add("member:*");
        superAdminPermissions.add("recharge:*");
        superAdminPermissions.add("statistics:*");
        superAdminPermissions.add("fitness:*");
        superAdminPermissions.add("device:*");
        ROLE_PERMISSIONS.put("SUPER_ADMIN", superAdminPermissions);

        // 管理员权限
        Set<String> adminPermissions = new HashSet<>();
        adminPermissions.add("admin:view");
        adminPermissions.add("admin:update"); // 只能修改自己的信息
        adminPermissions.add("member:*");
        adminPermissions.add("recharge:*");
        adminPermissions.add("statistics:view");
        adminPermissions.add("fitness:*");
        adminPermissions.add("device:*");
        ROLE_PERMISSIONS.put("ADMIN", adminPermissions);

        // 员工权限
        Set<String> staffPermissions = new HashSet<>();
        staffPermissions.add("member:view");
        staffPermissions.add("member:create");
        staffPermissions.add("member:update");
        staffPermissions.add("recharge:view");
        staffPermissions.add("recharge:create");
        staffPermissions.add("fitness:view");
        staffPermissions.add("device:view");
        ROLE_PERMISSIONS.put("STAFF", staffPermissions);
    }

    /**
     * 检查角色是否有指定权限
     */
    public static boolean hasPermission(String role, String permission) {
        Set<String> permissions = ROLE_PERMISSIONS.get(role);
        if (permissions == null) {
            return false;
        }

        // 检查通配符权限
        String[] parts = permission.split(":");
        if (parts.length == 2) {
            String module = parts[0];
            String action = parts[1];
            
            // 检查模块通配符权限
            if (permissions.contains(module + ":*")) {
                return true;
            }
        }

        return permissions.contains(permission);
    }

    /**
     * 获取角色的所有权限
     */
    public static Set<String> getRolePermissions(String role) {
        return ROLE_PERMISSIONS.getOrDefault(role, new HashSet<>());
    }

    /**
     * 检查是否可以操作指定角色的用户
     */
    public static boolean canManageRole(String operatorRole, String targetRole) {
        // 超级管理员可以管理所有角色
        if ("SUPER_ADMIN".equals(operatorRole)) {
            return true;
        }
        
        // 管理员不能管理超级管理员和其他管理员
        if ("ADMIN".equals(operatorRole)) {
            return "STAFF".equals(targetRole);
        }
        
        // 员工不能管理任何人
        return false;
    }
} 