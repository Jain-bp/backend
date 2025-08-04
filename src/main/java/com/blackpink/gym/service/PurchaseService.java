package com.blackpink.gym.service;

/**
 * 购买服务接口
 */
public interface PurchaseService {
    
    /**
     * 购买余额充值套餐
     */
    boolean purchaseBalancePackage(Long memberId, Long packageId);
    
    /**
     * 购买会员卡
     */
    boolean purchaseMemberCard(Long memberId, Long packageId);
    
    /**
     * 购买私教套餐
     */
    boolean purchaseTrainerPackage(Long memberId, Long packageId, Long trainerId);
} 