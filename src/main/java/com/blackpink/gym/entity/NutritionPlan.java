package com.blackpink.gym.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 营养计划实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("nutrition_plan")
public class NutritionPlan {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("plan_name")
    private String planName;

    @TableField("member_id")
    private Long memberId;

    @TableField("fitness_plan_id")
    private Long fitnessPlanId;

    @TableField("daily_calories")
    private Integer dailyCalories;

    @TableField("protein_g")
    private Integer proteinG;

    @TableField("carbs_g")
    private Integer carbsG;

    @TableField("fat_g")
    private Integer fatG;

    @TableField("fiber_g")
    private Integer fiberG;

    @TableField("water_ml")
    private Integer waterMl;

    @TableField("meal_count")
    private Integer mealCount;

    @TableField("plan_description")
    private String planDescription;

    @TableField("dietary_restrictions")
    private String dietaryRestrictions;

    @TableField("status")
    private String status;

    @TableField("start_date")
    private LocalDate startDate;

    @TableField("end_date")
    private LocalDate endDate;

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
    private String fitnessPlanName; // 健身计划名称
} 