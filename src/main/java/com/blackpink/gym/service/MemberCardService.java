package com.blackpink.gym.service;

import com.blackpink.gym.entity.Member;
import com.blackpink.gym.entity.MemberCardUsageLog;

import java.util.List;
import java.util.Map;

/**
 * 会员多卡类型管理服务接口
 */
public interface MemberCardService {

    /**
     * 获取会员当前有效的卡类型（按优先级排序）
     */
    List<String> getMemberValidCardTypes(Long memberId);

    /**
     * 获取会员当前应该优先使用的卡类型
     */
    String getCurrentPriorityCardType(Long memberId);

    /**
     * 会员使用卡（签到/消费），自动按优先级扣费
     * @param memberId 会员ID
     * @param usageMinutes 使用分钟数（如果是次卡则传1，表示使用1次）
     * @param description 使用说明
     * @return 使用结果信息
     */
    Map<String, Object> useMemberCard(Long memberId, Integer usageMinutes, String description);

    /**
     * 获取会员卡状态详情
     */
    Map<String, Object> getMemberCardStatus(Long memberId);

    /**
     * 充值指定类型的卡
     * @param memberId 会员ID
     * @param cardType 卡类型：TIMES, WEEK, MONTH, YEAR, MINUTE
     * @param amount 充值数量（次数、天数或分钟数）
     * @return 充值结果
     */
    boolean rechargeCard(Long memberId, String cardType, Integer amount);

    /**
     * 获取会员卡使用记录
     */
    List<MemberCardUsageLog> getMemberCardUsageLog(Long memberId, Integer limit);

    /**
     * 检查会员是否有可用的卡
     */
    boolean hasValidCard(Long memberId);

    /**
     * 获取会员卡到期提醒信息
     */
    List<String> getCardExpiryWarnings(Long memberId);

    /**
     * 批量更新过期卡状态
     */
    void updateExpiredCards();
} 