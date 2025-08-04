package com.blackpink.gym.aspect;

import com.blackpink.gym.annotation.RequirePermission;
import com.blackpink.gym.config.PermissionConfig;
import com.blackpink.gym.entity.Admin;
import com.blackpink.gym.service.AdminService;
import com.blackpink.gym.utils.JwtUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 权限检查切面
 */
@Aspect
@Component
public class PermissionAspect {

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private AdminService adminService;

    @Around("@annotation(requirePermission)")
    public Object checkPermission(ProceedingJoinPoint joinPoint, RequirePermission requirePermission) throws Throwable {
        // 获取当前请求
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            throw new RuntimeException("无法获取请求上下文");
        }
        
        HttpServletRequest request = attributes.getRequest();
        String token = getTokenFromRequest(request);
        
        if (token == null) {
            throw new RuntimeException("未提供认证令牌");
        }

        try {
            // 验证token并获取用户信息
            String username = jwtUtils.getUsernameFromToken(token);
            if (username == null || !jwtUtils.validateToken(token)) {
                throw new RuntimeException("无效的认证令牌");
            }

            // 获取用户角色
            Admin admin = adminService.findByUsername(username);
            if (admin == null) {
                throw new RuntimeException("用户不存在");
            }

            if (admin.getStatus() == 0) {
                throw new RuntimeException("账户已被禁用");
            }

            // 检查权限
            String permission = requirePermission.value();
            if (!PermissionConfig.hasPermission(admin.getRole(), permission)) {
                throw new RuntimeException("权限不足，需要权限: " + permission);
            }

            // 权限检查通过，执行目标方法
            return joinPoint.proceed();

        } catch (Exception e) {
            throw new RuntimeException("权限验证失败: " + e.getMessage());
        }
    }

    /**
     * 从请求中获取token
     */
    private String getTokenFromRequest(HttpServletRequest request) {
        // 从Authorization头获取
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }

        // 从参数获取
        String token = request.getParameter("token");
        if (token != null) {
            return token;
        }

        return null;
    }
} 