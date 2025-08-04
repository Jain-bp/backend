package com.blackpink.gym.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 会员实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("member")
public class Member {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("member_no")
    private String memberNumber;
    
    // 添加兼容性方法
    public String getMemberNo() {
        return memberNumber;
    }
    
    public void setMemberNo(String memberNo) {
        this.memberNumber = memberNo;
    }

    @TableField("name")
    private String name;

    @TableField("phone")
    private String phone;

    @TableField("open_id")
    private String openId;

    @TableField("gender")
    private Integer gender;

    @TableField("id_card")
    private String idCard;

    @TableField("emergency_contact")
    private String emergencyContact;

    @TableField("emergency_phone")
    private String emergencyPhone;

    @TableField("membership_type")
    private String membershipType;

    @TableField("remaining_minutes")
    private Integer remainingMinutes;

    @TableField("times_card_remaining")
    private Integer timesCardRemaining;

    @TableField("month_card_expire_time")
    private LocalDateTime monthCardExpireTime;

    @TableField("year_card_expire_time")
    private LocalDateTime yearCardExpireTime;

    @TableField("quarterly_card_expire_time")
    private LocalDateTime quarterlyCardExpireTime;

    @TableField("vip_level")
    private Integer vipLevel;

    @TableField("vip_expire_time")
    private LocalDateTime vipExpireTime;

    @TableField("priority_card_type")
    private String priorityCardType;

    /**
     * 当前激活的会员类型优先级（数字越小优先级越高）
     * 1-大客户，2-限时（次卡/月卡/季卡/年卡），3-计时
     */
    @TableField("member_type_priority")
    private Integer memberTypePriority;

    @TableField("total_recharge")
    private BigDecimal totalRecharge = BigDecimal.ZERO;

    @TableField("balance")
    private BigDecimal balance = BigDecimal.ZERO;

    @TableField("avatar")
    private String avatar;

    @TableField("status")
    private Integer status;

    @TableField("membership_expire_time")
    private LocalDateTime expiryDate;

    /**
     * 人脸绑定状态：0-未绑定，1-已绑定
     */
    @TableField("face_binding_status")
    private Integer faceBindingStatus;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    @TableField("deleted")
    private Integer deleted;

    /**
     * 获取当前有效的会员类型
     * 优先级：私教 > 大客户(团包) > 限时 > 计时
     */
    public MemberType getCurrentMemberType() {
        LocalDateTime now = LocalDateTime.now();
        
        // 1. 检查私教（最高优先级）
        // 私教逻辑通过独立的系统判断，这里暂时基于会员标识判断
        // 实际实现中可能需要查询私教预约表或私教卡表
        if (membershipType != null && membershipType.contains("TRAINER")) {
            return MemberType.TRAINER;
        }
        
        // 2. 检查大客户（团包）
        // 大客户通过团包系统判断，这里基于VIP字段兼容性处理
        if (vipLevel != null && vipLevel > 0 && 
            (vipExpireTime == null || vipExpireTime.isAfter(now))) {
            return MemberType.GROUP_PACKAGE;
        }
        
        // 3. 检查限时类型（年卡 > 季卡 > 月卡 > 次卡）
        if (yearCardExpireTime != null && yearCardExpireTime.isAfter(now)) {
            return MemberType.YEARLY;
        }
        
        if (quarterlyCardExpireTime != null && quarterlyCardExpireTime.isAfter(now)) {
            return MemberType.QUARTERLY;
        }
        
        if (monthCardExpireTime != null && monthCardExpireTime.isAfter(now)) {
            return MemberType.MONTHLY;
        }
        
        if (timesCardRemaining != null && timesCardRemaining > 0) {
            return MemberType.TIMES;
        }
        
        // 4. 默认计时类型
        return MemberType.TIMING;
    }

    /**
     * 判断是否有有效的大客户权限（团包）
     */
    public boolean hasValidGroupPackage() {
        return vipLevel != null && vipLevel > 0 && 
               (vipExpireTime == null || vipExpireTime.isAfter(LocalDateTime.now()));
    }

    /**
     * 判断是否有有效的私教权限
     */
    public boolean hasValidTrainer() {
        return membershipType != null && membershipType.contains("TRAINER");
    }

    /**
     * 判断是否有有效的限时权限
     */
    public boolean hasValidLimitedTime() {
        LocalDateTime now = LocalDateTime.now();
        return (yearCardExpireTime != null && yearCardExpireTime.isAfter(now)) ||
               (quarterlyCardExpireTime != null && quarterlyCardExpireTime.isAfter(now)) ||
               (monthCardExpireTime != null && monthCardExpireTime.isAfter(now)) ||
               (timesCardRemaining != null && timesCardRemaining > 0);
    }

    /**
     * 获取剩余的有效天数（限时类型）
     */
    public Long getRemainingDays() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expireTime = null;
        
        // 找到最远的过期时间
        if (yearCardExpireTime != null && yearCardExpireTime.isAfter(now)) {
            expireTime = yearCardExpireTime;
        } else if (quarterlyCardExpireTime != null && quarterlyCardExpireTime.isAfter(now)) {
            expireTime = quarterlyCardExpireTime;
        } else if (monthCardExpireTime != null && monthCardExpireTime.isAfter(now)) {
            expireTime = monthCardExpireTime;
        }
        
        if (expireTime != null) {
            return java.time.Duration.between(now, expireTime).toDays();
        }
        
        return 0L;
    }
} 