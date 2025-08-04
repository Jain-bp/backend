package com.blackpink.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.blackpink.gym.entity.Member;
import com.blackpink.gym.entity.MemberCardUsageLog;
import com.blackpink.gym.mapper.MemberMapper;
import com.blackpink.gym.service.MemberCardService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 会员多卡类型管理服务实现
 */
@Service
public class MemberCardServiceImpl implements MemberCardService {

    @Autowired
    private MemberMapper memberMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 卡类型优先级定义（数字越小优先级越高）
     */
    private static final Map<String, Integer> CARD_PRIORITY = Map.of(
        "TIMES", 1,   // 次卡优先级最高
        "WEEK", 2,    // 周卡
        "MONTH", 3,   // 月卡
        "YEAR", 4,    // 年卡
        "MINUTE", 5   // 分钟计费优先级最低
    );

    @Override
    public List<String> getMemberValidCardTypes(Long memberId) {
        Member member = memberMapper.selectById(memberId);
        if (member == null) {
            return new ArrayList<>();
        }

        List<String> validCards = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        // 检查次卡
        if (member.getTimesCardRemaining() != null && member.getTimesCardRemaining() > 0) {
            validCards.add("TIMES");
        }

        // 不再支持周卡

        // 检查月卡
        if (member.getMonthCardExpireTime() != null && member.getMonthCardExpireTime().isAfter(now)) {
            validCards.add("MONTH");
        }

        // 检查年卡
        if (member.getYearCardExpireTime() != null && member.getYearCardExpireTime().isAfter(now)) {
            validCards.add("YEAR");
        }

        // 检查分钟卡
        if (member.getRemainingMinutes() != null && member.getRemainingMinutes() > 0) {
            validCards.add("MINUTE");
        }

        // 按优先级排序
        validCards.sort(Comparator.comparing(card -> CARD_PRIORITY.getOrDefault(card, 999)));

        return validCards;
    }

    @Override
    public String getCurrentPriorityCardType(Long memberId) {
        List<String> validCards = getMemberValidCardTypes(memberId);
        return validCards.isEmpty() ? null : validCards.get(0);
    }

    @Override
    @Transactional
    public Map<String, Object> useMemberCard(Long memberId, Integer usageMinutes, String description) {
        Member member = memberMapper.selectById(memberId);
        if (member == null) {
            throw new RuntimeException("会员不存在");
        }

        String priorityCard = getCurrentPriorityCardType(memberId);
        if (priorityCard == null) {
            throw new RuntimeException("会员没有可用的卡");
        }

        Map<String, Object> result = new HashMap<>();
        LocalDateTime now = LocalDateTime.now();

        // 记录使用前的状态
        Map<String, Object> beforeUsage = getMemberCardStatus(memberId);

        // 根据优先卡类型进行扣费
        switch (priorityCard) {
            case "TIMES":
                if (member.getTimesCardRemaining() > 0) {
                    member.setTimesCardRemaining(member.getTimesCardRemaining() - 1);
                    result.put("usedCardType", "TIMES");
                    result.put("usedAmount", 1);
                    result.put("description", "使用次卡1次");
                }
                break;
            case "WEEK":
                // 周卡只要在有效期内就可以无限使用
                result.put("usedCardType", "WEEK");
                result.put("usedAmount", usageMinutes);
                result.put("description", "使用周卡" + usageMinutes + "分钟");
                break;
            case "MONTH":
                // 月卡只要在有效期内就可以无限使用
                result.put("usedCardType", "MONTH");
                result.put("usedAmount", usageMinutes);
                result.put("description", "使用月卡" + usageMinutes + "分钟");
                break;
            case "YEAR":
                // 年卡只要在有效期内就可以无限使用
                result.put("usedCardType", "YEAR");
                result.put("usedAmount", usageMinutes);
                result.put("description", "使用年卡" + usageMinutes + "分钟");
                break;
            case "MINUTE":
                if (member.getRemainingMinutes() >= usageMinutes) {
                    member.setRemainingMinutes(member.getRemainingMinutes() - usageMinutes);
                    result.put("usedCardType", "MINUTE");
                    result.put("usedAmount", usageMinutes);
                    result.put("description", "按分钟计费" + usageMinutes + "分钟");
                } else {
                    throw new RuntimeException("剩余分钟数不足");
                }
                break;
        }

        // 更新会员的优先卡类型
        member.setPriorityCardType(getCurrentPriorityCardType(memberId));
        memberMapper.updateById(member);

        // 记录使用后的状态
        Map<String, Object> afterUsage = getMemberCardStatus(memberId);

        // 保存使用记录
        saveMemberCardUsageLog(memberId, priorityCard, 
            (Integer) result.get("usedAmount"), now, afterUsage, description);

        result.put("success", true);
        result.put("beforeUsage", beforeUsage);
        result.put("afterUsage", afterUsage);
        result.put("nextPriorityCard", getCurrentPriorityCardType(memberId));

        return result;
    }

    @Override
    public Map<String, Object> getMemberCardStatus(Long memberId) {
        Member member = memberMapper.selectById(memberId);
        if (member == null) {
            return new HashMap<>();
        }

        Map<String, Object> status = new HashMap<>();
        LocalDateTime now = LocalDateTime.now();

        // 次卡状态
        status.put("timesCardRemaining", member.getTimesCardRemaining() != null ? member.getTimesCardRemaining() : 0);
        status.put("hasValidTimesCard", member.getTimesCardRemaining() != null && member.getTimesCardRemaining() > 0);

        // 不再支持周卡

        // 月卡状态
        status.put("monthCardExpireTime", member.getMonthCardExpireTime());
        status.put("hasValidMonthCard", member.getMonthCardExpireTime() != null && member.getMonthCardExpireTime().isAfter(now));

        // 年卡状态
        status.put("yearCardExpireTime", member.getYearCardExpireTime());
        status.put("hasValidYearCard", member.getYearCardExpireTime() != null && member.getYearCardExpireTime().isAfter(now));

        // 分钟卡状态
        status.put("remainingMinutes", member.getRemainingMinutes() != null ? member.getRemainingMinutes() : 0);
        status.put("hasRemainingMinutes", member.getRemainingMinutes() != null && member.getRemainingMinutes() > 0);

        // 当前优先卡类型
        status.put("priorityCardType", getCurrentPriorityCardType(memberId));
        status.put("validCardTypes", getMemberValidCardTypes(memberId));
        status.put("hasValidCard", hasValidCard(memberId));

        return status;
    }

    @Override
    @Transactional
    public boolean rechargeCard(Long memberId, String cardType, Integer amount) {
        Member member = memberMapper.selectById(memberId);
        if (member == null) {
            throw new RuntimeException("会员不存在");
        }

        LocalDateTime now = LocalDateTime.now();

        switch (cardType) {
            case "TIMES":
                int currentTimes = member.getTimesCardRemaining() != null ? member.getTimesCardRemaining() : 0;
                member.setTimesCardRemaining(currentTimes + amount);
                break;
            case "MONTHLY":
                LocalDateTime monthExpire = member.getMonthCardExpireTime();
                if (monthExpire == null || monthExpire.isBefore(now)) {
                    member.setMonthCardExpireTime(now.plusMonths(amount));
                } else {
                    member.setMonthCardExpireTime(monthExpire.plusMonths(amount));
                }
                break;
            case "QUARTERLY":
                LocalDateTime quarterlyExpire = member.getQuarterlyCardExpireTime();
                if (quarterlyExpire == null || quarterlyExpire.isBefore(now)) {
                    member.setQuarterlyCardExpireTime(now.plusMonths(amount * 3)); // 季度=3个月
                } else {
                    member.setQuarterlyCardExpireTime(quarterlyExpire.plusMonths(amount * 3));
                }
                break;
            case "YEARLY":
                LocalDateTime yearExpire = member.getYearCardExpireTime();
                if (yearExpire == null || yearExpire.isBefore(now)) {
                    member.setYearCardExpireTime(now.plusYears(amount));
                } else {
                    member.setYearCardExpireTime(yearExpire.plusYears(amount));
                }
                break;
            case "TIMING":
                int currentMinutes = member.getRemainingMinutes() != null ? member.getRemainingMinutes() : 0;
                member.setRemainingMinutes(currentMinutes + amount);
                break;
            case "GROUP_PACKAGE":
                member.setVipLevel(amount); // 使用amount作为团包等级
                LocalDateTime groupPackageExpire = member.getVipExpireTime();
                if (groupPackageExpire == null || groupPackageExpire.isBefore(now)) {
                    member.setVipExpireTime(now.plusYears(1)); // 团包默认1年有效期
                } else {
                    member.setVipExpireTime(groupPackageExpire.plusYears(1));
                }
                break;
            case "TRAINER":
                member.setMembershipType("TRAINER_" + amount); // 设置私教标识
                break;
            default:
                throw new RuntimeException("不支持的卡类型: " + cardType);
        }

        // 更新优先卡类型
        member.setPriorityCardType(getCurrentPriorityCardType(memberId));
        
        return memberMapper.updateById(member) > 0;
    }

    @Override
    public List<MemberCardUsageLog> getMemberCardUsageLog(Long memberId, Integer limit) {
        // 这里需要创建对应的Mapper，暂时返回空列表
        return new ArrayList<>();
    }

    @Override
    public boolean hasValidCard(Long memberId) {
        return !getMemberValidCardTypes(memberId).isEmpty();
    }

    @Override
    public List<String> getCardExpiryWarnings(Long memberId) {
        Member member = memberMapper.selectById(memberId);
        if (member == null) {
            return new ArrayList<>();
        }

        List<String> warnings = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime threeDaysLater = now.plusDays(3);

        // 检查次卡
        if (member.getTimesCardRemaining() != null && member.getTimesCardRemaining() <= 3 && member.getTimesCardRemaining() > 0) {
            warnings.add("次卡余量不足，剩余" + member.getTimesCardRemaining() + "次");
        }

        // 不再支持周卡

        // 检查月卡
        if (member.getMonthCardExpireTime() != null && 
            member.getMonthCardExpireTime().isAfter(now) && 
            member.getMonthCardExpireTime().isBefore(threeDaysLater)) {
            warnings.add("月卡即将过期：" + member.getMonthCardExpireTime().toLocalDate());
        }

        // 检查年卡
        if (member.getYearCardExpireTime() != null && 
            member.getYearCardExpireTime().isAfter(now) && 
            member.getYearCardExpireTime().isBefore(threeDaysLater)) {
            warnings.add("年卡即将过期：" + member.getYearCardExpireTime().toLocalDate());
        }

        // 检查分钟余量
        if (member.getRemainingMinutes() != null && member.getRemainingMinutes() <= 60 && member.getRemainingMinutes() > 0) {
            warnings.add("剩余分钟数不足，剩余" + member.getRemainingMinutes() + "分钟");
        }

        return warnings;
    }

    @Override
    public void updateExpiredCards() {
        // 这里可以实现批量更新过期卡状态的逻辑
        // 例如：将过期的卡状态更新为无效
    }

    /**
     * 保存会员卡使用记录
     */
    private void saveMemberCardUsageLog(Long memberId, String cardType, Integer usageAmount, 
                                       LocalDateTime usageTime, Map<String, Object> remainingAfterUsage, 
                                       String description) {
        try {
            MemberCardUsageLog log = new MemberCardUsageLog();
            log.setMemberId(memberId);
            log.setCardType(cardType);
            log.setUsageAmount(usageAmount);
            log.setUsageTime(usageTime);
            log.setRemainingAfterUsage(objectMapper.writeValueAsString(remainingAfterUsage));
            log.setDescription(description);
            
            // 这里需要创建对应的Mapper进行保存
            // memberCardUsageLogMapper.insert(log);
        } catch (JsonProcessingException e) {
            // 记录日志
            System.err.println("保存会员卡使用记录失败: " + e.getMessage());
        }
    }
} 