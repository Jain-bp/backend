package com.blackpink.gym.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.blackpink.gym.common.Result;
import com.blackpink.gym.entity.Admin;
import com.blackpink.gym.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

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
    public Result<String> resetPassword(@PathVariable Long id, @RequestBody String newPassword) {
        try {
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
} 