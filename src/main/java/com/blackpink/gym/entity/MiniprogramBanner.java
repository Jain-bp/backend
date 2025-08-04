package com.blackpink.gym.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 小程序轮播图配置实体类
 */
@Data
@TableName("miniprogram_banner")
public class MiniprogramBanner {
    
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 轮播图标题
     */
    @TableField("title")
    private String title;
    
    /**
     * 轮播图描述
     */
    @TableField("description")
    private String description;
    
    /**
     * 图片URL
     */
    @TableField("image_url")
    private String imageUrl;
    
    /**
     * 链接类型：page-页面跳转, url-外部链接, none-无链接
     */
    @TableField("link_type")
    private String linkType;
    
    /**
     * 跳转链接
     */
    @TableField("link_url")
    private String linkUrl;
    
    /**
     * 排序顺序，数字越小越靠前
     */
    @TableField("sort_order")
    private Integer sortOrder;
    
    /**
     * 是否启用：0-禁用，1-启用
     */
    @TableField("enabled")
    private Boolean enabled;
    
    /**
     * 生效开始时间
     */
    @TableField("start_time")
    private LocalDateTime startTime;
    
    /**
     * 生效结束时间
     */
    @TableField("end_time")
    private LocalDateTime endTime;
    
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
} 