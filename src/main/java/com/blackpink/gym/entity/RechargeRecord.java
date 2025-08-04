package com.blackpink.gym.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 充值记录实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("recharge_record")
public class RechargeRecord {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("member_id")
    private Long memberId;

    @TableField("recharge_type")
    private String rechargeType;

    @TableField("amount")
    private BigDecimal amount;

    @TableField("minutes")
    private Integer minutes;

    @TableField("days")
    private Integer days;

    @TableField("payment_method")
    private String paymentMethod;

    @TableField("payment_status")
    private Integer paymentStatus;

    @TableField("admin_id")
    private Long adminId;

    @TableField("admin_name")
    private String adminName;

    @TableField("description")
    private String description;

    @TableField("order_no")
    private String orderNo;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    @TableField("deleted")
    private Integer deleted;
} 