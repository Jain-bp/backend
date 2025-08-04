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
    public String login(String username, String password) {
        Admin admin = adminMapper.findByUsername(username);
        if (admin == null) {
            throw new RuntimeException("用户不存在");
        }

        if (admin.getStatus() == 0) {
            throw new RuntimeException("账户已被禁用");
        }

        if (!passwordEncoder.matches(password, admin.getPassword())) {
            throw new RuntimeException("密码错误");
        }

        // 生成JWT令牌
        return jwtUtils.generateToken(username, admin.getRole());
    }

    @Override
    public Admin findByUsername(String username) {
        return adminMapper.findByUsername(username);
    }

    @Override
    public IPage<Admin> getAdminPage(Integer current, Integer size, String username, String realName, String role, Integer status) {
        Page<Admin> page = new Page<>(current, size);
        return adminMapper.selectPageWithCondition(page, username, realName, role, status);
    }

    @Override
    public boolean createAdmin(Admin admin) {
        // 检查用户名是否已存在
        if (adminMapper.findByUsername(admin.getUsername()) != null) {
            throw new RuntimeException("用户名已存在");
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
        Admin existingAdmin = adminMapper.selectById(admin.getId());
        if (existingAdmin == null) {
            throw new RuntimeException("管理员不存在");
        }

        // 如果修改了用户名，检查是否重复
        if (!existingAdmin.getUsername().equals(admin.getUsername())) {
            if (adminMapper.findByUsername(admin.getUsername()) != null) {
                throw new RuntimeException("用户名已存在");
            }
        }

        admin.setUpdateTime(LocalDateTime.now());
        return adminMapper.updateById(admin) > 0;
    }

    @Override
    public boolean deleteAdmin(Long id) {
        Admin admin = adminMapper.selectById(id);
        if (admin == null) {
            throw new RuntimeException("管理员不存在");
        }

        return adminMapper.deleteById(id) > 0;
    }

    @Override
    public boolean resetPassword(Long id, String newPassword) {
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
            admin.setLoginIp(loginIp);
            adminMapper.updateById(admin);
        }
    }

    @Override
    public Long countByStatus(Integer status) {
        return adminMapper.countByStatus(status);
    }
} 