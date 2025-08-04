package com.blackpink.gym.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * 会员与设备人员关联实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("member_person_relation")
public class MemberPersonRelation {

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 会员ID
     */
    @TableField("member_id")
    private Long memberId;

    /**
     * 设备人员ID
     */
    @TableField("device_person_id")
    private Long devicePersonId;

    /**
     * 设备ID
     */
    @TableField("device_id")
    private Long deviceId;

    /**
     * 关联类型：1-自动关联，2-手动关联
     */
    @TableField("relation_type")
    private Integer relationType;

    /**
     * 状态：1-有效，0-无效
     */
    @TableField("status")
    private Integer status;

    /**
     * 同步状态：0-未同步，1-已同步，2-同步失败
     */
    @TableField("sync_status")
    private Integer syncStatus;

    /**
     * 绑定时间
     */
    @TableField("bind_time")
    private LocalDateTime bindTime;

    /**
     * 解绑时间
     */
    @TableField("unbind_time")
    private LocalDateTime unbindTime;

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

    // 关联对象（非数据库字段）
    
    /**
     * 会员信息
     */
    @TableField(exist = false)
    private Member member;

    /**
     * 设备人员信息
     */
    @TableField(exist = false)
    private DevicePerson devicePerson;

    /**
     * 设备信息
     */
    @TableField(exist = false)
    private AccessControlDevice device;

    // 便捷方法

    /**
     * 是否有效
     */
    public boolean isActive() {
        return status != null && status == 1;
    }

    /**
     * 是否已同步
     */
    public boolean isSynced() {
        return syncStatus != null && syncStatus == 1;
    }

    /**
     * 是否自动关联
     */
    public boolean isAutoRelation() {
        return relationType != null && relationType == 1;
    }

    /**
     * 获取关联类型描述
     */
    public String getRelationTypeDesc() {
        if (relationType == null) {
            return "未知";
        }
        switch (relationType) {
            case 1:
                return "自动关联";
            case 2:
                return "手动关联";
            default:
                return "未知";
        }
    }

    /**
     * 获取状态描述
     */
    public String getStatusDesc() {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case 1:
                return "有效";
            case 0:
                return "无效";
            default:
                return "未知";
        }
    }

    /**
     * 获取同步状态描述
     */
    public String getSyncStatusDesc() {
        if (syncStatus == null) {
            return "未知";
        }
        switch (syncStatus) {
            case 0:
                return "未同步";
            case 1:
                return "已同步";
            case 2:
                return "同步失败";
            default:
                return "未知";
        }
    }
} 