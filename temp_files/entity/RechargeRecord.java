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
@TableName("gym_recharge_record")
public class RechargeRecord {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("member_id")
    private Long memberId;

    @TableField("member_name")
    private String memberName;

    @TableField("member_phone")
    private String memberPhone;

    @TableField("recharge_type")
    private String rechargeType;

    @TableField("recharge_amount")
    private BigDecimal rechargeAmount;

    @TableField("recharge_time")
    private Integer rechargeTime;

    @TableField("payment_method")
    private String paymentMethod;

    @TableField("payment_status")
    private Integer paymentStatus;

    @TableField("operator_id")
    private Long operatorId;

    @TableField("operator_name")
    private String operatorName;

    @TableField("remark")
    private String remark;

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