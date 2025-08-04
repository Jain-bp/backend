package com.blackpink.gym.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 门店实体类
 */
@Data
@TableName("stores")
public class Store {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 门店名称
     */
    private String storeName;
    
    /**
     * 门店编码
     */
    private String storeCode;
    
    /**
     * 门店地址
     */
    private String address;
    
    /**
     * 联系电话
     */
    private String phone;
    
    /**
     * 营业时间
     */
    private String businessHours;
    
    /**
     * 门店描述
     */
    private String description;
    
    /**
     * 门店状态：1-营业中，0-暂停营业
     */
    private Integer status;
    
    /**
     * 是否默认门店：1-是，0-否
     */
    private Integer isDefault;
    
    /**
     * 排序序号
     */
    private Integer sortOrder;
    
    /**
     * 最大容量
     */
    private Integer maxCapacity;
    
    /**
     * 繁忙阈值
     */
    private Integer busyThreshold;
    
    /**
     * 爆满阈值
     */
    private Integer fullThreshold;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
} 