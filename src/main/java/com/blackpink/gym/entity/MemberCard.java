package com.blackpink.gym.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 会员卡实体类
 */
@Data
@TableName("member_cards")
public class MemberCard {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 会员ID
     */
    private Long memberId;
    
    /**
     * 会员编号
     */
    private String memberNo;
    
    /**
     * 卡类型ID
     */
    private Long cardTypeId;
    
    /**
     * 卡号
     */
    private String cardNumber;
    
    /**
     * 卡名称
     */
    private String cardName;
    
    /**
     * 卡类型
     */
    private CardType cardType;
    
    /**
     * 总次数（次卡专用）
     */
    private Integer totalCount;
    
    /**
     * 已使用次数
     */
    private Integer usedCount;
    
    /**
     * 剩余次数
     */
    private Integer remainingTimes;
    
    /**
     * 购买价格
     */
    private BigDecimal purchasePrice;
    
    /**
     * 开始日期
     */
    private LocalDate startDate;
    
    /**
     * 过期日期
     */
    private LocalDate expireDate;
    
    /**
     * 过期时间
     */
    private LocalDateTime expireTime;
    
    /**
     * 状态
     */
    private Status status;
    
    /**
     * 购买时间
     */
    private LocalDateTime purchaseTime;
    
    /**
     * 激活时间
     */
    private LocalDateTime activateTime;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 卡类型枚举
     */
    public enum CardType {
        TIMES,    // 次卡
        MONTHLY,  // 月卡
        YEARLY,   // 年卡
        TRAINER   // 私教卡
    }

    /**
     * 状态枚举
     */
    public enum Status {
        ACTIVE,     // 激活
        EXPIRED,    // 过期
        SUSPENDED   // 暂停
    }
} 