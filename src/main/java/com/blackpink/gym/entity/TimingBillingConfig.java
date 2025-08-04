package com.blackpink.gym.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 计时收费配置实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("timing_billing_config")
public class TimingBillingConfig {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 配置名称
     */
    @TableField("config_name")
    private String configName;

    /**
     * 每分钟价格（元/分钟）
     */
    @TableField("price_per_minute")
    private BigDecimal pricePerMinute;

    /**
     * 最低消费时间（分钟）
     */
    @TableField("minimum_minutes")
    private Integer minimumMinutes;

    /**
     * 最低消费金额（元）
     */
    @TableField("minimum_amount")
    private BigDecimal minimumAmount;

    /**
     * 配置状态：1-启用，0-禁用
     */
    @TableField("status")
    private Integer status;

    /**
     * 生效开始时间
     */
    @TableField("effective_start_time")
    private LocalDateTime effectiveStartTime;

    /**
     * 生效结束时间
     */
    @TableField("effective_end_time")
    private LocalDateTime effectiveEndTime;

    /**
     * 备注说明
     */
    @TableField("remark")
    private String remark;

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

    /**
     * 创建者ID
     */
    @TableField("created_by")
    private Long createdBy;

    /**
     * 更新者ID
     */
    @TableField("updated_by")
    private Long updatedBy;

    /**
     * 逻辑删除标记：0-未删除，1-已删除
     */
    @TableField("deleted")
    @TableLogic
    private Integer deleted;
}