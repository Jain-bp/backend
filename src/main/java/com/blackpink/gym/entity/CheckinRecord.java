package com.blackpink.gym.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 签到记录实体类
 */
@Data
@TableName("checkin_record")
public class CheckinRecord {
    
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
     * 签到类型：FACE-刷脸签到，NORMAL-普通签到，CARD-刷卡签到
     */
    @TableField("checkin_type")
    private String checkinType;
    
    /**
     * 签到时间
     */
    @TableField("checkin_time")
    private LocalDateTime checkinTime;
    
    /**
     * 签到状态：1-成功，0-失败
     */
    @TableField("status")
    private Integer status;
    
    /**
     * 人脸识别置信度（刷脸签到时使用）
     */
    @TableField("face_confidence")
    private Double faceConfidence;
    
    /**
     * 签到设备信息
     */
    @TableField("device_info")
    private String deviceInfo;
    
    /**
     * 签到IP地址
     */
    @TableField("ip_address")
    private String ipAddress;
    
    /**
     * 签到地点
     */
    @TableField("location")
    private String location;
    
    /**
     * 失败原因（签到失败时记录）
     */
    @TableField("failure_reason")
    private String failureReason;
    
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
     * 是否删除：1-已删除，0-未删除
     */
    @TableField("deleted")
    @TableLogic
    private Integer deleted;
    
    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
} 