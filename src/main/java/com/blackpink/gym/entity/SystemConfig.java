package com.blackpink.gym.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统配置实体类
 */
@Data
@TableName("system_config")
public class SystemConfig {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 配置键
     */
    private String configKey;
    
    /**
     * 配置值
     */
    private String configValue;
    
    /**
     * 配置类型：STRING-字符串，NUMBER-数字，BOOLEAN-布尔值，JSON-JSON对象
     */
    private String configType;
    
    /**
     * 配置描述
     */
    private String description;
    
    /**
     * 配置分类
     */
    private String category;
    
    /**
     * 是否系统配置：1-系统配置，0-业务配置
     */
    private Integer isSystem;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
} 