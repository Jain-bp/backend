package com.blackpink.gym.controller;

import com.blackpink.gym.common.Result;
import com.blackpink.gym.entity.Admin;
import com.blackpink.gym.service.AdminService;
import com.blackpink.gym.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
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
    private JwtUtils jwtUtils;
    
    @Autowired
    private AdminService adminService;

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> loginRequest) {
        String username = loginRequest.get("username");
        String password = loginRequest.get("password");
        
        // 模拟登录验证（暂时使用，等数据库配置完成后切换）
        if ("admin".equals(username) && "admin123".equals(password)) {
            // 生成JWT令牌
            String token = jwtUtils.generateToken(username, "ADMIN");
            
            Map<String, Object> data = new HashMap<>();
            data.put("token", token);
            data.put("userInfo", createMockUserInfo(username));
            
            return Result.success(data);
        }
        
        return Result.error("用户名或密码错误");
    }

    /**
     * 用户注销
     */
    @PostMapping("/logout")
    public Result<String> logout() {
        return Result.success("注销成功");
    }

    /**
     * 获取用户信息
     */
    @GetMapping("/user-info")
    public Result<Map<String, Object>> getUserInfo() {
        // 模拟用户信息
        Map<String, Object> userInfo = createMockUserInfo("admin");
        return Result.success(userInfo);
    }

    /**
     * 刷新Token
     */
    @PostMapping("/refresh-token")
    public Result<Map<String, Object>> refreshToken(@RequestHeader("Authorization") String token) {
        try {
            // 这里应该验证旧token并生成新token
            String newToken = jwtUtils.generateToken("admin", "ADMIN");
            Map<String, Object> data = new HashMap<>();
            data.put("token", newToken);
            data.put("expiresIn", 86400);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("Token刷新失败");
        }
    }

    /**
     * 修改密码
     */
    @PostMapping("/change-password")
    public Result<String> changePassword(@RequestBody Map<String, String> passwordData) {
        try {
            String oldPassword = passwordData.get("oldPassword");
            String newPassword = passwordData.get("newPassword");
            
            // 这里应该验证旧密码并更新新密码
            // 暂时模拟
            if (!"admin123".equals(oldPassword)) {
                return Result.error("原密码错误");
            }
            
            return Result.success("密码修改成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 忘记密码
     */
    @PostMapping("/forgot-password")
    public Result<String> forgotPassword(@RequestBody Map<String, String> data) {
        try {
            String email = data.get("email");
            // 这里应该发送重置密码邮件
            return Result.success("重置密码邮件已发送到 " + email);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 验证Token
     */
    @PostMapping("/verify-token")
    public Result<Map<String, Object>> verifyToken(@RequestHeader("Authorization") String token) {
        try {
            // 这里应该验证token的有效性
            boolean valid = token != null && token.startsWith("Bearer ");
            Map<String, Object> result = new HashMap<>();
            result.put("valid", valid);
            result.put("username", valid ? "admin" : null);
            result.put("expiresIn", valid ? 86400 : 0);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("Token验证失败");
        }
    }

    /**
     * 创建模拟用户信息
     */
    private Map<String, Object> createMockUserInfo(String username) {
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", 1L);
        userInfo.put("username", username);
        userInfo.put("realName", "BlackPink管理员");
        userInfo.put("role", "ADMIN");
        userInfo.put("email", "admin@blackpink.gym");
        userInfo.put("phone", "13800138000");
        userInfo.put("avatar", "https://via.placeholder.com/100x100");
        userInfo.put("status", 1);
        userInfo.put("permissions", new String[]{"admin:read", "admin:write", "member:read", "member:write"});
        return userInfo;
    }
} 