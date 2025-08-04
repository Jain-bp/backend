package com.blackpink.gym.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 会员私教课程实体类
 */
@Data
@TableName("member_trainer_courses")
public class MemberTrainerCourse {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 会员ID
     */
    private Long memberId;
    
    /**
     * 私教ID
     */
    private Long trainerId;
    
    /**
     * 套餐ID
     */
    private Long packageId;
    
    /**
     * 总课时数
     */
    private Integer totalCourses;
    
    /**
     * 已使用课时数
     */
    private Integer usedCourses;
    
    /**
     * 剩余课时数
     */
    private Integer remainingCourses;
    
    /**
     * 单节课价格
     */
    private BigDecimal unitPrice;
    
    /**
     * 过期时间
     */
    private LocalDateTime expireTime;
    
    /**
     * 状态：1-有效，0-过期
     */
    private Integer status;
    
    /**
     * 购买时间
     */
    private LocalDateTime purchaseTime;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
} 