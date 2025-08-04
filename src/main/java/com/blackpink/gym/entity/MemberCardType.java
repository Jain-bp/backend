package com.blackpink.gym.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 会员卡类型实体类
 */
@Data
@TableName("member_card_types")
public class MemberCardType {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 卡类型名称
     */
    private String cardName;
    
    /**
     * 卡类型：TIMES-次卡，WEEKLY-周卡，MONTHLY-月卡，YEARLY-年卡
     */
    private String cardType;
    
    /**
     * 使用次数（次卡专用）
     */
    private Integer cardCount;
    
    /**
     * 有效期天数
     */
    private Integer validityDays;
    
    /**
     * 卡价格
     */
    private BigDecimal price;
    
    /**
     * 卡描述
     */
    private String description;
    
    /**
     * 卡特权（JSON格式）
     */
    private String features;
    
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