package com.blackpink.gym.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 会员计费记录实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("t_member_billing_record")
public class MemberBillingRecord {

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
     * 会员姓名
     */
    @TableField("member_name")
    private String memberName;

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
     * 计费类型
     */
    @TableField("billing_type")
    private BillingType billingType;

    /**
     * 使用的卡类型
     */
    @TableField("card_type")
    private CardType cardType;

    /**
     * 使用的卡ID
     */
    @TableField("card_id")
    private Long cardId;

    /**
     * 计费时长（分钟）
     */
    @TableField("duration_minutes")
    private Integer durationMinutes;

    /**
     * 每分钟费率（元）
     */
    @TableField("rate_per_minute")
    private BigDecimal ratePerMinute;

    /**
     * 计费金额
     */
    @TableField("billing_amount")
    private BigDecimal billingAmount;

    /**
     * 扣费前余额
     */
    @TableField("balance_before")
    private BigDecimal balanceBefore;

    /**
     * 扣费后余额
     */
    @TableField("balance_after")
    private BigDecimal balanceAfter;

    /**
     * 扣费前次数
     */
    @TableField("times_before")
    private Integer timesBefore;

    /**
     * 扣费后次数
     */
    @TableField("times_after")
    private Integer timesAfter;

    /**
     * 计费状态
     */
    @TableField("billing_status")
    private BillingStatus billingStatus;

    /**
     * 支付方式
     */
    @TableField("payment_method")
    private PaymentMethod paymentMethod;

    /**
     * 微信支付订单号
     */
    @TableField("wechat_order_no")
    private String wechatOrderNo;

    /**
     * 团包ID
     */
    @TableField("group_package_id")
    private Long groupPackageId;

    /**
     * 团包名称
     */
    @TableField("group_package_name")
    private String groupPackageName;

    /**
     * 扣减次数（团包次卡）
     */
    @TableField("times_deducted")
    private Integer timesDeducted;

    /**
     * 扣减时长（团包计时）
     */
    @TableField("minutes_deducted")
    private Integer minutesDeducted;

    /**
     * 计费时间
     */
    @TableField("billing_time")
    private LocalDateTime billingTime;

    /**
     * 进场时间
     */
    @TableField("entry_time")
    private LocalDateTime entryTime;

    /**
     * 出场时间
     */
    @TableField("exit_time")
    private LocalDateTime exitTime;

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
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 计费类型枚举
     */
    public enum BillingType {
        MINUTE,       // 按分钟计费
        TIMES,        // 按次数计费
        MONTHLY,      // 月卡
        QUARTERLY,    // 季卡
        YEARLY,       // 年卡
        TRAINER,      // 私教卡
        GROUP_PACKAGE, // 团包
        FREE          // 免费
    }

    /**
     * 卡类型枚举
     */
    public enum CardType {
        MINUTE,       // 计时卡
        TIMES,        // 次卡
        MONTHLY,      // 月卡
        QUARTERLY,    // 季卡
        YEARLY,       // 年卡
        TRAINER,      // 私教卡
        GROUP_PACKAGE // 团包
    }

    /**
     * 计费状态枚举
     */
    public enum BillingStatus {
        PENDING,               // 待处理
        SUCCESS,               // 成功
        FAILED,                // 失败
        INSUFFICIENT_BALANCE,  // 余额不足
        INSUFFICIENT_TIMES,    // 次数不足
        INSUFFICIENT_MINUTES   // 时长不足
    }

    /**
     * 支付方式枚举
     */
    public enum PaymentMethod {
        BALANCE,        // 余额支付
        WECHAT_PAY,     // 微信支付
        CARD_TIMES,     // 卡次数
        CARD_DURATION,  // 卡时长
        GROUP_PACKAGE,  // 团包
        FREE            // 免费
    }
} 