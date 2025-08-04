package com.blackpink.gym.service;

import java.util.List;
import java.util.Map;

/**
 * 小程序配置服务接口
 */
public interface MiniprogramConfigService {

    // ==================== 查询接口 ====================

    /**
     * 获取启用的轮播图配置
     */
    List<Map<String, Object>> getActiveBanners();

    /**
     * 获取启用的场馆信息配置
     */
    Map<String, Object> getActiveGymInfo();

    /**
     * 获取启用的充值优惠配置
     */
    List<Map<String, Object>> getActiveRechargePromotions();

    /**
     * 获取启用的会员卡配置
     */
    List<Map<String, Object>> getActiveMembershipCards();

    /**
     * 获取启用的私教卡配置
     */
    List<Map<String, Object>> getActivePersonalTrainingCards();

    /**
     * 获取推荐的教练信息
     */
    List<Map<String, Object>> getFeaturedTrainers();

    /**
     * 获取首页所有配置信息
     */
    Map<String, Object> getHomePageConfig();

    /**
     * 获取充值页面配置信息
     */
    Map<String, Object> getRechargePageConfig();

    // ==================== 轮播图管理 ====================

    /**
     * 保存轮播图配置
     */
    void saveBanner(Map<String, Object> bannerData);

    /**
     * 更新轮播图配置
     */
    void updateBanner(Map<String, Object> bannerData);

    /**
     * 删除轮播图配置
     */
    void deleteBanner(Long id);

    /**
     * 更新轮播图状态
     */
    void updateBannerStatus(Long id, Boolean enabled);

    // ==================== 场馆信息管理 ====================

    /**
     * 保存场馆信息配置
     */
    void saveGymInfo(Map<String, Object> gymInfoData);

    // ==================== 充值优惠管理 ====================

    /**
     * 保存充值优惠配置
     */
    void saveRechargePromotion(Map<String, Object> promotionData);

    /**
     * 更新充值优惠配置
     */
    void updateRechargePromotion(Map<String, Object> promotionData);

    /**
     * 删除充值优惠配置
     */
    void deleteRechargePromotion(Long id);

    /**
     * 更新充值优惠状态
     */
    void updatePromotionStatus(Long id, Boolean enabled);

    // ==================== 会员卡管理 ====================

    /**
     * 保存会员卡配置
     */
    void saveMembershipCard(Map<String, Object> cardData);

    /**
     * 更新会员卡配置
     */
    void updateMembershipCard(Map<String, Object> cardData);

    /**
     * 删除会员卡配置
     */
    void deleteMembershipCard(Long id);

    /**
     * 更新会员卡状态
     */
    void updateMembershipCardStatus(Long id, Boolean enabled);

    /**
     * 更新会员卡推荐状态
     */
    void updateMembershipCardRecommend(Long id, Boolean isRecommended);

    // ==================== 私教卡管理 ====================

    /**
     * 保存私教卡配置
     */
    void savePersonalTrainingCard(Map<String, Object> cardData);

    /**
     * 更新私教卡配置
     */
    void updatePersonalTrainingCard(Map<String, Object> cardData);

    /**
     * 删除私教卡配置
     */
    void deletePersonalTrainingCard(Long id);

    /**
     * 更新私教卡状态
     */
    void updatePersonalTrainingCardStatus(Long id, Boolean enabled);

    // ==================== 教练管理 ====================

    /**
     * 保存教练配置
     */
    void saveTrainer(Map<String, Object> trainerData);

    /**
     * 更新教练配置
     */
    void updateTrainer(Map<String, Object> trainerData);

    /**
     * 删除教练配置
     */
    void deleteTrainer(Long id);

    /**
     * 更新教练状态
     */
    void updateTrainerStatus(Long id, Boolean enabled);

    /**
     * 更新教练推荐状态
     */
    void updateTrainerFeatured(Long id, Boolean isFeatured);
} 