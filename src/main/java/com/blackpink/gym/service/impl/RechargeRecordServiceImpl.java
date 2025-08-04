package com.blackpink.gym.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blackpink.gym.entity.Member;
import com.blackpink.gym.entity.MemberType;
import com.blackpink.gym.entity.RechargeRecord;
import com.blackpink.gym.mapper.MemberMapper;
import com.blackpink.gym.mapper.RechargeRecordMapper;
import com.blackpink.gym.service.PackageService;
import com.blackpink.gym.service.RechargeRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 充值记录服务实现类
 */
@Slf4j
@Service
public class RechargeRecordServiceImpl implements RechargeRecordService {

    @Autowired
    private RechargeRecordMapper rechargeRecordMapper;

    @Autowired
    private MemberMapper memberMapper;
    
    @Autowired
    private PackageService packageService;

    @Override
    public IPage<RechargeRecord> getRechargeRecordPage(Integer current, Integer size, String memberNumber,
                                                      String rechargeType, Integer paymentStatus,
                                                      String startTime, String endTime) {
        Page<RechargeRecord> page = new Page<>(current, size);
        return rechargeRecordMapper.selectPageWithCondition(page, memberNumber, rechargeType, 
                                                            paymentStatus, startTime, endTime);
    }

    @Override
    public RechargeRecord getRechargeRecordById(Long id) {
        return rechargeRecordMapper.selectById(id);
    }

    @Override
    public List<RechargeRecord> getRechargeRecordsByMemberId(Long memberId) {
        return rechargeRecordMapper.selectByMemberId(memberId);
    }

    @Override
    @Transactional
    public boolean createRechargeRecord(Long memberId, String rechargeType, Integer rechargeTime,
                                       String paymentMethod, Long adminId) {
        // 验证参数
        validateRechargeParams(rechargeType, paymentMethod);

        // 获取会员信息
        Member member = memberMapper.selectById(memberId);
        if (member == null) {
            throw new RuntimeException("会员不存在");
        }

        // 计算充值金额（固定金额）
        BigDecimal amount = calculateRechargeAmount(rechargeType);

        // 创建充值记录
        RechargeRecord record = new RechargeRecord();
        record.setMemberId(memberId);
        record.setRechargeType(rechargeType);
        record.setAmount(amount);

        record.setPaymentMethod(paymentMethod);
        record.setPaymentStatus(1); // 已支付
        record.setAdminId(adminId);
        record.setAdminName("系统操作员"); // 暂时硬编码，后续可以从用户上下文获取
        record.setOrderNo(generateOrderNo());
        record.setDescription("会员充值 - " + getRechargeTypeDisplayName(rechargeType));

        // 保存充值记录
        boolean result = rechargeRecordMapper.insert(record) > 0;

        if (result) {
            // 更新会员信息
            updateMemberCardAfterRecharge(member, rechargeType, amount);
            memberMapper.updateById(member);
        }

        return result;
    }

    @Override
    @Transactional
    public boolean refundRechargeRecord(Long id, Long adminId) {
        RechargeRecord record = rechargeRecordMapper.selectById(id);
        if (record == null) {
            throw new RuntimeException("充值记录不存在");
        }

        if (record.getPaymentStatus() != 1) {
            throw new RuntimeException("该记录不可退款");
        }

        // 更新支付状态为已退款
        record.setPaymentStatus(2);
        record.setDescription(record.getDescription() + " - 已退款");

        // 获取会员信息并回退充值
        Member member = memberMapper.selectById(record.getMemberId());
        if (member != null) {
            rollbackMemberRecharge(member, record);
            memberMapper.updateById(member);
        }

        return rechargeRecordMapper.updateById(record) > 0;
    }

    @Override
    public Map<String, Object> getRevenueStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalRevenue", rechargeRecordMapper.getTotalRevenue());
        stats.put("todayRevenue", rechargeRecordMapper.getTodayRevenue());
        stats.put("monthRevenue", rechargeRecordMapper.getMonthRevenue());
        return stats;
    }

    @Override
    public List<Map<String, Object>> getRechargeTypeStats() {
        return rechargeRecordMapper.getRechargeTypeStats();
    }

    @Override
    public List<Map<String, Object>> getRecentRechargeStats(Integer days) {
        return rechargeRecordMapper.getRecentRechargeStats(days);
    }

    @Override
    public BigDecimal calculateRechargeAmount(String rechargeType) {
        // 对于余额充值，使用固定金额
        if ("TIMING".equals(rechargeType)) {
            return new BigDecimal("100"); // 余额充值固定100元
        }
        
        // 对于限时卡类型，从Package配置中获取价格
        try {
            return packageService.getPriceByMemberCardType(rechargeType);
        } catch (Exception e) {
            log.warn("获取会员卡类型 {} 的价格失败，使用默认价格: {}", rechargeType, e.getMessage());
            
            // 如果获取配置失败，使用默认价格
            switch (rechargeType) {
                case "TIMES":
                    return new BigDecimal("50");
                case "MONTHLY":
                    return new BigDecimal("299");
                case "QUARTERLY": 
                    return new BigDecimal("799");
                case "YEARLY":
                    return new BigDecimal("2999");
                case "GROUP_PACKAGE":
                    return new BigDecimal("9999");
                case "TRAINER":
                    return new BigDecimal("19999");
                default:
                    throw new RuntimeException("不支持的充值类型: " + rechargeType);
            }
        }
    }

    @Override
    public String generateOrderNo() {
        return "BP" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) +
               String.format("%03d", (int)(Math.random() * 999) + 1);
    }

    @Override
    public void validateRechargeParams(String rechargeType, String paymentMethod) {
        // 验证充值类型
        List<String> validTypes = Arrays.asList("TIMING", "TIMES", "MONTHLY", "QUARTERLY", "YEARLY", "GROUP_PACKAGE", "TRAINER");
        if (!validTypes.contains(rechargeType)) {
            throw new RuntimeException("无效的充值类型");
        }

        // 验证支付方式
        List<String> validPaymentMethods = Arrays.asList("CASH", "ALIPAY", "WECHAT", "CARD", "BANK_CARD");
        if (!validPaymentMethods.contains(paymentMethod)) {
            throw new RuntimeException("无效的支付方式");
        }
    }

    /**
     * 充值后更新会员信息（去除时间逻辑）
     */
    private void updateMemberCardAfterRecharge(Member member, String rechargeType, BigDecimal amount) {
        // 更新累计充值金额
        member.setTotalRecharge(member.getTotalRecharge().add(amount));
        
        // 设置会员类型
        member.setMembershipType(rechargeType);

        // 更新当前优先卡类型
        updateMemberPriorityCardType(member);
    }

    /**
     * 更新会员的优先卡类型
     */
    private void updateMemberPriorityCardType(Member member) {
        MemberType currentType = member.getCurrentMemberType();
        member.setPriorityCardType(currentType.getCode());
        member.setMemberTypePriority(currentType.getPriority());
        
        log.info("更新会员{}的优先类型为: {} (优先级: {})", 
                member.getId(), currentType.getDescription(), currentType.getPriority());
    }

    /**
     * 退款时回退会员充值
     */
    private void rollbackMemberRecharge(Member member, RechargeRecord record) {
        // 扣除累计充值金额
        member.setTotalRecharge(member.getTotalRecharge().subtract(record.getAmount()));

        String rechargeType = record.getRechargeType();
        switch (rechargeType) {
            case "MINUTE":
                // 减少剩余分钟数
                int remainingMinutes = member.getRemainingMinutes() - (record.getMinutes() != null ? record.getMinutes() : 0);
                member.setRemainingMinutes(Math.max(0, remainingMinutes));
                break;
            case "WEEK":
                if (member.getExpiryDate() != null && record.getDays() != null) {
                    member.setExpiryDate(member.getExpiryDate().minusWeeks(record.getDays()));
                }
                break;
            case "MONTH":
                if (member.getExpiryDate() != null && record.getDays() != null) {
                    member.setExpiryDate(member.getExpiryDate().minusMonths(record.getDays()));
                }
                break;
            case "YEAR":
                if (member.getExpiryDate() != null && record.getDays() != null) {
                    member.setExpiryDate(member.getExpiryDate().minusYears(record.getDays()));
                }
                break;
        }
    }

    /**
     * 获取充值类型显示名称
     */
    private String getRechargeTypeDisplayName(String rechargeType) {
        Map<String, String> typeNames = Map.of(
            "TIMING", "余额充值",
            "TIMES", "次卡充值",
            "MONTHLY", "月卡充值",
            "QUARTERLY", "季卡充值",
            "YEARLY", "年卡充值",
            "GROUP_PACKAGE", "大客户充值",
            "TRAINER", "私教充值"
        );
        return typeNames.getOrDefault(rechargeType, rechargeType);
    }
} 