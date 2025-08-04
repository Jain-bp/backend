package com.blackpink.gym.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.blackpink.gym.annotation.OperationLog;
import com.blackpink.gym.annotation.RequirePermission;
import com.blackpink.gym.common.Result;
import com.blackpink.gym.entity.Admin;
import com.blackpink.gym.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 管理员控制器
 */
@RestController
@RequestMapping("/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    @Autowired
    private AdminService adminService;

    /**
     * 分页查询管理员列表
     */
    @GetMapping("/page")
    @RequirePermission(value = "admin:view", description = "查看管理员列表")
    public Result<IPage<Admin>> getAdminPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String realName,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Integer status) {
        
        IPage<Admin> page = adminService.getAdminPage(current, size, username, realName, role, status);
        return Result.success(page);
    }

    /**
     * 创建管理员
     */
    @PostMapping
    @RequirePermission(value = "admin:create", description = "创建管理员")
    @OperationLog(type = "CREATE", description = "创建管理员", targetType = "ADMIN")
    public Result<String> createAdmin(@RequestBody Admin admin) {
        try {
            boolean success = adminService.createAdmin(admin);
            return success ? Result.success("创建成功") : Result.error("创建失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新管理员信息
     */
    @PutMapping("/{id}")
    @RequirePermission(value = "admin:update", description = "更新管理员信息")
    @OperationLog(type = "UPDATE", description = "更新管理员信息", targetType = "ADMIN")
    public Result<String> updateAdmin(@PathVariable Long id, @RequestBody Admin admin) {
        try {
            admin.setId(id);
            boolean success = adminService.updateAdmin(admin);
            return success ? Result.success("更新成功") : Result.error("更新失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除管理员
     */
    @DeleteMapping("/{id}")
    @RequirePermission(value = "admin:delete", description = "删除管理员")
    @OperationLog(type = "DELETE", description = "删除管理员", targetType = "ADMIN")
    public Result<String> deleteAdmin(@PathVariable Long id) {
        try {
            boolean success = adminService.deleteAdmin(id);
            return success ? Result.success("删除成功") : Result.error("删除失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 重置密码
     */
    @PostMapping("/{id}/reset-password")
    @RequirePermission(value = "admin:reset-password", description = "重置管理员密码")
    @OperationLog(type = "RESET_PASSWORD", description = "重置管理员密码", targetType = "ADMIN")
    public Result<String> resetPassword(@PathVariable Long id, @RequestBody Map<String, String> request) {
        try {
            String newPassword = request.get("newPassword");
            if (newPassword == null || newPassword.trim().isEmpty()) {
                return Result.error("新密码不能为空");
            }
            boolean success = adminService.resetPassword(id, newPassword);
            return success ? Result.success("密码重置成功") : Result.error("密码重置失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 统计管理员数量
     */
    @GetMapping("/count")
    public Result<Long> countAdmins(@RequestParam(required = false) Integer status) {
        Long count = adminService.countByStatus(status != null ? status : 1);
        return Result.success(count);
    }

    /**
     * 根据ID查询管理员详情
     */
    @GetMapping("/{id}")
    @RequirePermission(value = "admin:view", description = "查看管理员详情")
    public Result<Admin> getAdminById(@PathVariable Long id) {
        try {
            Admin admin = adminService.findById(id);
            if (admin == null) {
                return Result.error("管理员不存在");
            }
            // 不返回密码信息
            admin.setPassword(null);
            return Result.success(admin);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 启用/禁用管理员
     */
    @PostMapping("/{id}/toggle-status")
    @RequirePermission(value = "admin:toggle-status", description = "启用/禁用管理员")
    public Result<String> toggleStatus(@PathVariable Long id) {
        try {
            Admin admin = adminService.findById(id);
            if (admin == null) {
                return Result.error("管理员不存在");
            }
            
            admin.setStatus(admin.getStatus() == 1 ? 0 : 1);
            boolean success = adminService.updateAdmin(admin);
            
            String action = admin.getStatus() == 1 ? "启用" : "禁用";
            return success ? Result.success(action + "成功") : Result.error(action + "失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 批量删除管理员
     */
    @DeleteMapping("/batch")
    @RequirePermission(value = "admin:delete", description = "批量删除管理员")
    public Result<String> batchDelete(@RequestBody Map<String, Object> request) {
        try {
            @SuppressWarnings("unchecked")
            java.util.List<Long> ids = (java.util.List<Long>) request.get("ids");
            if (ids == null || ids.isEmpty()) {
                return Result.error("请选择要删除的管理员");
            }

            int successCount = 0;
            int failCount = 0;
            StringBuilder errorMsg = new StringBuilder();

            for (Long id : ids) {
                try {
                    adminService.deleteAdmin(id);
                    successCount++;
                } catch (Exception e) {
                    failCount++;
                    errorMsg.append("ID为").append(id).append("的管理员删除失败：").append(e.getMessage()).append("; ");
                }
            }

            if (failCount == 0) {
                return Result.success("批量删除成功，共删除" + successCount + "个管理员");
            } else {
                return Result.error("批量删除完成，成功" + successCount + "个，失败" + failCount + "个。" + errorMsg.toString());
            }
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
} 