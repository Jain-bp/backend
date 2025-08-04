package com.blackpink.gym.service;

import com.blackpink.gym.entity.MemberAccessDetail;
import com.blackpink.gym.entity.MemberBillingRecord;

import java.math.BigDecimal;

/**
 * 会员计费服务接口
 */
public interface MemberBillingService {

    /**
     * 处理计费逻辑
     * 
     * @param accessDetail 进出场记录
     * @return 计费记录
     */
    MemberBillingRecord processBilling(MemberAccessDetail accessDetail);

    /**
     * 处理计时卡计费
     * 每分钟4毛，余额不足时发送微信账单
     * 
     * @param accessDetail 进出场记录
     * @return 计费记录
     */
    MemberBillingRecord processMinuteBilling(MemberAccessDetail accessDetail);

    /**
     * 处理次卡计费
     * 出场5分钟内可再次进入，超过5分钟扣除次数
     * 
     * @param accessDetail 进出场记录
     * @return 计费记录
     */
    MemberBillingRecord processTimesBilling(MemberAccessDetail accessDetail);

    /**
     * 处理月卡/年卡计费
     * 限时段内可重复进出
     * 
     * @param accessDetail 进出场记录
     * @return 计费记录
     */
    MemberBillingRecord processMonthlyYearlyBilling(MemberAccessDetail accessDetail);

    /**
     * 处理私教卡计费
     * 根据预约信息进行扣减
     * 
     * @param accessDetail 进出场记录
     * @return 计费记录
     */
    MemberBillingRecord processTrainerBilling(MemberAccessDetail accessDetail);

    /**
     * 处理团包计费
     * 根据团包类型扣减次数或时长
     * 
     * @param accessDetail 进出场记录
     * @return 计费记录
     */
    MemberBillingRecord processGroupPackageBilling(MemberAccessDetail accessDetail);

    /**
     * 扣减会员余额
     * 
     * @param memberNo 会员编号
     * @param amount 扣减金额
     * @return 是否成功
     */
    boolean deductMemberBalance(String memberNo, BigDecimal amount);

    /**
     * 扣减会员卡次数
     * 
     * @param memberNo 会员编号
     * @param cardId 卡ID
     * @param times 扣减次数
     * @return 是否成功
     */
    boolean deductMemberCardTimes(String memberNo, Long cardId, int times);

    /**
     * 发送微信支付账单
     * 
     * @param memberNo 会员编号
     * @param amount 金额
     * @param durationMinutes 时长
     * @param sessionId 会话ID
     * @return 微信订单号
     */
    String sendWechatBill(String memberNo, BigDecimal amount, int durationMinutes, String sessionId);

    /**
     * 获取每分钟费率
     * 
     * @return 费率
     */
    BigDecimal getMinuteRate();

    /**
     * 检查次卡是否可重新进入
     * 
     * @param memberNo 会员编号
     * @param cardId 卡ID
     * @return 是否可重新进入
     */
    boolean canReentryWithTimesCard(String memberNo, Long cardId);

    /**
     * 检查月卡/年卡是否在有效期内
     * 
     * @param memberNo 会员编号
     * @param cardId 卡ID
     * @return 是否有效
     */
    boolean isMonthlyYearlyCardValid(String memberNo, Long cardId);

    /**
     * 获取会员当前有效的私教预约
     * 
     * @param memberNo 会员编号
     * @return 预约信息
     */
    Object getCurrentTrainerAppointment(String memberNo);
} 