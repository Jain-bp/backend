package com.blackpink.gym.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户团包购买记录实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("t_member_group_package")
public class MemberGroupPackage {

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 会员ID
     */
    @TableField("member_id")
    private Long memberId;

    /**
     * 团包ID
     */
    @TableField("group_package_id")
    private Long groupPackageId;

    /**
     * 团包名称
     */
    @TableField("package_name")
    private String packageName;

    /**
     * 团包类型
     */
    @TableField("package_type")
    private String packageType;

    /**
     * 购买金额
     */
    @TableField("total_amount")
    private BigDecimal totalAmount;

    /**
     * 总次数
     */
    @TableField("total_count")
    private Integer totalCount;

    /**
     * 已使用次数
     */
    @TableField("used_count")
    private Integer usedCount;

    /**
     * 总分钟数
     */
    @TableField("total_minutes")
    private Integer totalMinutes;

    /**
     * 已使用分钟数
     */
    @TableField("used_minutes")
    private Integer usedMinutes;

    /**
     * 最大成员数
     */
    @TableField("max_members")
    private Integer maxMembers;

    /**
     * 当前成员数
     */
    @TableField("current_members")
    private Integer currentMembers;

    /**
     * 过期时间
     */
    @TableField("expire_date")
    private LocalDateTime expireDate;

    /**
     * 分享令牌
     */
    @TableField("share_token")
    private String shareToken;

    /**
     * 分享链接
     */
    @TableField("share_url")
    private String shareUrl;

    /**
     * 是否已分享：1-是，0-否
     */
    @TableField("is_shared")
    private Integer isShared;

    /**
     * 状态：1-有效，0-已过期，2-已用完
     */
    @TableField("status")
    private Integer status;

    /**
     * 购买时间
     */
    @TableField("purchase_time")
    private LocalDateTime purchaseTime;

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