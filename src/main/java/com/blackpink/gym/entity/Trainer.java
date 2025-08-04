package com.blackpink.gym.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 私教实体类
 */
@Data
@TableName("trainers")
public class Trainer {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 私教姓名
     */
    private String name;
    
    /**
     * 联系电话
     */
    private String phone;
    
    /**
     * 专业特长
     */
    private String specialty;
    
    /**
     * 私教介绍
     */
    private String description;
    
    /**
     * 头像URL
     */
    private String avatar;
    
    /**
     * 每小时价格
     */
    private BigDecimal pricePerHour;
    
    /**
     * 状态：1-在职，0-离职
     */
    private Integer status;
    
    /**
     * 所属门店ID
     */
    private Long storeId;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
} 