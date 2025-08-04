package com.blackpink.gym.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 设备人员人脸信息实体类
 * 对应设备API的人脸信息
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("device_person_face")
public class DevicePersonFace {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 关联的设备人员ID
     */
    @TableField("device_person_id")
    private Long devicePersonId;

    /**
     * 人脸ID（设备中的ID）
     */
    @TableField("face_id")
    private String faceId;

    /**
     * 人脸照片URL
     */
    @TableField("face_url")
    private String faceUrl;

    /**
     * 人脸照片Base64编码
     */
    @TableField("face_base64")
    private String faceBase64;

    /**
     * 是否宽松检测：true-宽松，false-严格
     */
    @TableField("is_easy_way")
    private Boolean isEasyWay;

    /**
     * 人脸框位置信息（JSON格式）
     * 格式：{"bottom":206,"empty":false,"left":100,"right":407,"top":95}
     */
    @TableField("bbox")
    private String bbox;

    /**
     * 人脸特征值
     */
    @TableField("face_features")
    private String faceFeatures;

    /**
     * 人脸类型：1-注册照1，2-注册照2，3-注册照3
     */
    @TableField("face_type")
    private Integer faceType;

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
} 