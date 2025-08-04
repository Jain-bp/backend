package com.blackpink.gym.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 会员进出记录实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("member_access_record")
public class MemberAccessRecord {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    @TableField("member_no")
    private String memberNo;
    
    @TableField("member_name")
    private String memberName;
    
    @TableField("device_key")
    private String deviceKey;
    
    @TableField("device_name")
    private String deviceName;
    
    @TableField("access_type")
    private String accessType;
    
    @TableField("access_time")
    private LocalDateTime accessTime;
    
    @TableField("identify_record_id")
    private Long identifyRecordId;
    
    @TableField("duration_minutes")
    private Integer durationMinutes;
    
    @TableField("billing_amount")
    private BigDecimal billingAmount;
    
    @TableField("billing_status")
    private String billingStatus;
    
    @TableField("create_time")
    private LocalDateTime createTime;
    
    @TableField("update_time")
    private LocalDateTime updateTime;
    
    // 进出类型常量
    public static final String ACCESS_TYPE_IN = "IN";
    public static final String ACCESS_TYPE_OUT = "OUT";
    
    // 计费状态常量
    public static final String BILLING_STATUS_PENDING = "PENDING";
    public static final String BILLING_STATUS_BILLED = "BILLED";
    public static final String BILLING_STATUS_PAID = "PAID";
} 