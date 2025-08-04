package com.blackpink.gym.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 会员进出场详细记录实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("t_member_access_detail")
public class MemberAccessDetail {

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
     * 设备ID
     */
    @TableField("device_id")
    private Long deviceId;

    /**
     * 设备名称
     */
    @TableField("device_name")
    private String deviceName;

    /**
     * 设备序列号
     */
    @TableField("device_serial_number")
    private String deviceSerialNumber;

    /**
     * 设备IP地址
     */
    @TableField("device_ip")
    private String deviceIp;

    /**
     * 进出类型：ENTRY-进场，EXIT-出场
     */
    @TableField("access_type")
    private AccessType accessType;

    /**
     * 识别方式：face, card, finger等
     */
    @TableField("identify_type")
    private String identifyType;

    /**
     * 识别结果
     */
    @TableField("identify_result")
    private IdentifyResult identifyResult;

    /**
     * 进出时间
     */
    @TableField("access_time")
    private LocalDateTime accessTime;

    /**
     * 会话ID（同一次进出的唯一标识）
     */
    @TableField("session_id")
    private String sessionId;

    /**
     * 本次在场时长（分钟，仅EXIT记录有效）
     */
    @TableField("duration_minutes")
    private Integer durationMinutes;

    /**
     * 会员卡类型
     */
    @TableField("member_card_type")
    private MemberCardType memberCardType;

    /**
     * 使用的会员卡ID
     */
    @TableField("member_card_id")
    private Long memberCardId;

    /**
     * 现场照片路径
     */
    @TableField("photo_path")
    private String photoPath;

    /**
     * 完整的回调数据
     */
    @TableField("callback_data")
    private String callbackData;

    /**
     * 是否已处理：0-未处理，1-已处理
     */
    @TableField("processed")
    private Boolean processed;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 进出类型枚举
     */
    public enum AccessType {
        ENTRY,  // 进场
        EXIT    // 出场
    }

    /**
     * 识别结果枚举
     */
    public enum IdentifyResult {
        SUCCESS,  // 成功
        FAILED    // 失败
    }

    /**
     * 会员卡类型枚举
     */
    public enum MemberCardType {
        MINUTE,   // 计时卡
        TIMES,    // 次卡
        MONTHLY,  // 月卡
        YEARLY,   // 年卡
        TRAINER   // 私教卡
    }
} 