package com.blackpink.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.blackpink.gym.entity.*;
import com.blackpink.gym.mapper.*;
import com.blackpink.gym.service.MemberBillingService;
import com.blackpink.gym.service.WechatPayService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.List;

/**
 * 会员计费服务实现类
 */
@Slf4j
@Service
public class MemberBillingServiceImpl implements MemberBillingService {

    @Autowired
    private MemberMapper memberMapper;

    @Autowired
    private MemberBillingRecordMapper billingRecordMapper;

    @Autowired
    private MemberCardMapper memberCardMapper;

    @Autowired
    private MemberCardUsageMapper cardUsageMapper;

    @Autowired
    private TrainerCourseUsageMapper trainerCourseUsageMapper;

    @Autowired
    private BillingConfigMapper billingConfigMapper;

    @Autowired
    private WechatPayService wechatPayService;

    @Autowired
    private MemberAccessDetailMapper memberAccessDetailMapper;

    @Autowired
    private MemberGroupPackageMapper memberGroupPackageMapper;

    @Autowired
    private GroupPackageMemberMapper groupPackageMemberMapper;

    private static final BigDecimal DEFAULT_MINUTE_RATE = new BigDecimal("0.4000");
    private static final int TIMES_CARD_REENTRY_MINUTES = 5;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MemberBillingRecord processBilling(MemberAccessDetail accessDetail) {
        log.info("开始处理计费: sessionId={}, memberNo={}, duration={}分钟", 
                accessDetail.getSessionId(), accessDetail.getMemberNo(), accessDetail.getDurationMinutes());

        // 获取会员信息
        Member member = getMemberByNo(accessDetail.getMemberNo());
        if (member == null) {
            log.error("会员不存在，无法计费: memberNo={}", accessDetail.getMemberNo());
            return null;
        }

        // 确定计费类型
        MemberBillingRecord.BillingType billingType = determineBillingType(member);
        
        MemberBillingRecord billingRecord;
        switch (billingType) {
            case MINUTE:
                billingRecord = processMinuteBilling(accessDetail);
                break;
            case TIMES:
                billingRecord = processTimesBilling(accessDetail);
                break;
            case MONTHLY:
            case QUARTERLY:
            case YEARLY:
                billingRecord = processMonthlyYearlyBilling(accessDetail);
                break;
            case TRAINER:
                billingRecord = processTrainerBilling(accessDetail);
                break;
            case GROUP_PACKAGE:
                billingRecord = processGroupPackageBilling(accessDetail);
                break;
            case FREE:
            default:
                billingRecord = createFreeBillingRecord(accessDetail);
                break;
        }

        if (billingRecord != null) {
            billingRecordMapper.insert(billingRecord);
            log.info("计费记录已创建: id={}, amount={}", billingRecord.getId(), billingRecord.getBillingAmount());
        }

        return billingRecord;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MemberBillingRecord processMinuteBilling(MemberAccessDetail accessDetail) {
        log.info("处理计时卡计费: memberNo={}, duration={}分钟", 
                accessDetail.getMemberNo(), accessDetail.getDurationMinutes());

        Member member = getMemberByNo(accessDetail.getMemberNo());
        BigDecimal minuteRate = getMinuteRate();
        int durationMinutes = accessDetail.getDurationMinutes() != null ? accessDetail.getDurationMinutes() : 0;
        BigDecimal billingAmount = minuteRate.multiply(new BigDecimal(durationMinutes))
                                            .setScale(2, RoundingMode.HALF_UP);

        MemberBillingRecord billingRecord = createBaseBillingRecord(accessDetail, member);
        billingRecord.setBillingType(MemberBillingRecord.BillingType.MINUTE);
        billingRecord.setRatePerMinute(minuteRate);
        billingRecord.setBillingAmount(billingAmount);
        billingRecord.setBalanceBefore(member.getBalance());

        // 尝试扣减余额
        if (member.getBalance().compareTo(billingAmount) >= 0) {
            // 余额充足，直接扣减
            boolean success = deductMemberBalance(accessDetail.getMemberNo(), billingAmount);
            if (success) {
                billingRecord.setBillingStatus(MemberBillingRecord.BillingStatus.SUCCESS);
                billingRecord.setPaymentMethod(MemberBillingRecord.PaymentMethod.BALANCE);
                billingRecord.setBalanceAfter(member.getBalance().subtract(billingAmount));
                log.info("余额扣减成功: memberNo={}, amount={}", accessDetail.getMemberNo(), billingAmount);
            } else {
                billingRecord.setBillingStatus(MemberBillingRecord.BillingStatus.FAILED);
                billingRecord.setBalanceAfter(member.getBalance());
                log.error("余额扣减失败: memberNo={}, amount={}", accessDetail.getMemberNo(), billingAmount);
            }
        } else {
            // 余额不足，发送微信账单
            billingRecord.setBillingStatus(MemberBillingRecord.BillingStatus.INSUFFICIENT_BALANCE);
            billingRecord.setPaymentMethod(MemberBillingRecord.PaymentMethod.WECHAT_PAY);
            billingRecord.setBalanceAfter(member.getBalance());
            
            String wechatOrderNo = sendWechatBill(accessDetail.getMemberNo(), billingAmount, 
                                                durationMinutes, accessDetail.getSessionId());
            billingRecord.setWechatOrderNo(wechatOrderNo);
            
            log.info("余额不足，已发送微信账单: memberNo={}, amount={}, orderNo={}", 
                    accessDetail.getMemberNo(), billingAmount, wechatOrderNo);
        }

        return billingRecord;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MemberBillingRecord processTimesBilling(MemberAccessDetail accessDetail) {
        log.info("处理次卡计费: memberNo={}, sessionId={}", 
                accessDetail.getMemberNo(), accessDetail.getSessionId());

        Member member = getMemberByNo(accessDetail.getMemberNo());
        
        // 获取会员当前有效的次卡
        MemberCard timesCard = getCurrentTimesCard(accessDetail.getMemberNo());
        if (timesCard == null) {
            log.warn("会员没有有效的次卡，转为计时计费: memberNo={}", accessDetail.getMemberNo());
            return processMinuteBilling(accessDetail);
        }

        MemberBillingRecord billingRecord = createBaseBillingRecord(accessDetail, member);
        billingRecord.setBillingType(MemberBillingRecord.BillingType.TIMES);
        billingRecord.setCardType(MemberBillingRecord.CardType.TIMES);
        billingRecord.setCardId(timesCard.getId());
        billingRecord.setBillingAmount(BigDecimal.ZERO);
        billingRecord.setTimesBefore(timesCard.getRemainingTimes());

        // 检查是否可重新进入（5分钟内）
        if (canReentryWithTimesCard(accessDetail.getMemberNo(), timesCard.getId())) {
            // 可重新进入，不扣次数
            billingRecord.setBillingStatus(MemberBillingRecord.BillingStatus.SUCCESS);
            billingRecord.setPaymentMethod(MemberBillingRecord.PaymentMethod.FREE);
            billingRecord.setTimesAfter(timesCard.getRemainingTimes());
            billingRecord.setRemark("5分钟内重新进入，不扣次数");
            
            log.info("次卡5分钟内重新进入，不扣次数: memberNo={}", accessDetail.getMemberNo());
        } else {
            // 需要扣次数
            if (timesCard.getRemainingTimes() > 0) {
                boolean success = deductMemberCardTimes(accessDetail.getMemberNo(), timesCard.getId(), 1);
                if (success) {
                    billingRecord.setBillingStatus(MemberBillingRecord.BillingStatus.SUCCESS);
                    billingRecord.setPaymentMethod(MemberBillingRecord.PaymentMethod.CARD_TIMES);
                    billingRecord.setTimesAfter(timesCard.getRemainingTimes() - 1);
                    
                    // 记录次卡使用
                    recordCardUsage(accessDetail, timesCard, 1);
                    
                    log.info("次卡扣减成功: memberNo={}, 剩余次数: {}", 
                            accessDetail.getMemberNo(), timesCard.getRemainingTimes() - 1);
                } else {
                    billingRecord.setBillingStatus(MemberBillingRecord.BillingStatus.FAILED);
                    billingRecord.setTimesAfter(timesCard.getRemainingTimes());
                }
            } else {
                // 次数不足，转为计时计费
                billingRecord.setBillingStatus(MemberBillingRecord.BillingStatus.INSUFFICIENT_TIMES);
                billingRecord.setTimesAfter(0);
                billingRecord.setRemark("次数不足，转为计时计费");
                
                log.warn("次卡次数不足，转为计时计费: memberNo={}", accessDetail.getMemberNo());
                
                // 创建计时计费记录
                MemberBillingRecord minuteBillingRecord = processMinuteBilling(accessDetail);
                return minuteBillingRecord;
            }
        }

        return billingRecord;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MemberBillingRecord processMonthlyYearlyBilling(MemberAccessDetail accessDetail) {
        log.info("处理月卡/季卡/年卡计费: memberNo={}, sessionId={}", 
                accessDetail.getMemberNo(), accessDetail.getSessionId());

        Member member = getMemberByNo(accessDetail.getMemberNo());
        
        // 使用新的会员类型机制来处理
        MemberType currentType = member.getCurrentMemberType();
        
        // 如果不是限时类型，转为对应的计费方式
        if (!currentType.isLimitedTime()) {
            log.warn("会员当前类型不是限时类型: memberNo={}, type={}", accessDetail.getMemberNo(), currentType.getDescription());
            if (currentType == MemberType.TIMING) {
                return processMinuteBilling(accessDetail);
            } else {
                return createFreeBillingRecord(accessDetail); // VIP等免费类型
            }
        }

        MemberBillingRecord billingRecord = createBaseBillingRecord(accessDetail, member);
        billingRecord.setBillingAmount(BigDecimal.ZERO);
        
        // 根据当前会员类型设置计费类型和卡类型
        switch (currentType) {
            case MONTHLY:
                billingRecord.setBillingType(MemberBillingRecord.BillingType.MONTHLY);
                billingRecord.setCardType(MemberBillingRecord.CardType.MONTHLY);
                break;
            case QUARTERLY:
                billingRecord.setBillingType(MemberBillingRecord.BillingType.QUARTERLY);
                billingRecord.setCardType(MemberBillingRecord.CardType.QUARTERLY);
                break;
            case YEARLY:
                billingRecord.setBillingType(MemberBillingRecord.BillingType.YEARLY);
                billingRecord.setCardType(MemberBillingRecord.CardType.YEARLY);
                break;
            case TIMES:
                billingRecord.setBillingType(MemberBillingRecord.BillingType.TIMES);
                billingRecord.setCardType(MemberBillingRecord.CardType.TIMES);
                break;
            default:
                log.warn("未处理的限时类型: {}", currentType);
                return processMinuteBilling(accessDetail);
        }

        // 根据会员类型检查有效性（新的实现方式）
        boolean isValid = false;
        String remarkMessage = "";
        
        switch (currentType) {
            case MONTHLY:
                isValid = member.getMonthCardExpireTime() != null && 
                         member.getMonthCardExpireTime().isAfter(java.time.LocalDateTime.now());
                remarkMessage = isValid ? "月卡有效，无需扣费" : "月卡已过期";
                break;
            case QUARTERLY:
                isValid = member.getQuarterlyCardExpireTime() != null && 
                         member.getQuarterlyCardExpireTime().isAfter(java.time.LocalDateTime.now());
                remarkMessage = isValid ? "季卡有效，无需扣费" : "季卡已过期";
                break;
            case YEARLY:
                isValid = member.getYearCardExpireTime() != null && 
                         member.getYearCardExpireTime().isAfter(java.time.LocalDateTime.now());
                remarkMessage = isValid ? "年卡有效，无需扣费" : "年卡已过期";
                break;
            case TIMES:
                isValid = member.getTimesCardRemaining() != null && member.getTimesCardRemaining() > 0;
                remarkMessage = isValid ? "次卡有效，扣减1次" : "次卡余次不足";
                // 次卡需要扣减次数
                if (isValid) {
                    member.setTimesCardRemaining(member.getTimesCardRemaining() - 1);
                    memberMapper.updateById(member);
                    billingRecord.setTimesDeducted(1);
                }
                break;
        }
        
        if (isValid) {
            billingRecord.setBillingStatus(MemberBillingRecord.BillingStatus.SUCCESS);
            billingRecord.setPaymentMethod(MemberBillingRecord.PaymentMethod.CARD_DURATION);
            billingRecord.setRemark(remarkMessage);
            
            log.info("限时卡使用成功: memberNo={}, type={}", 
                    accessDetail.getMemberNo(), currentType.getDescription());
        } else {
            // 卡无效，转为计时计费
            billingRecord.setBillingStatus(MemberBillingRecord.BillingStatus.FAILED);
            billingRecord.setRemark(remarkMessage + "，转为计时计费");
            
            log.warn("限时卡无效，转为计时计费: memberNo={}, type={}", 
                    accessDetail.getMemberNo(), currentType.getDescription());
            
            // 创建计时计费记录
            return processMinuteBilling(accessDetail);
        }

        return billingRecord;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MemberBillingRecord processTrainerBilling(MemberAccessDetail accessDetail) {
        log.info("处理私教卡计费: memberNo={}, sessionId={}", 
                accessDetail.getMemberNo(), accessDetail.getSessionId());

        Member member = getMemberByNo(accessDetail.getMemberNo());
        
        // 获取会员当前有效的私教预约
        Object appointment = getCurrentTrainerAppointment(accessDetail.getMemberNo());
        
        MemberBillingRecord billingRecord = createBaseBillingRecord(accessDetail, member);
        billingRecord.setBillingType(MemberBillingRecord.BillingType.TRAINER);
        billingRecord.setCardType(MemberBillingRecord.CardType.TRAINER);
        billingRecord.setBillingAmount(BigDecimal.ZERO);

        if (appointment != null) {
            // 有预约，按预约扣减
            billingRecord.setBillingStatus(MemberBillingRecord.BillingStatus.SUCCESS);
            billingRecord.setPaymentMethod(MemberBillingRecord.PaymentMethod.CARD_TIMES);
            billingRecord.setRemark("根据预约信息扣减私教课程");
            
            // 记录私教课程使用
            recordTrainerCourseUsage(accessDetail, appointment);
            
            log.info("私教课程扣减成功: memberNo={}", accessDetail.getMemberNo());
        } else {
            // 无预约，不执行扣费逻辑
            billingRecord.setBillingStatus(MemberBillingRecord.BillingStatus.SUCCESS);
            billingRecord.setPaymentMethod(MemberBillingRecord.PaymentMethod.FREE);
            billingRecord.setRemark("无预约信息，不执行扣费逻辑");
            
            log.info("私教卡无预约信息，不扣费: memberNo={}", accessDetail.getMemberNo());
        }

        return billingRecord;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deductMemberBalance(String memberNo, BigDecimal amount) {
        try {
            Member member = getMemberByNo(memberNo);
            if (member == null || member.getBalance().compareTo(amount) < 0) {
                return false;
            }

            BigDecimal newBalance = member.getBalance().subtract(amount);
            member.setBalance(newBalance);
            
            int result = memberMapper.updateById(member);
            return result > 0;
        } catch (Exception e) {
            log.error("扣减会员余额异常: memberNo={}, amount={}", memberNo, amount, e);
            return false;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deductMemberCardTimes(String memberNo, Long cardId, int times) {
        try {
            MemberCard card = memberCardMapper.selectById(cardId);
            if (card == null || !card.getMemberNo().equals(memberNo) || card.getRemainingTimes() < times) {
                return false;
            }

            int newTimes = card.getRemainingTimes() - times;
            card.setRemainingTimes(newTimes);
            
            int result = memberCardMapper.updateById(card);
            return result > 0;
        } catch (Exception e) {
            log.error("扣减会员卡次数异常: memberNo={}, cardId={}, times={}", memberNo, cardId, times, e);
            return false;
        }
    }

    @Override
    public String sendWechatBill(String memberNo, BigDecimal amount, int durationMinutes, String sessionId) {
        try {
            // 生成订单号
            String orderNo = generateOrderNo(memberNo, sessionId);
            
            // 调用微信支付服务
            String wechatOrderNo = wechatPayService.createPayOrder(memberNo, orderNo, amount, 
                    "健身房计时费用", durationMinutes + "分钟");
            
            log.info("微信支付账单已发送: memberNo={}, orderNo={}, amount={}", 
                    memberNo, wechatOrderNo, amount);
            
            return wechatOrderNo;
        } catch (Exception e) {
            log.error("发送微信支付账单异常: memberNo={}, amount={}", memberNo, amount, e);
            return null;
        }
    }

    @Override
    public BigDecimal getMinuteRate() {
        try {
            BillingConfig config = getBillingConfig("minute_billing_rate");
            if (config != null) {
                return new BigDecimal(config.getConfigValue());
            }
        } catch (Exception e) {
            log.warn("获取计费费率配置异常，使用默认值", e);
        }
        return DEFAULT_MINUTE_RATE;
    }

    @Override
    public boolean canReentryWithTimesCard(String memberNo, Long cardId) {
        try {
            QueryWrapper<MemberCardUsage> query = new QueryWrapper<>();
            query.eq("member_no", memberNo)
                 .eq("card_id", cardId)
                 .eq("usage_type", MemberCardUsage.UsageType.EXIT)
                 .eq("can_reentry", true)
                 .gt("reentry_deadline", LocalDateTime.now())
                 .orderByDesc("usage_time")
                 .last("LIMIT 1");
            
            MemberCardUsage lastUsage = cardUsageMapper.selectOne(query);
            return lastUsage != null;
        } catch (Exception e) {
            log.error("检查次卡重入权限异常: memberNo={}, cardId={}", memberNo, cardId, e);
            return false;
        }
    }

    @Override
    public boolean isMonthlyYearlyCardValid(String memberNo, Long cardId) {
        try {
            MemberCard card = memberCardMapper.selectById(cardId);
            if (card == null || !card.getMemberNo().equals(memberNo)) {
                return false;
            }
            
            LocalDateTime now = LocalDateTime.now();
            return now.isBefore(card.getExpireTime()) && 
                   (card.getStatus() == MemberCard.Status.ACTIVE);
        } catch (Exception e) {
            log.error("检查月卡/年卡有效性异常: memberNo={}, cardId={}", memberNo, cardId, e);
            return false;
        }
    }

    @Override
    public Object getCurrentTrainerAppointment(String memberNo) {
        // TODO: 实现获取当前有效私教预约的逻辑
        // 这里需要根据实际的私教预约表结构来实现
        return null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MemberBillingRecord processGroupPackageBilling(MemberAccessDetail accessDetail) {
        log.info("处理团包计费: memberNo={}, sessionId={}, duration={}分钟", 
                accessDetail.getMemberNo(), accessDetail.getSessionId(), accessDetail.getDurationMinutes());

        Member member = getMemberByNo(accessDetail.getMemberNo());
        if (member == null) {
            log.error("会员不存在，无法进行团包计费: memberNo={}", accessDetail.getMemberNo());
            return null;
        }

        // 查找有效的团包
        MemberGroupPackage validGroupPackage = findValidGroupPackage(member.getId());
        if (validGroupPackage == null) {
            log.warn("未找到有效团包，转为计时计费: memberNo={}", accessDetail.getMemberNo());
            return processMinuteBilling(accessDetail);
        }

        MemberBillingRecord billingRecord = createBaseBillingRecord(accessDetail, member);
        billingRecord.setBillingType(MemberBillingRecord.BillingType.GROUP_PACKAGE);
        billingRecord.setBillingAmount(BigDecimal.ZERO);
        billingRecord.setGroupPackageId(validGroupPackage.getId());
        billingRecord.setGroupPackageName(validGroupPackage.getPackageName());

        try {
            boolean deductSuccess = false;
            String deductType = "";
            int deductValue = 0;

            // 根据团包类型进行扣减
            switch (validGroupPackage.getPackageType()) {
                case "TEAM_PACKAGE":
                case "TIME_PERIOD_CARD":
                    // 次卡类型，扣减次数
                    if (validGroupPackage.getTotalCount() != null && 
                        validGroupPackage.getUsedCount() < validGroupPackage.getTotalCount()) {
                        deductSuccess = deductGroupPackageTimes(validGroupPackage.getId(), member.getId(), 1);
                        deductType = "COUNT";
                        deductValue = 1;
                        billingRecord.setTimesDeducted(1);
                    }
                    break;
                    
                case "TOTAL_TIME_PACKAGE":
                    // 计时包类型，扣减时长
                    int durationMinutes = accessDetail.getDurationMinutes() != null ? accessDetail.getDurationMinutes() : 0;
                    if (validGroupPackage.getTotalMinutes() != null && 
                        validGroupPackage.getUsedMinutes() + durationMinutes <= validGroupPackage.getTotalMinutes()) {
                        deductSuccess = deductGroupPackageMinutes(validGroupPackage.getId(), member.getId(), durationMinutes);
                        deductType = "MINUTES";
                        deductValue = durationMinutes;
                        billingRecord.setMinutesDeducted(durationMinutes);
                    }
                    break;
                    
                default:
                    log.warn("未知的团包类型: {}", validGroupPackage.getPackageType());
                    break;
            }

            if (deductSuccess) {
                billingRecord.setBillingStatus(MemberBillingRecord.BillingStatus.SUCCESS);
                billingRecord.setPaymentMethod(MemberBillingRecord.PaymentMethod.GROUP_PACKAGE);
                billingRecord.setRemark(String.format("团包扣减成功，类型: %s，数量: %d", deductType, deductValue));
                
                log.info("团包扣减成功: memberNo={}, packageId={}, type={}, value={}", 
                        accessDetail.getMemberNo(), validGroupPackage.getId(), deductType, deductValue);
            } else {
                // 团包余量不足，转为计时计费
                log.warn("团包余量不足，转为计时计费: memberNo={}, packageId={}", 
                        accessDetail.getMemberNo(), validGroupPackage.getId());
                return processMinuteBilling(accessDetail);
            }

        } catch (Exception e) {
            log.error("团包计费处理异常: memberNo={}, packageId={}", 
                    accessDetail.getMemberNo(), validGroupPackage.getId(), e);
            billingRecord.setBillingStatus(MemberBillingRecord.BillingStatus.FAILED);
            billingRecord.setRemark("团包计费异常: " + e.getMessage());
        }

        return billingRecord;
    }

    /**
     * 查找会员有效的团包
     */
    private MemberGroupPackage findValidGroupPackage(Long memberId) {
        QueryWrapper<MemberGroupPackage> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("member_id", memberId)
                   .eq("status", 1)  // 状态为有效
                   .gt("expire_date", LocalDateTime.now())  // 未过期
                   .orderByDesc("purchase_time")  // 按购买时间倒序，优先使用最新的
                   .last("LIMIT 1");
        
        List<MemberGroupPackage> packages = memberGroupPackageMapper.selectList(queryWrapper);
        if (!packages.isEmpty()) {
            MemberGroupPackage groupPackage = packages.get(0);
            
            // 检查是否还有余量
            if ("TEAM_PACKAGE".equals(groupPackage.getPackageType()) || 
                "TIME_PERIOD_CARD".equals(groupPackage.getPackageType())) {
                // 次卡类型，检查剩余次数
                if (groupPackage.getTotalCount() != null && 
                    groupPackage.getUsedCount() < groupPackage.getTotalCount()) {
                    return groupPackage;
                }
            } else if ("TOTAL_TIME_PACKAGE".equals(groupPackage.getPackageType())) {
                // 计时包类型，检查剩余时长
                if (groupPackage.getTotalMinutes() != null && 
                    groupPackage.getUsedMinutes() < groupPackage.getTotalMinutes()) {
                    return groupPackage;
                }
            }
        }
        
        return null;
    }

    /**
     * 扣减团包次数
     */
    private boolean deductGroupPackageTimes(Long groupPackageId, Long memberId, int times) {
        try {
            // 更新团包使用次数
            MemberGroupPackage groupPackage = memberGroupPackageMapper.selectById(groupPackageId);
            if (groupPackage != null && groupPackage.getUsedCount() + times <= groupPackage.getTotalCount()) {
                groupPackage.setUsedCount(groupPackage.getUsedCount() + times);
                
                // 检查是否用完
                if (groupPackage.getUsedCount().equals(groupPackage.getTotalCount())) {
                    groupPackage.setStatus(2); // 已用完
                }
                
                memberGroupPackageMapper.updateById(groupPackage);
                
                // 更新成员使用记录
                updateGroupPackageMemberUsage(groupPackageId, memberId, "COUNT", times);
                
                return true;
            }
        } catch (Exception e) {
            log.error("扣减团包次数失败: groupPackageId={}, memberId={}, times={}", 
                    groupPackageId, memberId, times, e);
        }
        return false;
    }

    /**
     * 扣减团包时长
     */
    private boolean deductGroupPackageMinutes(Long groupPackageId, Long memberId, int minutes) {
        try {
            // 更新团包使用时长
            MemberGroupPackage groupPackage = memberGroupPackageMapper.selectById(groupPackageId);
            if (groupPackage != null && groupPackage.getUsedMinutes() + minutes <= groupPackage.getTotalMinutes()) {
                groupPackage.setUsedMinutes(groupPackage.getUsedMinutes() + minutes);
                
                // 检查是否用完
                if (groupPackage.getUsedMinutes().equals(groupPackage.getTotalMinutes())) {
                    groupPackage.setStatus(2); // 已用完
                }
                
                memberGroupPackageMapper.updateById(groupPackage);
                
                // 更新成员使用记录
                updateGroupPackageMemberUsage(groupPackageId, memberId, "MINUTES", minutes);
                
                return true;
            }
        } catch (Exception e) {
            log.error("扣减团包时长失败: groupPackageId={}, memberId={}, minutes={}", 
                    groupPackageId, memberId, minutes, e);
        }
        return false;
    }

    /**
     * 更新团包成员使用记录
     */
    private void updateGroupPackageMemberUsage(Long groupPackageId, Long memberId, String usageType, int usageValue) {
        try {
            QueryWrapper<GroupPackageMember> memberQuery = new QueryWrapper<>();
            memberQuery.eq("member_group_package_id", groupPackageId)
                      .eq("member_id", memberId)
                      .eq("status", 1);
            
            GroupPackageMember packageMember = groupPackageMemberMapper.selectOne(memberQuery);
            if (packageMember != null) {
                if ("COUNT".equals(usageType)) {
                    packageMember.setUsedCount(packageMember.getUsedCount() + usageValue);
                } else if ("MINUTES".equals(usageType)) {
                    packageMember.setUsedMinutes(packageMember.getUsedMinutes() + usageValue);
                }
                groupPackageMemberMapper.updateById(packageMember);
            }
        } catch (Exception e) {
            log.error("更新团包成员使用记录失败: groupPackageId={}, memberId={}, type={}, value={}", 
                    groupPackageId, memberId, usageType, usageValue, e);
        }
    }

    // 私有辅助方法

    private Member getMemberByNo(String memberNo) {
        QueryWrapper<Member> query = new QueryWrapper<>();
        query.eq("member_number", memberNo);
        return memberMapper.selectOne(query);
    }

    private MemberBillingRecord.BillingType determineBillingType(Member member) {
        // 使用新的会员类型优先级机制：大客户 > 限时 > 计时
        // 但仍然保持私教和团包的特殊处理
        
        // 1. 检查是否有有效的私教预约（最高优先级）
        Object trainerAppointment = getCurrentTrainerAppointment(member.getMemberNo());
        if (trainerAppointment != null) {
            return MemberBillingRecord.BillingType.TRAINER;
        }
        
        // 2. 检查是否有有效的团包（第二优先级）
        MemberGroupPackage validGroupPackage = findValidGroupPackage(member.getId());
        if (validGroupPackage != null) {
            return MemberBillingRecord.BillingType.GROUP_PACKAGE;
        }
        
        // 3. 使用Member实体的getCurrentMemberType方法获取当前有效的会员类型
        MemberType currentType = member.getCurrentMemberType();
        
        switch (currentType) {
            case TRAINER:
                return MemberBillingRecord.BillingType.TRAINER; // 私教类型，最高优先级
            case GROUP_PACKAGE:
                return MemberBillingRecord.BillingType.GROUP_PACKAGE; // 大客户（团包）
            case YEARLY:
                return MemberBillingRecord.BillingType.YEARLY;
            case QUARTERLY:
                return MemberBillingRecord.BillingType.QUARTERLY;
            case MONTHLY:
                return MemberBillingRecord.BillingType.MONTHLY;
            case TIMES:
                return MemberBillingRecord.BillingType.TIMES;
            case TIMING:
            default:
                return MemberBillingRecord.BillingType.MINUTE; // 计时类型使用按分钟计费
        }
    }

    private MemberBillingRecord createBaseBillingRecord(MemberAccessDetail accessDetail, Member member) {
        MemberBillingRecord billingRecord = new MemberBillingRecord();
        billingRecord.setMemberId(member.getId());
        billingRecord.setMemberNo(accessDetail.getMemberNo());
        billingRecord.setMemberName(member.getName());
        billingRecord.setSessionId(accessDetail.getSessionId());
        billingRecord.setAccessDetailId(accessDetail.getId());
        billingRecord.setDurationMinutes(accessDetail.getDurationMinutes() != null ? accessDetail.getDurationMinutes() : 0);
        billingRecord.setBillingTime(LocalDateTime.now());
        billingRecord.setEntryTime(getEntryTimeBySessionId(accessDetail.getSessionId()));
        billingRecord.setExitTime(accessDetail.getAccessTime());
        return billingRecord;
    }

    private MemberBillingRecord createFreeBillingRecord(MemberAccessDetail accessDetail) {
        Member member = getMemberByNo(accessDetail.getMemberNo());
        if (member == null) {
            return null;
        }

        MemberBillingRecord billingRecord = createBaseBillingRecord(accessDetail, member);
        billingRecord.setBillingType(MemberBillingRecord.BillingType.FREE);
        billingRecord.setBillingAmount(BigDecimal.ZERO);
        billingRecord.setBillingStatus(MemberBillingRecord.BillingStatus.SUCCESS);
        billingRecord.setPaymentMethod(MemberBillingRecord.PaymentMethod.FREE);
        billingRecord.setRemark("免费使用");
        
        return billingRecord;
    }

    private LocalDateTime getEntryTimeBySessionId(String sessionId) {
        QueryWrapper<MemberAccessDetail> query = new QueryWrapper<>();
        query.eq("session_id", sessionId)
             .eq("access_type", MemberAccessDetail.AccessType.ENTRY)
             .orderByDesc("access_time")
             .last("LIMIT 1");
        
        MemberAccessDetail entryRecord = memberAccessDetailMapper.selectOne(query);
        return entryRecord != null ? entryRecord.getAccessTime() : LocalDateTime.now().minusHours(1);
    }

    private MemberCard getCurrentTimesCard(String memberNo) {
        QueryWrapper<MemberCard> query = new QueryWrapper<>();
        query.eq("member_no", memberNo)
             .eq("card_type", MemberCard.CardType.TIMES)
             .eq("status", MemberCard.Status.ACTIVE)
             .gt("remaining_times", 0)
             .orderByDesc("create_time")
             .last("LIMIT 1");
        
        return memberCardMapper.selectOne(query);
    }

    private MemberCard getCurrentDurationCard(String memberNo) {
        QueryWrapper<MemberCard> query = new QueryWrapper<>();
        query.eq("member_no", memberNo)
             .in("card_type", MemberCard.CardType.MONTHLY, MemberCard.CardType.YEARLY)
             .eq("status", MemberCard.Status.ACTIVE)
             .gt("expire_time", LocalDateTime.now())
             .orderByDesc("create_time")
             .last("LIMIT 1");
        
        return memberCardMapper.selectOne(query);
    }

    private MemberCard getCurrentMonthlyYearlyCard(String memberNo) {
        QueryWrapper<MemberCard> query = new QueryWrapper<>();
        query.eq("member_no", memberNo)
             .in("card_type", MemberCard.CardType.MONTHLY, MemberCard.CardType.YEARLY)
             .eq("status", MemberCard.Status.ACTIVE)
             .gt("expire_time", LocalDateTime.now())
             .orderByDesc("create_time")
             .last("LIMIT 1");
        
        return memberCardMapper.selectOne(query);
    }

    private void recordCardUsage(MemberAccessDetail accessDetail, MemberCard card, int timesDeducted) {
        MemberCardUsage usage = new MemberCardUsage();
        usage.setMemberId(accessDetail.getMemberId());
        usage.setMemberNo(accessDetail.getMemberNo());
        usage.setCardId(card.getId());
        usage.setCardType(convertToUsageCardType(card.getCardType()));
        usage.setUsageType(MemberCardUsage.UsageType.DEDUCT);
        usage.setSessionId(accessDetail.getSessionId());
        usage.setAccessDetailId(accessDetail.getId());
        usage.setTimesBefore(card.getRemainingTimes());
        usage.setTimesAfter(card.getRemainingTimes() - timesDeducted);
        usage.setTimesDeducted(timesDeducted);
        usage.setDurationMinutes(accessDetail.getDurationMinutes());
        usage.setUsageTime(LocalDateTime.now());
        
        // 如果是次卡出场，设置重入权限
        if (card.getCardType() == MemberCard.CardType.TIMES && 
            accessDetail.getAccessType() == MemberAccessDetail.AccessType.EXIT) {
            usage.setCanReentry(true);
            usage.setReentryDeadline(LocalDateTime.now().plusMinutes(TIMES_CARD_REENTRY_MINUTES));
        }
        
        cardUsageMapper.insert(usage);
    }

    private void recordTrainerCourseUsage(MemberAccessDetail accessDetail, Object appointment) {
        // TODO: 实现私教课程使用记录
        // 这里需要根据实际的私教预约表结构来实现
    }

    private MemberCardUsage.CardType convertToUsageCardType(MemberCard.CardType cardType) {
        switch (cardType) {
            case TIMES:
                return MemberCardUsage.CardType.TIMES;
            case MONTHLY:
                return MemberCardUsage.CardType.MONTHLY;
            case YEARLY:
                return MemberCardUsage.CardType.YEARLY;
            case TRAINER:
                return MemberCardUsage.CardType.TRAINER;
            default:
                return MemberCardUsage.CardType.TIMES;
        }
    }

    private BillingConfig getBillingConfig(String configKey) {
        QueryWrapper<BillingConfig> query = new QueryWrapper<>();
        query.eq("config_key", configKey)
             .eq("is_active", true);
        return billingConfigMapper.selectOne(query);
    }

    private String generateOrderNo(String memberNo, String sessionId) {
        String timestamp = String.valueOf(System.currentTimeMillis());
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        return "BILL_" + memberNo + "_" + timestamp + "_" + uuid;
    }
} 