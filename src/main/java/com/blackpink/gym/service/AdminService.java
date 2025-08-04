package com.blackpink.gym.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.blackpink.gym.entity.Admin;

/**
 * 管理员服务接口
 */
public interface AdminService {

    /**
     * 用户登录
     */
    Admin login(String username, String password);

    /**
     * 根据用户名查找管理员
     */
    Admin findByUsername(String username);

    /**
     * 根据ID查找管理员
     */
    Admin findById(Long id);

    /**
     * 分页查询管理员列表
     */
    IPage<Admin> getAdminPage(Integer current, Integer size, String username, String realName, String role, Integer status);

    /**
     * 创建管理员
     */
    boolean createAdmin(Admin admin);

    /**
     * 更新管理员信息
     */
    boolean updateAdmin(Admin admin);

    /**
     * 删除管理员
     */
    boolean deleteAdmin(Long id);

    /**
     * 重置密码
     */
    boolean resetPassword(Long id, String newPassword);

    /**
     * 更新登录信息
     */
    void updateLoginInfo(Long id, String loginIp);

    /**
     * 统计管理员数量
     */
    Long countByStatus(Integer status);
} 