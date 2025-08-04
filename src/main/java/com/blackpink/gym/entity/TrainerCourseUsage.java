package com.blackpink.gym.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 私教课程使用记录实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("t_trainer_course_usage")
public class TrainerCourseUsage {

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
     * 教练ID
     */
    @TableField("trainer_id")
    private Long trainerId;

    /**
     * 课程ID
     */
    @TableField("course_id")
    private Long courseId;

    /**
     * 预约ID
     */
    @TableField("appointment_id")
    private Long appointmentId;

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
     * 课程名称
     */
    @TableField("course_name")
    private String courseName;

    /**
     * 预约开始时间
     */
    @TableField("scheduled_start_time")
    private LocalDateTime scheduledStartTime;

    /**
     * 预约结束时间
     */
    @TableField("scheduled_end_time")
    private LocalDateTime scheduledEndTime;

    /**
     * 实际开始时间
     */
    @TableField("actual_start_time")
    private LocalDateTime actualStartTime;

    /**
     * 实际结束时间
     */
    @TableField("actual_end_time")
    private LocalDateTime actualEndTime;

    /**
     * 实际时长（分钟）
     */
    @TableField("duration_minutes")
    private Integer durationMinutes;

    /**
     * 课程状态
     */
    @TableField("course_status")
    private CourseStatus courseStatus;

    /**
     * 扣减状态
     */
    @TableField("deduct_status")
    private DeductStatus deductStatus;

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
     * 课程状态枚举
     */
    public enum CourseStatus {
        SCHEDULED,    // 已预约
        IN_PROGRESS,  // 进行中
        COMPLETED,    // 已完成
        CANCELLED     // 已取消
    }

    /**
     * 扣减状态枚举
     */
    public enum DeductStatus {
        NOT_DEDUCTED,  // 未扣减
        DEDUCTED,      // 已扣减
        REFUNDED       // 已退款
    }
} 