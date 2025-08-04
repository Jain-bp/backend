package com.blackpink.gym.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 人脸信息实体类
 */
@Data
@TableName("face_info")
public class FaceInfo {
    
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
     * 人脸特征数据（Base64编码）
     */
    @TableField("face_features")
    private String faceFeatures;
    
    /**
     * 人脸图片路径
     */
    @TableField("face_image_path")
    private String faceImagePath;
    
    /**
     * 人脸识别置信度阈值
     */
    @TableField("confidence_threshold")
    private Double confidenceThreshold;
    
    /**
     * 状态：1-启用，0-禁用
     */
    @TableField("status")
    private Integer status;
    
    /**
     * 最后识别时间
     */
    @TableField("last_recognition_time")
    private LocalDateTime lastRecognitionTime;
    
    /**
     * 识别次数
     */
    @TableField("recognition_count")
    private Integer recognitionCount;
    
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