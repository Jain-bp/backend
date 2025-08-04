package com.blackpink.gym.controller;

import com.blackpink.gym.common.Result;
import com.blackpink.gym.entity.Admin;
import com.blackpink.gym.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * 生成密码哈希（测试用）
     */
    @GetMapping("/hash-password")
    public Result<String> hashPassword(@RequestParam String password) {
        String hash = passwordEncoder.encode(password);
        return Result.success("密码哈希: " + hash);
    }

    /**
     * 测试数据库连接
     */
    @GetMapping("/test-db")
    public Result<String> testDatabase() {
        try {
            // 尝试查询一个不存在的用户来测试数据库连接
            Admin admin = adminService.findByUsername("test_user_not_exists");
            return Result.success("数据库连接正常！查询结果: " + (admin == null ? "未找到用户（正常）" : "找到用户"));
        } catch (Exception e) {
            return Result.error("数据库连接失败: " + e.getMessage());
        }
    }

    /**
     * 创建测试管理员
     */
    @PostMapping("/create-test-admin")
    public Result<String> createTestAdmin() {
        try {
            Admin admin = new Admin();
            admin.setUsername("admin");
            admin.setPassword("admin123");
            admin.setRealName("测试管理员");
            admin.setRole("ADMIN");
            
            boolean success = adminService.createAdmin(admin);
            if (success) {
                return Result.success("测试管理员创建成功！");
            } else {
                return Result.error("测试管理员创建失败！");
            }
        } catch (Exception e) {
            return Result.error("创建管理员时发生错误: " + e.getMessage());
        }
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> request) {
        try {
            String username = request.get("username");
            String password = request.get("password");
            
            if (username == null || username.trim().isEmpty()) {
                return Result.error("用户名不能为空");
            }
            if (password == null || password.trim().isEmpty()) {
                return Result.error("密码不能为空");
            }
            
            Admin admin = adminService.login(username.trim(), password);
            if (admin != null) {
                Map<String, Object> result = new HashMap<>();
                result.put("id", admin.getId());
                result.put("username", admin.getUsername());
                result.put("realName", admin.getRealName());
                result.put("role", admin.getRole());
                result.put("token", "mock-jwt-token-" + admin.getId()); // 临时token，后续可以改为真实JWT
                return Result.success("登录成功！", result);
            } else {
                return Result.error("用户名或密码错误！");
            }
        } catch (Exception e) {
            return Result.error("登录时发生错误: " + e.getMessage());
        }
    }

    /**
     * 测试登录（保留用于调试）
     */
    @PostMapping("/test-login")
    public Result<Map<String, Object>> testLogin(@RequestBody Map<String, String> request) {
        try {
            String username = request.get("username");
            String password = request.get("password");
            
            Admin admin = adminService.login(username, password);
            if (admin != null) {
                Map<String, Object> result = new HashMap<>();
                result.put("username", admin.getUsername());
                result.put("realName", admin.getRealName());
                result.put("role", admin.getRole());
                return Result.success("登录成功！", result);
            } else {
                return Result.error("用户名或密码错误！");
            }
        } catch (Exception e) {
            return Result.error("登录时发生错误: " + e.getMessage());
        }
    }

    /**
     * 获取用户信息
     */
    @GetMapping("/user-info")
    public Result<Map<String, Object>> getUserInfo() {
        try {
            // 模拟用户信息（实际应该从JWT token中获取用户ID，然后查询数据库）
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", 1L);
            userInfo.put("username", "admin");
            userInfo.put("realName", "BlackPink管理员");
            userInfo.put("role", "ADMIN");
            userInfo.put("email", "admin@blackpink.gym");
            userInfo.put("phone", "13800138000");
            userInfo.put("avatar", "");
            userInfo.put("status", 1);
            return Result.success(userInfo);
        } catch (Exception e) {
            return Result.error("获取用户信息失败: " + e.getMessage());
        }
    }

    /**
     * 用户登出
     */
    @PostMapping("/logout")
    public Result<String> logout() {
        return Result.success("退出成功");
    }
} 