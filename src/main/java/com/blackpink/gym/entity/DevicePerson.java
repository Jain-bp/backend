package com.blackpink.gym.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 设备人员实体类
 * 对应人脸识别设备的人员管理API
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("device_person")
public class DevicePerson {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 设备人员ID（设备中的ID）
     */
    @TableField("device_person_id")
    private String devicePersonId;

    /**
     * 人员名称
     */
    @TableField("name")
    private String name;

    /**
     * 人员卡号
     */
    @TableField("idcard_num")
    private String idcardNum;

    /**
     * 身份证号
     */
    @TableField("id_number")
    private String idNumber;

    /**
     * 手机号
     */
    @TableField("phone")
    private String phone;

    /**
     * 用户密码
     */
    @TableField("password")
    private String password;

    /**
     * 人员备注
     */
    @TableField("tag")
    private String tag;

    /**
     * 人员类型：0-长期人员，1-临时员工
     */
    @TableField("role")
    private Integer role;

    /**
     * 单一验证方式 - 人像验证：1-关，2-开
     */
    @TableField("face_permission")
    private Integer facePermission;

    /**
     * 单一验证方式 - 刷卡验证：1-关，2-开
     */
    @TableField("id_card_permission")
    private Integer idCardPermission;

    /**
     * 单一验证方式 - 身份证验证：1-关，2-开
     */
    @TableField("id_number_permission")
    private Integer idNumberPermission;

    /**
     * 单一验证方式 - 密码验证：1-关，2-开
     */
    @TableField("password_permission")
    private Integer passwordPermission;

    /**
     * 单一验证方式 - 指纹验证：1-关，2-开
     */
    @TableField("finger_permission")
    private Integer fingerPermission;

    /**
     * 二维码比对：1-关，2-开
     */
    @TableField("qr_code_permission")
    private Integer qrCodePermission;

    /**
     * 复合验证方式 - 人像&卡验证：1-关，2-开
     */
    @TableField("face_and_card_permission")
    private Integer faceAndCardPermission;

    /**
     * 刷卡+密码开门权限：1-关，2-开
     */
    @TableField("card_and_password_permission")
    private Integer cardAndPasswordPermission;

    /**
     * 人像+二维码开门权限：1-关，2-开
     */
    @TableField("face_and_qr_code_permission")
    private Integer faceAndQrCodePermission;

    /**
     * 人像+指纹权限：1-关，2-开
     */
    @TableField("face_and_finger_permission")
    private Integer faceAndFingerPermission;

    /**
     * 二维码内容
     */
    @TableField("qr_code")
    private String qrCode;

    /**
     * 关联的计划表ID
     */
    @TableField("schedule_id")
    private String scheduleId;

    /**
     * 有效期开始时间
     */
    @TableField("start_time")
    private LocalDateTime startTime;

    /**
     * 有效期结束时间
     */
    @TableField("end_time")
    private LocalDateTime endTime;

    /**
     * 时间段权限（JSON格式）
     */
    @TableField("passtime")
    private String passtime;

    /**
     * 关联的会员ID
     */
    @TableField("member_id")
    private Long memberId;

    /**
     * 关联的设备ID
     */
    @TableField("device_id")
    private Long deviceId;

    /**
     * 同步状态：0-未同步，1-已同步，2-同步失败
     */
    @TableField("sync_status")
    private Integer syncStatus;

    /**
     * 同步时间
     */
    @TableField("sync_time")
    private LocalDateTime syncTime;

    /**
     * 同步错误信息
     */
    @TableField("sync_error")
    private String syncError;

    /**
     * 状态：0-停用，1-启用
     */
    @TableField("status")
    private Integer status;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    @TableField("deleted")
    private Integer deleted;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

    // ========== 扩展字段（非数据库字段） ==========
    
    /**
     * 关联的会员信息
     */
    @TableField(exist = false)
    private Member member;
    
    /**
     * 会员姓名（冗余字段，用于显示）
     */
    @TableField(exist = false)
    private String memberName;
    
    /**
     * 会员编号（冗余字段，用于显示）
     */
    @TableField(exist = false)
    private String memberNumber;
    
    /**
     * 关联的设备信息
     */
    @TableField(exist = false)
    private AccessControlDevice device;
    
    /**
     * 设备名称（冗余字段，用于显示）
     */
    @TableField(exist = false)
    private String deviceName;
    
    /**
     * 会员卡类型（从会员卡信息获取）
     */
    @TableField(exist = false)
    private String cardType;
    
    /**
     * 会员卡到期时间（从会员卡信息获取）
     */
    @TableField(exist = false)
    private LocalDateTime cardExpireTime;
    
    /**
     * 会员卡状态（从会员卡信息获取）
     */
    @TableField(exist = false)
    private Integer cardStatus;
    
    /**
     * 会员剩余时长（分钟）
     */
    @TableField(exist = false)
    private Integer remainingMinutes;
    
    /**
     * 会员剩余次数
     */
    @TableField(exist = false)
    private Integer remainingTimes;
    
    /**
     * 会员当前余额
     */
    @TableField(exist = false)
    private java.math.BigDecimal memberBalance;
    
    // ========== 便捷方法 ==========
    
    /**
     * 是否启用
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
     * 是否有关联会员
     */
    public boolean hasMember() {
        return memberId != null;
    }
    
    /**
     * 是否有人脸权限
     */
    public boolean hasFacePermission() {
        return facePermission != null && facePermission == 2;
    }
    
    /**
     * 是否有刷卡权限
     */
    public boolean hasCardPermission() {
        return idCardPermission != null && idCardPermission == 2;
    }
    
    /**
     * 获取同步状态描述
     */
    public String getSyncStatusDesc() {
        if (syncStatus == null) {
            return "未知";
        }
        switch (syncStatus) {
            case 0: return "未同步";
            case 1: return "已同步";
            case 2: return "同步失败";
            default: return "未知";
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
            case 0: return "停用";
            case 1: return "启用";
            default: return "未知";
        }
    }
    
    /**
     * 获取人员类型描述
     */
    public String getRoleDesc() {
        if (role == null) {
            return "未知";
        }
        switch (role) {
            case 0: return "长期人员";
            case 1: return "临时员工";
            default: return "未知";
        }
    }
    
    /**
     * 获取权限配置描述
     */
    public String getPermissionDesc() {
        StringBuilder sb = new StringBuilder();
        if (hasFacePermission()) sb.append("人脸 ");
        if (hasCardPermission()) sb.append("刷卡 ");
        if (passwordPermission != null && passwordPermission == 2) sb.append("密码 ");
        if (fingerPermission != null && fingerPermission == 2) sb.append("指纹 ");
        if (qrCodePermission != null && qrCodePermission == 2) sb.append("二维码 ");
        
        return sb.length() > 0 ? sb.toString().trim() : "无权限";
    }
    
    /**
     * 检查是否即将过期
     */
    public boolean isExpiringSoon(int days) {
        if (endTime == null) {
            return false;
        }
        return endTime.isBefore(LocalDateTime.now().plusDays(days));
    }
    
    /**
     * 检查是否已过期
     */
    public boolean isExpired() {
        if (endTime == null) {
            return false;
        }
        return endTime.isBefore(LocalDateTime.now());
    }
    
    /**
     * 获取有效期状态描述
     */
    public String getValidityStatusDesc() {
        if (endTime == null) {
            return "永久有效";
        }
        
        LocalDateTime now = LocalDateTime.now();
        if (endTime.isBefore(now)) {
            return "已过期";
        } else if (endTime.isBefore(now.plusDays(7))) {
            return "即将过期";
        } else {
            return "有效";
        }
    }
} 