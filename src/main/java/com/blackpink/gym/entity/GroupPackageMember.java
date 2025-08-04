package com.blackpink.gym.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 团包成员实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("t_group_package_member")
public class GroupPackageMember {

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户团包ID
     */
    @TableField("member_group_package_id")
    private Long memberGroupPackageId;

    /**
     * 成员ID
     */
    @TableField("member_id")
    private Long memberId;

    /**
     * 成员姓名
     */
    @TableField("member_name")
    private String memberName;

    /**
     * 成员手机号
     */
    @TableField("member_phone")
    private String memberPhone;

    /**
     * 成员头像
     */
    @TableField("member_avatar")
    private String memberAvatar;

    /**
     * 已使用次数
     */
    @TableField("used_count")
    private Integer usedCount;

    /**
     * 已使用分钟数
     */
    @TableField("used_minutes")
    private Integer usedMinutes;

    /**
     * 加入时间
     */
    @TableField("join_time")
    private LocalDateTime joinTime;

    /**
     * 绑定时的IP地址
     */
    @TableField("bind_ip")
    private String bindIp;

    /**
     * 绑定时的用户代理
     */
    @TableField("bind_user_agent")
    private String bindUserAgent;

    /**
     * 是否为购买者：1-是，0-否
     */
    @TableField("is_owner")
    private Integer isOwner;

    /**
     * 状态：1-有效，0-已退出
     */
    @TableField("status")
    private Integer status;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
} 