package com.blackpink.gym.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 会员卡使用记录实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("member_card_usage_log")
public class MemberCardUsageLog {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("member_id")
    private Long memberId;

    @TableField("card_type")
    private String cardType;

    @TableField("usage_amount")
    private Integer usageAmount;

    @TableField("usage_time")
    private LocalDateTime usageTime;

    @TableField("remaining_after_usage")
    private String remainingAfterUsage;

    @TableField("description")
    private String description;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
} 