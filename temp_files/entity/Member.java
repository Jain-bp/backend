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
@TableName("gym_member")
public class Member {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("member_no")
    private String memberNo;

    @TableField("name")
    private String name;

    @TableField("phone")
    private String phone;

    @TableField("gender")
    private Integer gender;

    @TableField("age")
    private Integer age;

    @TableField("id_card")
    private String idCard;

    @TableField("emergency_contact")
    private String emergencyContact;

    @TableField("emergency_phone")
    private String emergencyPhone;

    @TableField("address")
    private String address;

    @TableField("membership_type")
    private String membershipType;

    @TableField("remaining_time")
    private Integer remainingTime;

    @TableField("total_recharge")
    private BigDecimal totalRecharge;

    @TableField("status")
    private Integer status;

    @TableField("expire_time")
    private LocalDateTime expireTime;

    @TableField("last_checkin_time")
    private LocalDateTime lastCheckinTime;

    @TableField("checkin_count")
    private Integer checkinCount;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    @TableField("deleted")
    private Integer deleted;
} 