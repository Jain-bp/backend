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
@TableName("t_member_card_usage")
public class MemberCardUsage {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 会员ID
     */
    @TableField("member_id")
    private Long memberId;

    /**
     * 会员编号
     */
    @TableField("member_no")
    private String memberNo;

    /**
     * 会员卡ID
     */
    @TableField("card_id")
    private Long cardId;

    /**
     * 卡类型
     */
    @TableField("card_type")
    private CardType cardType;

    /**
     * 使用类型
     */
    @TableField("usage_type")
    private UsageType usageType;

    /**
     * 会话ID
     */
    @TableField("session_id")
    private String sessionId;

    /**
     * 关联的进出场记录ID
     */
    @TableField("access_detail_id")
    private Long accessDetailId;

    /**
     * 使用前次数
     */
    @TableField("times_before")
    private Integer timesBefore;

    /**
     * 使用后次数
     */
    @TableField("times_after")
    private Integer timesAfter;

    /**
     * 扣减次数
     */
    @TableField("times_deducted")
    private Integer timesDeducted;

    /**
     * 使用时长（分钟）
     */
    @TableField("duration_minutes")
    private Integer durationMinutes;

    /**
     * 使用时间
     */
    @TableField("usage_time")
    private LocalDateTime usageTime;

    /**
     * 是否可重新进入（次卡5分钟内）
     */
    @TableField("can_reentry")
    private Boolean canReentry;

    /**
     * 重新进入截止时间
     */
    @TableField("reentry_deadline")
    private LocalDateTime reentryDeadline;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 卡类型枚举
     */
    public enum CardType {
        TIMES,    // 次卡
        MONTHLY,  // 月卡
        YEARLY,   // 年卡
        TRAINER   // 私教卡
    }

    /**
     * 使用类型枚举
     */
    public enum UsageType {
        ENTRY,   // 进场
        EXIT,    // 出场
        DEDUCT   // 扣减
    }
} 