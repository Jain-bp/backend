package com.blackpink.gym.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 体测记录实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("body_measurement")
public class BodyMeasurement {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("member_id")
    private Long memberId;

    @TableField("plan_id")
    private Long planId;

    @TableField("weight_kg")
    private BigDecimal weightKg;

    @TableField("body_fat_rate")
    private BigDecimal bodyFatRate;

    @TableField("muscle_mass_kg")
    private BigDecimal muscleMassKg;

    @TableField("bmr")
    private Integer bmr;

    @TableField("bmi")
    private BigDecimal bmi;

    @TableField("waist_cm")
    private BigDecimal waistCm;

    @TableField("chest_cm")
    private BigDecimal chestCm;

    @TableField("hip_cm")
    private BigDecimal hipCm;

    @TableField("arm_cm")
    private BigDecimal armCm;

    @TableField("thigh_cm")
    private BigDecimal thighCm;

    @TableField("measurement_date")
    private LocalDate measurementDate;

    @TableField("measurement_type")
    private String measurementType;

    @TableField("notes")
    private String notes;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    @TableField("deleted")
    private Integer deleted;

    // 非数据库字段
    @TableField(exist = false)
    private String memberName; // 会员姓名

    @TableField(exist = false)
    private String planName; // 计划名称
} 