package com.blackpink.gym.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 进出场记录实体类
 * 记录会员的进出场时间和计费信息
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("access_record")
public class AccessRecord {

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
    @TableField("member_number")
    private String memberNumber;

    /**
     * 会员姓名
     */
    @TableField("member_name")
    private String memberName;

    /**
     * 设备人员ID
     */
    @TableField("device_person_id")
    private Long devicePersonId;

    /**
     * 设备中的人员ID
     */
    @TableField("device_person_code")
    private String devicePersonCode;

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
     * 进出场类型：1-进场，2-出场
     */
    @TableField("access_type")
    private Integer accessType;

    /**
     * 进出场时间
     */
    @TableField("access_time")
    private LocalDateTime accessTime;

    /**
     * 识别方式：1-人脸识别，2-刷卡，3-密码，4-复合验证
     */
    @TableField("recognition_type")
    private Integer recognitionType;

    /**
     * 识别置信度
     */
    @TableField("confidence")
    private Double confidence;

    /**
     * 温度（如果设备支持）
     */
    @TableField("temperature")
    private Double temperature;

    /**
     * 会员当前卡类型
     */
    @TableField("card_type")
    private String cardType;

    /**
     * 使用时长（分钟）
     */
    @TableField("duration_minutes")
    private Integer durationMinutes;

    /**
     * 计费金额
     */
    @TableField("billing_amount")
    private BigDecimal billingAmount;

    /**
     * 计费类型：MINUTE-分钟计费，TIMES-次卡，PERIOD-期卡
     */
    @TableField("billing_type")
    private String billingType;

    /**
     * 计费状态：0-未计费，1-已计费，2-计费失败
     */
    @TableField("billing_status")
    private Integer billingStatus;

    /**
     * 计费时间
     */
    @TableField("billing_time")
    private LocalDateTime billingTime;

    /**
     * 会员剩余时长（分钟）
     */
    @TableField("remaining_minutes")
    private Integer remainingMinutes;

    /**
     * 会员剩余次数
     */
    @TableField("remaining_times")
    private Integer remainingTimes;

    /**
     * 会员卡到期时间
     */
    @TableField("card_expire_time")
    private LocalDateTime cardExpireTime;

    /**
     * 匹配的入场记录ID（出场时关联）
     */
    @TableField("entry_record_id")
    private Long entryRecordId;

    /**
     * 设备IP地址
     */
    @TableField("device_ip")
    private String deviceIp;

    /**
     * 设备序列号
     */
    @TableField("device_serial")
    private String deviceSerial;

    /**
     * 人脸照片URL（识别时的照片）
     */
    @TableField("face_photo_url")
    private String facePhotoUrl;

    /**
     * 验证结果：0-失败，1-成功
     */
    @TableField("verify_result")
    private Integer verifyResult;

    /**
     * 验证失败原因
     */
    @TableField("verify_fail_reason")
    private String verifyFailReason;

    /**
     * 是否异常记录：0-正常，1-异常
     */
    @TableField("is_abnormal")
    private Integer isAbnormal;

    /**
     * 异常原因
     */
    @TableField("abnormal_reason")
    private String abnormalReason;

    /**
     * 处理状态：0-未处理，1-已处理
     */
    @TableField("process_status")
    private Integer processStatus;

    /**
     * 处理时间
     */
    @TableField("process_time")
    private LocalDateTime processTime;

    /**
     * 处理人员ID
     */
    @TableField("process_user_id")
    private Long processUserId;

    /**
     * 处理备注
     */
    @TableField("process_remark")
    private String processRemark;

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
} 