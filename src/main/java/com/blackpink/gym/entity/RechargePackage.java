package com.blackpink.gym.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 充值套餐实体类
 */
@Data
@TableName("recharge_packages")
public class RechargePackage {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 套餐名称
     */
    private String packageName;
    
    /**
     * 套餐类型：BALANCE-余额充值，TRAINER_COURSE-私教课程
     */
    private String packageType;
    
    /**
     * 充值金额
     */
    private BigDecimal amount;
    
    /**
     * 赠送金额
     */
    private BigDecimal bonus;
    
    /**
     * 课程节数（私教套餐专用）
     */
    private Integer courseCount;
    
    /**
     * 单节课价格（私教套餐专用）
     */
    private BigDecimal unitPrice;
    
    /**
     * 有效期天数（私教套餐专用）
     */
    private Integer validityDays;
    
    /**
     * 套餐描述
     */
    private String description;
    
    /**
     * 套餐状态：1-有效，0-无效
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