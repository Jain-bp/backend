package com.blackpink.gym.service.impl;

import com.blackpink.gym.entity.Package;
import com.blackpink.gym.entity.Member;
import com.blackpink.gym.service.PackageService;
import com.blackpink.gym.service.MemberService;
import com.blackpink.gym.service.PurchaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * 购买服务实现类
 */
@Service
public class PurchaseServiceImpl implements PurchaseService {
    
    @Autowired
    private PackageService packageService;
    
    @Autowired
    private MemberService memberService;
    
    @Override
    @Transactional
    public boolean purchaseBalancePackage(Long memberId, Long packageId) {
        try {
            // 获取套餐信息
            Package packageInfo = packageService.getById(packageId);
            if (packageInfo == null || !"BALANCE".equals(packageInfo.getPackageType())) {
                throw new RuntimeException("套餐不存在或类型不匹配");
            }
            
            // 获取会员信息
            Member member = memberService.getById(memberId);
            if (member == null) {
                throw new RuntimeException("会员不存在");
            }
            
            // 计算充值金额（充值金额 + 赠送金额）
            BigDecimal rechargeAmount = packageInfo.getAmount();
            BigDecimal bonusAmount = packageInfo.getBonus() != null ? packageInfo.getBonus() : BigDecimal.ZERO;
            BigDecimal totalAmount = rechargeAmount.add(bonusAmount);
            
            // 更新会员余额
            BigDecimal currentBalance = member.getBalance() != null ? member.getBalance() : BigDecimal.ZERO;
            member.setBalance(currentBalance.add(totalAmount));
            
            // 保存会员信息
            memberService.updateById(member);
            
            // 这里应该记录充值记录，创建订单等
            // 暂时简化处理
            
            return true;
        } catch (Exception e) {
            throw new RuntimeException("购买余额套餐失败", e);
        }
    }
    
    @Override
    @Transactional
    public boolean purchaseMemberCard(Long memberId, Long packageId) {
        try {
            // 获取套餐信息
            Package packageInfo = packageService.getById(packageId);
            if (packageInfo == null || !"MEMBER_CARD".equals(packageInfo.getPackageType())) {
                throw new RuntimeException("套餐不存在或类型不匹配");
            }
            
            // 获取会员信息
            Member member = memberService.getById(memberId);
            if (member == null) {
                throw new RuntimeException("会员不存在");
            }
            
            // 这里应该创建会员卡记录
            // 根据套餐类型设置会员卡的次数、有效期等
            // 暂时简化处理，直接更新会员的会员卡信息
            
            return true;
        } catch (Exception e) {
            throw new RuntimeException("购买会员卡失败", e);
        }
    }
    
    @Override
    @Transactional
    public boolean purchaseTrainerPackage(Long memberId, Long packageId, Long trainerId) {
        try {
            // 获取套餐信息
            Package packageInfo = packageService.getById(packageId);
            if (packageInfo == null || !"TRAINER_COURSE".equals(packageInfo.getPackageType())) {
                throw new RuntimeException("套餐不存在或类型不匹配");
            }
            
            // 获取会员信息
            Member member = memberService.getById(memberId);
            if (member == null) {
                throw new RuntimeException("会员不存在");
            }
            
            // 这里应该创建私教课程记录
            // 记录购买的课程节数、有效期、指定的私教等
            // 暂时简化处理
            
            return true;
        } catch (Exception e) {
            throw new RuntimeException("购买私教套餐失败", e);
        }
    }
} 