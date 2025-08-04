package com.blackpink.gym.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 统一套餐实体类
 */
@Data
@TableName("packages")
public class Package {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 套餐名称
     */
    private String packageName;
    
    /**
     * 套餐类型：BALANCE-余额充值，MEMBER_CARD-会员卡，TRAINER_COURSE-私教课程
     */
    private String packageType;
    
    /**
     * 套餐分类：TIMES-次卡，WEEKLY-周卡，MONTHLY-月卡，YEARLY-年卡（会员卡专用）
     */
    private String packageCategory;
    
    /**
     * 套餐价格
     */
    private BigDecimal price;
    
    /**
     * 原价格（用于显示折扣）
     */
    private BigDecimal originalPrice;
    
    /**
     * 折扣百分比（0-100，如20表示8折）
     */
    private Integer discountPercent;
    
    /**
     * 套餐描述
     */
    private String description;
    
    /**
     * 套餐特权（JSON格式）
     */
    private String features;
    
    /**
     * 充值金额（余额充值专用）
     */
    private BigDecimal amount;
    
    /**
     * 赠送金额（余额充值专用）
     */
    private BigDecimal bonus;
    
    /**
     * 使用次数（次卡专用）
     */
    private Integer cardCount;
    
    /**
     * 有效期天数（会员卡专用）
     */
    private Integer validityDays;
    
    /**
     * 课程节数（私教课程专用）
     */
    private Integer courseCount;
    
    /**
     * 单节课价格（私教课程专用）
     */
    private BigDecimal unitPrice;
    
    /**
     * 课程有效期天数（私教课程专用）
     */
    private Integer courseValidityDays;
    
    /**
     * 状态：1-有效，0-无效
     */
    private Integer status;
    
    /**
     * 排序序号
     */
    private Integer sortOrder;
    
    /**
     * 是否推荐：1-推荐，0-普通
     */
    private Integer isRecommended;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
} 