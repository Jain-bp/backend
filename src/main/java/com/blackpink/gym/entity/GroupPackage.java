package com.blackpink.gym.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 团包套餐实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("t_group_package")
public class GroupPackage {

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 团包名称
     */
    @TableField("package_name")
    private String packageName;

    /**
     * 团包类型：TEAM_PACKAGE-团包, TOTAL_TIME_PACKAGE-总计时包, TIME_PERIOD_CARD-时间段次卡
     */
    @TableField("package_type")
    private String packageType;

    /**
     * 总金额
     */
    @TableField("total_amount")
    private BigDecimal totalAmount;

    /**
     * 总次数（次卡类型）
     */
    @TableField("total_count")
    private Integer totalCount;

    /**
     * 总分钟数（计时类型）
     */
    @TableField("total_minutes")
    private Integer totalMinutes;

    /**
     * 有效天数
     */
    @TableField("valid_days")
    private Integer validDays;

    /**
     * 最大成员数
     */
    @TableField("max_members")
    private Integer maxMembers;

    /**
     * 套餐描述
     */
    @TableField("description")
    private String description;

    /**
     * 特色功能（JSON格式）
     */
    @TableField("features")
    private String features;

    /**
     * 状态：1-启用，0-禁用
     */
    @TableField("status")
    private Integer status;

    /**
     * 排序
     */
    @TableField("sort_order")
    private Integer sortOrder;

    /**
     * 是否推荐：1-是，0-否
     */
    @TableField("is_recommended")
    private Integer isRecommended;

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