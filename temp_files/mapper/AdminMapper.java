package com.blackpink.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.blackpink.gym.entity.Admin;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 管理员Mapper接口
 */
@Mapper
public interface AdminMapper extends BaseMapper<Admin> {

    /**
     * 根据用户名查找管理员
     */
    @Select("SELECT * FROM sys_admin WHERE username = #{username} AND deleted = 0")
    Admin findByUsername(@Param("username") String username);

    /**
     * 分页查询管理员列表
     */
    @Select("<script>" +
            "SELECT * FROM sys_admin WHERE deleted = 0 " +
            "<if test='username != null and username != \"\"'>" +
            "AND username LIKE CONCAT('%', #{username}, '%') " +
            "</if>" +
            "<if test='realName != null and realName != \"\"'>" +
            "AND real_name LIKE CONCAT('%', #{realName}, '%') " +
            "</if>" +
            "<if test='role != null and role != \"\"'>" +
            "AND role = #{role} " +
            "</if>" +
            "<if test='status != null'>" +
            "AND status = #{status} " +
            "</if>" +
            "ORDER BY create_time DESC" +
            "</script>")
    IPage<Admin> selectPageWithCondition(IPage<Admin> page,
                                       @Param("username") String username,
                                       @Param("realName") String realName,
                                       @Param("role") String role,
                                       @Param("status") Integer status);

    /**
     * 统计管理员数量
     */
    @Select("SELECT COUNT(*) FROM sys_admin WHERE deleted = 0 AND status = #{status}")
    Long countByStatus(@Param("status") Integer status);
} 