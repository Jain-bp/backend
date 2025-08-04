package com.blackpink.gym.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 会员当前状态实体类
 * 用于跟踪会员是否在场
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("t_member_presence_status")
public class MemberPresenceStatus {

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
     * 是否在场
     */
    @TableField("is_present")
    private Boolean isPresent;

    /**
     * 当前状态：IN-在场，OUT-不在场
     */
    @TableField("current_status")
    private PresenceStatus currentStatus;

    /**
     * 会话计数
     */
    @TableField("session_count")
    private Integer sessionCount;

    /**
     * 进场时间
     */
    @TableField("entry_time")
    private LocalDateTime entryTime;

    /**
     * 进场设备ID
     */
    @TableField("entry_device_id")
    private Long entryDeviceId;

    /**
     * 进场设备名称
     */
    @TableField("entry_device_name")
    private String entryDeviceName;

    /**
     * 出场时间
     */
    @TableField("exit_time")
    private LocalDateTime exitTime;

    /**
     * 出场设备ID
     */
    @TableField("exit_device_id")
    private Long exitDeviceId;

    /**
     * 出场设备名称
     */
    @TableField("exit_device_name")
    private String exitDeviceName;



    /**
     * 最后进场设备ID
     */
    @TableField("last_entry_device_id")
    private Long lastEntryDeviceId;

    /**
     * 最后进场设备名称
     */
    @TableField("last_entry_device_name")
    private String lastEntryDeviceName;

    /**
     * 最后进场时间
     */
    @TableField("last_entry_time")
    private LocalDateTime lastEntryTime;

    /**
     * 最后出场设备ID
     */
    @TableField("last_exit_device_id")
    private Long lastExitDeviceId;

    /**
     * 最后出场设备名称
     */
    @TableField("last_exit_device_name")
    private String lastExitDeviceName;

    /**
     * 最后出场时间
     */
    @TableField("last_exit_time")
    private LocalDateTime lastExitTime;

    /**
     * 总在场时长（分钟）
     */
    @TableField("total_duration_minutes")
    private Integer totalDurationMinutes;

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
     * 在场状态枚举
     */
    public enum PresenceStatus {
        IN,  // 在场
        OUT  // 不在场
    }
} 