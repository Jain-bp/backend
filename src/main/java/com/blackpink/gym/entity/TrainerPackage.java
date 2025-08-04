package com.blackpink.gym.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 私教套餐实体类
 */
@Data
@TableName("trainer_packages")
public class TrainerPackage {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 套餐名称
     */
    private String packageName;
    
    /**
     * 套餐类型
     */
    private String packageType;
    
    /**
     * 课程节数
     */
    private Integer courseCount;
    
    /**
     * 套餐总价
     */
    private BigDecimal totalPrice;
    
    /**
     * 单节课价格
     */
    private BigDecimal unitPrice;
    
    /**
     * 有效期天数
     */
    private Integer validityDays;
    
    /**
     * 套餐描述
     */
    private String description;
    
    /**
     * 状态：1-有效，0-无效
     */
    private Integer status;
    
    /**
     * 排序序号
     */
    private Integer sortOrder;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
} 