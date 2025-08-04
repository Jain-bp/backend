package com.blackpink.gym.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blackpink.gym.entity.Member;
import com.blackpink.gym.entity.RechargeRecord;
import com.blackpink.gym.mapper.MemberMapper;
import com.blackpink.gym.mapper.RechargeRecordMapper;
import com.blackpink.gym.service.MemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * 会员服务实现类
 */
@Service
public class MemberServiceImpl implements MemberService {

    @Autowired
    private MemberMapper memberMapper;

    @Autowired
    private RechargeRecordMapper rechargeRecordMapper;

    @Override
    public IPage<Member> getMemberPage(Integer current, Integer size, String memberNo, String name, String phone, String membershipType, Integer status) {
        Page<Member> page = new Page<>(current, size);
        return memberMapper.selectPageWithCondition(page, memberNo, name, phone, membershipType, status);
    }

    @Override
    public Member findByPhone(String phone) {
        return memberMapper.findByPhone(phone);
    }

    @Override
    public boolean createMember(Member member) {
        // 检查手机号是否已存在
        if (memberMapper.findByPhone(member.getPhone()) != null) {
            throw new RuntimeException("手机号已存在");
        }

        // 生成会员编号
        member.setMemberNo(generateMemberNo());
        member.setStatus(1); // 默认正常状态
        member.setCheckinCount(0);
        member.setTotalRecharge(BigDecimal.ZERO);

        return memberMapper.insert(member) > 0;
    }

    @Override
    public boolean updateMember(Member member) {
        Member existingMember = memberMapper.selectById(member.getId());
        if (existingMember == null) {
            throw new RuntimeException("会员不存在");
        }

        // 如果修改了手机号，检查是否重复
        if (!existingMember.getPhone().equals(member.getPhone())) {
            if (memberMapper.findByPhone(member.getPhone()) != null) {
                throw new RuntimeException("手机号已存在");
            }
        }

        return memberMapper.updateById(member) > 0;
    }

    @Override
    public boolean deleteMember(Long id) {
        Member member = memberMapper.selectById(id);
        if (member == null) {
            throw new RuntimeException("会员不存在");
        }

        return memberMapper.deleteById(id) > 0;
    }

    @Override
    @Transactional
    public boolean recharge(Long memberId, String rechargeType, Integer rechargeTime, String paymentMethod, Long operatorId) {
        Member member = memberMapper.selectById(memberId);
        if (member == null) {
            throw new RuntimeException("会员不存在");
        }

        // 计算充值金额
        BigDecimal amount = calculateRechargeAmount(rechargeType, rechargeTime);

        // 创建充值记录
        RechargeRecord record = new RechargeRecord();
        record.setMemberId(memberId);
        record.setMemberName(member.getName());
        record.setMemberPhone(member.getPhone());
        record.setRechargeType(rechargeType);
        record.setRechargeAmount(amount);
        record.setRechargeTime(rechargeTime);
        record.setPaymentMethod(paymentMethod);
        record.setPaymentStatus(1); // 已支付
        record.setOperatorId(operatorId);
        record.setOperatorName("系统操作员"); // 暂时硬编码
        record.setOrderNo(generateOrderNo());

        rechargeRecordMapper.insert(record);

        // 更新会员信息
        updateMemberAfterRecharge(member, rechargeType, rechargeTime, amount);
        memberMapper.updateById(member);

        return true;
    }

    @Override
    public Long countTotal() {
        return memberMapper.countTotal();
    }

    @Override
    public List<Map<String, Object>> countByStatus() {
        return memberMapper.countByStatus();
    }

    @Override
    public List<Map<String, Object>> countByMembershipType(Integer status) {
        return memberMapper.countByMembershipType(status);
    }

    @Override
    public List<Member> getExpiringMembers(Integer days) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime future = now.plusDays(days);
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String startTime = now.format(formatter);
        String endTime = future.format(formatter);
        
        return memberMapper.selectExpiringMembers(startTime, endTime);
    }

    @Override
    public String generateMemberNo() {
        // 生成格式：BP + 年月日 + 3位流水号
        String prefix = "BP" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        // 这里简单处理，实际应该查询数据库获取当日最大流水号
        String suffix = String.format("%03d", (int)(Math.random() * 999) + 1);
        
        return prefix + suffix;
    }

    /**
     * 计算充值金额
     */
    private BigDecimal calculateRechargeAmount(String rechargeType, Integer rechargeTime) {
        switch (rechargeType) {
            case "MINUTE":
                return BigDecimal.valueOf(rechargeTime * 0.5); // 0.5元/分钟
            case "WEEK":
                return BigDecimal.valueOf(99.0); // 99元/周
            case "MONTH":
                return BigDecimal.valueOf(299.0); // 299元/月
            case "YEAR":
                return BigDecimal.valueOf(2999.0); // 2999元/年
            default:
                throw new RuntimeException("未知的充值类型");
        }
    }

    /**
     * 充值后更新会员信息
     */
    private void updateMemberAfterRecharge(Member member, String rechargeType, Integer rechargeTime, BigDecimal amount) {
        member.setMembershipType(rechargeType);
        member.setTotalRecharge(member.getTotalRecharge().add(amount));

        LocalDateTime now = LocalDateTime.now();
        
        switch (rechargeType) {
            case "MINUTE":
                member.setRemainingTime(member.getRemainingTime() + rechargeTime);
                // 按分钟计费不设置过期时间
                break;
            case "WEEK":
                member.setExpireTime(now.plusWeeks(rechargeTime));
                break;
            case "MONTH":
                member.setExpireTime(now.plusMonths(rechargeTime));
                break;
            case "YEAR":
                member.setExpireTime(now.plusYears(rechargeTime));
                break;
        }
    }

    /**
     * 生成订单号
     */
    private String generateOrderNo() {
        return "BP" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + 
               String.format("%03d", (int)(Math.random() * 999) + 1);
    }
} 