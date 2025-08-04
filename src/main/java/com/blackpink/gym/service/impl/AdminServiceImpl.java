package com.blackpink.gym.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blackpink.gym.entity.Admin;
import com.blackpink.gym.mapper.AdminMapper;
import com.blackpink.gym.service.AdminService;
import com.blackpink.gym.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 管理员服务实现类
 */
@Service
public class AdminServiceImpl implements AdminService {

    @Autowired
    private AdminMapper adminMapper;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public Admin login(String username, String password) {
        Admin admin = adminMapper.findByUsername(username);
        if (admin == null) {
            return null;
        }

        if (admin.getStatus() == 0) {
            return null;
        }

        if (!passwordEncoder.matches(password, admin.getPassword())) {
            return null;
        }

        return admin;
    }

    @Override
    public Admin findByUsername(String username) {
        return adminMapper.findByUsername(username);
    }

    @Override
    public Admin findById(Long id) {
        return adminMapper.selectById(id);
    }

    @Override
    public IPage<Admin> getAdminPage(Integer current, Integer size, String username, String realName, String role, Integer status) {
        Page<Admin> page = new Page<>(current, size);
        return adminMapper.selectPageWithCondition(page, username, realName, role, status);
    }

    @Override
    public boolean createAdmin(Admin admin) {
        // 参数验证
        if (admin.getUsername() == null || admin.getUsername().trim().isEmpty()) {
            throw new RuntimeException("用户名不能为空");
        }
        if (admin.getPassword() == null || admin.getPassword().trim().isEmpty()) {
            throw new RuntimeException("密码不能为空");
        }
        if (admin.getRealName() == null || admin.getRealName().trim().isEmpty()) {
            throw new RuntimeException("真实姓名不能为空");
        }
        if (admin.getRole() == null || admin.getRole().trim().isEmpty()) {
            throw new RuntimeException("角色不能为空");
        }

        // 检查用户名是否已存在
        if (adminMapper.findByUsername(admin.getUsername().trim()) != null) {
            throw new RuntimeException("用户名已存在");
        }

        // 验证邮箱格式（如果提供）
        if (admin.getEmail() != null && !admin.getEmail().trim().isEmpty()) {
            if (!admin.getEmail().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                throw new RuntimeException("邮箱格式不正确");
            }
        }

        // 验证手机号格式（如果提供）
        if (admin.getPhone() != null && !admin.getPhone().trim().isEmpty()) {
            if (!admin.getPhone().matches("^1[3-9]\\d{9}$")) {
                throw new RuntimeException("手机号格式不正确");
            }
        }

        // 验证角色是否有效
        if (!isValidRole(admin.getRole())) {
            throw new RuntimeException("无效的角色类型");
        }

        // 加密密码
        admin.setPassword(passwordEncoder.encode(admin.getPassword()));
        admin.setStatus(1); // 默认启用
        admin.setCreateTime(LocalDateTime.now());
        admin.setUpdateTime(LocalDateTime.now());

        return adminMapper.insert(admin) > 0;
    }

    @Override
    public boolean updateAdmin(Admin admin) {
        if (admin.getId() == null) {
            throw new RuntimeException("管理员ID不能为空");
        }

        Admin existingAdmin = adminMapper.selectById(admin.getId());
        if (existingAdmin == null) {
            throw new RuntimeException("管理员不存在");
        }

        // 参数验证
        if (admin.getUsername() != null && admin.getUsername().trim().isEmpty()) {
            throw new RuntimeException("用户名不能为空");
        }
        if (admin.getRealName() != null && admin.getRealName().trim().isEmpty()) {
            throw new RuntimeException("真实姓名不能为空");
        }

        // 如果修改了用户名，检查是否重复
        if (admin.getUsername() != null && !existingAdmin.getUsername().equals(admin.getUsername().trim())) {
            if (adminMapper.findByUsername(admin.getUsername().trim()) != null) {
                throw new RuntimeException("用户名已存在");
            }
        }

        // 验证邮箱格式（如果提供）
        if (admin.getEmail() != null && !admin.getEmail().trim().isEmpty()) {
            if (!admin.getEmail().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                throw new RuntimeException("邮箱格式不正确");
            }
        }

        // 验证手机号格式（如果提供）
        if (admin.getPhone() != null && !admin.getPhone().trim().isEmpty()) {
            if (!admin.getPhone().matches("^1[3-9]\\d{9}$")) {
                throw new RuntimeException("手机号格式不正确");
            }
        }

        // 验证角色是否有效（如果提供）
        if (admin.getRole() != null && !isValidRole(admin.getRole())) {
            throw new RuntimeException("无效的角色类型");
        }

        // 不允许修改密码（密码修改使用专门的重置密码接口）
        admin.setPassword(null);
        admin.setUpdateTime(LocalDateTime.now());
        
        return adminMapper.updateById(admin) > 0;
    }

    @Override
    public boolean deleteAdmin(Long id) {
        if (id == null) {
            throw new RuntimeException("管理员ID不能为空");
        }

        Admin admin = adminMapper.selectById(id);
        if (admin == null) {
            throw new RuntimeException("管理员不存在");
        }

        // 检查是否可以删除
        if (!canDeleteAdmin(id)) {
            throw new RuntimeException("不能删除超级管理员");
        }

        // 检查是否为系统中唯一的超级管理员
        if ("SUPER_ADMIN".equals(admin.getRole())) {
            Long superAdminCount = adminMapper.countByStatus(1);
            if (superAdminCount <= 1) {
                throw new RuntimeException("系统中至少需要保留一个超级管理员");
            }
        }

        return adminMapper.deleteById(id) > 0;
    }

    @Override
    public boolean resetPassword(Long id, String newPassword) {
        if (id == null) {
            throw new RuntimeException("管理员ID不能为空");
        }
        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new RuntimeException("新密码不能为空");
        }

        // 验证密码强度
        if (!isValidPassword(newPassword)) {
            throw new RuntimeException("密码至少8位，必须包含字母和数字");
        }

        Admin admin = adminMapper.selectById(id);
        if (admin == null) {
            throw new RuntimeException("管理员不存在");
        }

        admin.setPassword(passwordEncoder.encode(newPassword));
        admin.setUpdateTime(LocalDateTime.now());
        return adminMapper.updateById(admin) > 0;
    }

    @Override
    public void updateLoginInfo(Long id, String loginIp) {
        Admin admin = adminMapper.selectById(id);
        if (admin != null) {
            admin.setLastLoginTime(LocalDateTime.now());
            admin.setLastLoginIp(loginIp);
            adminMapper.updateById(admin);
        }
    }

    @Override
    public Long countByStatus(Integer status) {
        return adminMapper.countByStatus(status);
    }

    /**
     * 验证角色是否有效
     */
    private boolean isValidRole(String role) {
        return "SUPER_ADMIN".equals(role) || "ADMIN".equals(role) || "STAFF".equals(role);
    }

    /**
     * 验证密码强度
     */
    private boolean isValidPassword(String password) {
        // 密码至少8位，包含字母和数字
        return password != null && password.length() >= 8 && 
               password.matches(".*[a-zA-Z].*") && password.matches(".*\\d.*");
    }

    /**
     * 检查是否为超级管理员
     */
    private boolean isSuperAdmin(Long adminId) {
        Admin admin = adminMapper.selectById(adminId);
        return admin != null && "SUPER_ADMIN".equals(admin.getRole());
    }

    /**
     * 检查管理员是否可以被删除
     */
    private boolean canDeleteAdmin(Long adminId) {
        // 不能删除自己，不能删除超级管理员
        Admin admin = adminMapper.selectById(adminId);
        return admin != null && !"SUPER_ADMIN".equals(admin.getRole());
    }
} 