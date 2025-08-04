package com.blackpink.gym.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 场馆信息配置实体类
 */
@Data
@TableName("gym_info_config")
public class GymInfoConfig {
    
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 场馆名称
     */
    @TableField("gym_name")
    private String gymName;
    
    /**
     * 场馆Logo URL
     */
    @TableField("gym_logo")
    private String gymLogo;
    
    /**
     * 场馆标语
     */
    @TableField("gym_slogan")
    private String gymSlogan;
    
    /**
     * 联系电话
     */
    @TableField("phone")
    private String phone;
    
    /**
     * 营业时间
     */
    @TableField("business_hours")
    private String businessHours;
    
    /**
     * 场馆地址
     */
    @TableField("address")
    private String address;
    
    /**
     * 特色服务标签，JSON数组格式
     */
    @TableField("features")
    private String features;
    
    /**
     * 状态文本，如"在线会员"、"当前空闲"
     */
    @TableField("status_text")
    private String statusText;
    
    /**
     * 是否启用：0-禁用，1-启用
     */
    @TableField("enabled")
    private Boolean enabled;
    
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
     * 创建人
     */
    @TableField("create_by")
    private String createBy;
    
    /**
     * 更新人
     */
    @TableField("update_by")
    private String updateBy;
    
    // 非数据库字段，用于前端展示
    @TableField(exist = false)
    private List<String> featureList;
} 