package com.blackpink.gym.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 健身计划实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("fitness_plan")
public class FitnessPlan {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("plan_name")
    private String planName;

    @TableField("member_id")
    private Long memberId;

    @TableField("member_number")
    private String memberNumber;

    @TableField("plan_type")
    private String planType;

    @TableField("goal_description")
    private String goalDescription;

    @TableField("duration_weeks")
    private Integer durationWeeks;

    @TableField("target_weight")
    private BigDecimal targetWeight;

    @TableField("target_body_fat")
    private BigDecimal targetBodyFat;

    @TableField("status")
    private String status;

    @TableField("trainer_id")
    private Long trainerId;

    @TableField("start_date")
    private LocalDate startDate;

    @TableField("end_date")
    private LocalDate endDate;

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
    private String trainerName; // 教练姓名
} 