package com.blackpink.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.blackpink.gym.entity.*;
import com.blackpink.gym.mapper.*;
import com.blackpink.gym.service.MiniprogramConfigService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 小程序配置服务实现类
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MiniprogramConfigServiceImpl implements MiniprogramConfigService {

    private final ObjectMapper objectMapper = new ObjectMapper();

    // ==================== 查询接口实现 ====================

    @Override
    public List<Map<String, Object>> getActiveBanners() {
        // 模拟数据，实际应该从数据库查询
        List<Map<String, Object>> banners = new ArrayList<>();
        
        Map<String, Object> banner1 = new HashMap<>();
        banner1.put("id", 1);
        banner1.put("title", "BlackPink铁馆");
        banner1.put("description", "24小时自助健身服务");
        banner1.put("imageUrl", "/images/banner1.jpg");
        banner1.put("linkType", "page");
        banner1.put("linkUrl", "/pages/recharge/recharge");
        banners.add(banner1);
        
        Map<String, Object> banner2 = new HashMap<>();
        banner2.put("id", 2);
        banner2.put("title", "充值优惠");
        banner2.put("description", "充值999元送451元");
        banner2.put("imageUrl", "/images/banner2.jpg");
        banner2.put("linkType", "page");
        banner2.put("linkUrl", "/pages/recharge/recharge");
        banners.add(banner2);
        
        Map<String, Object> banner3 = new HashMap<>();
        banner3.put("id", 3);
        banner3.put("title", "专业教练");
        banner3.put("description", "一对一私教服务");
        banner3.put("imageUrl", "/images/banner3.jpg");
        banner3.put("linkType", "page");
        banner3.put("linkUrl", "/pages/trainer/trainer");
        banners.add(banner3);
        
        return banners;
    }

    @Override
    public Map<String, Object> getActiveGymInfo() {
        Map<String, Object> gymInfo = new HashMap<>();
        gymInfo.put("gymName", "BlackPink铁馆");
        gymInfo.put("gymLogo", "/images/logo.png");
        gymInfo.put("gymSlogan", "自由挥洒友好馆");
        gymInfo.put("phone", "18910477653");
        gymInfo.put("businessHours", "00:00 - 23:59");
        gymInfo.put("address", "北京市亦庄经济技术开发区科创十三街凯工大厦3号楼207");
        gymInfo.put("features", Arrays.asList("24小时自助健身服务", "24小时淋浴", "每分钟0.4元"));
        gymInfo.put("statusText", "当前空闲");
        
        return gymInfo;
    }

    @Override
    public List<Map<String, Object>> getActiveRechargePromotions() {
        List<Map<String, Object>> promotions = new ArrayList<>();
        
        Map<String, Object> promo1 = new HashMap<>();
        promo1.put("id", 1);
        promo1.put("title", "充值送优惠");
        promo1.put("description", "相当于8.5折！充值399元送71元");
        promo1.put("rechargeAmount", 399.00);
        promo1.put("bonusAmount", 71.00);
        promo1.put("discountRate", 8.5);
        promo1.put("enabled", true);
        promotions.add(promo1);
        
        Map<String, Object> promo2 = new HashMap<>();
        promo2.put("id", 2);
        promo2.put("title", "充值送优惠");
        promo2.put("description", "相当于6.8折！充值999元送451元");
        promo2.put("rechargeAmount", 999.00);
        promo2.put("bonusAmount", 451.00);
        promo2.put("discountRate", 6.8);
        promo2.put("enabled", true);
        promotions.add(promo2);
        
        Map<String, Object> promo3 = new HashMap<>();
        promo3.put("id", 3);
        promo3.put("title", "充值送优惠");
        promo3.put("description", "相当于5.8折！充值1999元送1401元");
        promo3.put("rechargeAmount", 1999.00);
        promo3.put("bonusAmount", 1401.00);
        promo3.put("discountRate", 5.8);
        promo3.put("enabled", true);
        promotions.add(promo3);
        
        Map<String, Object> promo4 = new HashMap<>();
        promo4.put("id", 4);
        promo4.put("title", "充值送优惠");
        promo4.put("description", "相当于5.3折！充值3999元送3456元");
        promo4.put("rechargeAmount", 3999.00);
        promo4.put("bonusAmount", 3456.00);
        promo4.put("discountRate", 5.3);
        promo4.put("enabled", true);
        promotions.add(promo4);
        
        return promotions;
    }

    @Override
    public List<Map<String, Object>> getActiveMembershipCards() {
        List<Map<String, Object>> cards = new ArrayList<>();
        
        Map<String, Object> card1 = new HashMap<>();
        card1.put("id", 1);
        card1.put("cardName", "学生限时双月特惠600元");
        card1.put("cardType", "student");
        card1.put("price", 600.00);
        card1.put("originalPrice", 800.00);
        card1.put("validityPeriod", "60天");
        card1.put("validityDays", 60);
        card1.put("features", Arrays.asList("学生专享", "双月特惠", "联系前台"));
        card1.put("description", "学生限时双月特惠，需联系前台办理");
        card1.put("backgroundColor", "linear-gradient(135deg, #FFD700, #FFA500)");
        card1.put("textColor", "#000000");
        card1.put("isRecommended", true);
        card1.put("enabled", true);
        cards.add(card1);
        
        Map<String, Object> card2 = new HashMap<>();
        card2.put("id", 2);
        card2.put("cardName", "公司共享卡（私信订制）");
        card2.put("cardType", "company");
        card2.put("price", 20000.00);
        card2.put("originalPrice", 40000.00);
        card2.put("validityPeriod", "12月");
        card2.put("validityDays", 365);
        card2.put("features", Arrays.asList("企业定制", "共享使用", "私信订制"));
        card2.put("description", "企业级健身服务，支持多人共享使用");
        card2.put("backgroundColor", "linear-gradient(135deg, #FF6B35, #FF8E53)");
        card2.put("textColor", "#ffffff");
        card2.put("isRecommended", true);
        card2.put("enabled", true);
        cards.add(card2);
        
        Map<String, Object> card3 = new HashMap<>();
        card3.put("id", 3);
        card3.put("cardName", "自由教练30天卡");
        card3.put("cardType", "freedom");
        card3.put("price", 999.00);
        card3.put("validityPeriod", "30天");
        card3.put("validityDays", 30);
        card3.put("features", Arrays.asList("自由选择", "专业指导", "30天有效"));
        card3.put("description", "30天自由教练服务，专业指导训练");
        card3.put("backgroundColor", "linear-gradient(135deg, #667eea, #764ba2)");
        card3.put("textColor", "#ffffff");
        card3.put("isRecommended", false);
        card3.put("enabled", true);
        cards.add(card3);
        
        return cards;
    }

    @Override
    public List<Map<String, Object>> getActivePersonalTrainingCards() {
        List<Map<String, Object>> cards = new ArrayList<>();
        
        Map<String, Object> card1 = new HashMap<>();
        card1.put("id", 1);
        card1.put("cardName", "私教课（50送3）");
        card1.put("cardType", "personal50");
        card1.put("price", 20000.00);
        card1.put("validityPeriod", "24月");
        card1.put("validityDays", 730);
        card1.put("totalSessions", 50);
        card1.put("bonusSessions", 3);
        card1.put("availableTrainers", Arrays.asList("明明", "昊昊"));
        card1.put("courseTypes", Arrays.asList("力量训练", "有氧训练", "功能性训练"));
        card1.put("description", "50节私教课程，额外赠送3节");
        card1.put("backgroundColor", "linear-gradient(135deg, #FF6B35, #FF8E53)");
        card1.put("textColor", "#ffffff");
        card1.put("isRecommended", true);
        card1.put("enabled", true);
        cards.add(card1);
        
        Map<String, Object> card2 = new HashMap<>();
        card2.put("id", 2);
        card2.put("cardName", "私教课（20送1）");
        card2.put("cardType", "personal20");
        card2.put("price", 8000.00);
        card2.put("validityPeriod", "12月");
        card2.put("validityDays", 365);
        card2.put("totalSessions", 20);
        card2.put("bonusSessions", 1);
        card2.put("availableTrainers", Arrays.asList("明明", "昊昊"));
        card2.put("courseTypes", Arrays.asList("力量训练", "有氧训练"));
        card2.put("description", "20节私教课程，额外赠送1节");
        card2.put("backgroundColor", "linear-gradient(135deg, #667eea, #764ba2)");
        card2.put("textColor", "#ffffff");
        card2.put("isRecommended", true);
        card2.put("enabled", true);
        cards.add(card2);
        
        Map<String, Object> card3 = new HashMap<>();
        card3.put("id", 3);
        card3.put("cardName", "私教课（10节）");
        card3.put("cardType", "personal10");
        card3.put("price", 4500.00);
        card3.put("validityPeriod", "6月");
        card3.put("validityDays", 180);
        card3.put("totalSessions", 10);
        card3.put("bonusSessions", 0);
        card3.put("availableTrainers", Arrays.asList("明明", "昊昊"));
        card3.put("courseTypes", Arrays.asList("力量训练", "有氧训练"));
        card3.put("description", "10节私教课程");
        card3.put("backgroundColor", "linear-gradient(135deg, #FF1493, #FF69B4)");
        card3.put("textColor", "#ffffff");
        card3.put("isRecommended", false);
        card3.put("enabled", true);
        cards.add(card3);
        
        Map<String, Object> card4 = new HashMap<>();
        card4.put("id", 4);
        card4.put("cardName", "私教课1节");
        card4.put("cardType", "personal1");
        card4.put("price", 450.00);
        card4.put("validityPeriod", "1月");
        card4.put("validityDays", 30);
        card4.put("totalSessions", 1);
        card4.put("bonusSessions", 0);
        card4.put("availableTrainers", Arrays.asList("明明", "昊昊"));
        card4.put("courseTypes", Arrays.asList("力量训练", "有氧训练"));
        card4.put("description", "单节私教课程体验");
        card4.put("backgroundColor", "linear-gradient(135deg, #32CD32, #98FB98)");
        card4.put("textColor", "#ffffff");
        card4.put("isRecommended", false);
        card4.put("enabled", true);
        cards.add(card4);
        
        return cards;
    }

    @Override
    public List<Map<String, Object>> getFeaturedTrainers() {
        List<Map<String, Object>> trainers = new ArrayList<>();
        
        Map<String, Object> trainer1 = new HashMap<>();
        trainer1.put("id", 1);
        trainer1.put("trainerName", "昊昊");
        trainer1.put("avatarUrl", "/images/trainer1.png");
        trainer1.put("specialty", "健美运动员，实践经验丰富");
        trainer1.put("experience", "5年专业健身指导经验");
        trainer1.put("introduction", "专业健美运动员，擅长力量训练和肌肉塑形，具有丰富的实践经验和理论知识。");
        trainer1.put("certifications", Arrays.asList("国家健身教练资格证", "健美协会认证"));
        trainer1.put("contactInfo", "微信：haohao_fitness");
        trainer1.put("enabled", true);
        trainer1.put("isFeatured", true);
        trainers.add(trainer1);
        
        Map<String, Object> trainer2 = new HashMap<>();
        trainer2.put("id", 2);
        trainer2.put("trainerName", "明明");
        trainer2.put("avatarUrl", "/images/trainer2.png");
        trainer2.put("specialty", "健身评审，减脂增肌");
        trainer2.put("experience", "3年减脂增肌指导经验");
        trainer2.put("introduction", "专业健身评审，擅长减脂增肌训练计划制定，帮助会员达到理想身材。");
        trainer2.put("certifications", Arrays.asList("ACSM认证私人教练", "营养师资格证"));
        trainer2.put("contactInfo", "微信：mingming_fit");
        trainer2.put("enabled", true);
        trainer2.put("isFeatured", true);
        trainers.add(trainer2);
        
        return trainers;
    }

    @Override
    public Map<String, Object> getHomePageConfig() {
        Map<String, Object> config = new HashMap<>();
        
        // 轮播图
        config.put("banners", getActiveBanners());
        
        // 场馆信息
        config.put("gymInfo", getActiveGymInfo());
        
        // 充值优惠
        config.put("rechargePromotions", getActiveRechargePromotions());
        
        // 会员卡
        config.put("membershipCards", getActiveMembershipCards());
        
        // 教练信息
        config.put("trainers", getFeaturedTrainers());
        
        return config;
    }

    @Override
    public Map<String, Object> getRechargePageConfig() {
        Map<String, Object> config = new HashMap<>();
        
        // 充值优惠
        config.put("rechargePromotions", getActiveRechargePromotions());
        
        // 会员卡
        config.put("membershipCards", getActiveMembershipCards());
        
        // 私教卡
        config.put("personalTrainingCards", getActivePersonalTrainingCards());
        
        return config;
    }

    // ==================== 管理功能实现 ====================
    // 注意：以下方法为模拟实现，实际项目中应该操作数据库

    @Override
    public void saveBanner(Map<String, Object> bannerData) {
        log.info("保存轮播图配置: {}", bannerData);
        // 实际实现中应该保存到数据库
    }

    @Override
    public void updateBanner(Map<String, Object> bannerData) {
        log.info("更新轮播图配置: {}", bannerData);
        // 实际实现中应该更新数据库记录
    }

    @Override
    public void deleteBanner(Long id) {
        log.info("删除轮播图配置: {}", id);
        // 实际实现中应该从数据库删除记录
    }

    @Override
    public void updateBannerStatus(Long id, Boolean enabled) {
        log.info("更新轮播图状态: id={}, enabled={}", id, enabled);
        // 实际实现中应该更新数据库记录的状态字段
    }

    @Override
    public void saveGymInfo(Map<String, Object> gymInfoData) {
        log.info("保存场馆信息配置: {}", gymInfoData);
        // 实际实现中应该保存到数据库
    }

    @Override
    public void saveRechargePromotion(Map<String, Object> promotionData) {
        log.info("保存充值优惠配置: {}", promotionData);
        // 实际实现中应该保存到数据库
    }

    @Override
    public void updateRechargePromotion(Map<String, Object> promotionData) {
        log.info("更新充值优惠配置: {}", promotionData);
        // 实际实现中应该更新数据库记录
    }

    @Override
    public void deleteRechargePromotion(Long id) {
        log.info("删除充值优惠配置: {}", id);
        // 实际实现中应该从数据库删除记录
    }

    @Override
    public void updatePromotionStatus(Long id, Boolean enabled) {
        log.info("更新充值优惠状态: id={}, enabled={}", id, enabled);
        // 实际实现中应该更新数据库记录的状态字段
    }

    @Override
    public void saveMembershipCard(Map<String, Object> cardData) {
        log.info("保存会员卡配置: {}", cardData);
        // 实际实现中应该保存到数据库
    }

    @Override
    public void updateMembershipCard(Map<String, Object> cardData) {
        log.info("更新会员卡配置: {}", cardData);
        // 实际实现中应该更新数据库记录
    }

    @Override
    public void deleteMembershipCard(Long id) {
        log.info("删除会员卡配置: {}", id);
        // 实际实现中应该从数据库删除记录
    }

    @Override
    public void updateMembershipCardStatus(Long id, Boolean enabled) {
        log.info("更新会员卡状态: id={}, enabled={}", id, enabled);
        // 实际实现中应该更新数据库记录的状态字段
    }

    @Override
    public void updateMembershipCardRecommend(Long id, Boolean isRecommended) {
        log.info("更新会员卡推荐状态: id={}, isRecommended={}", id, isRecommended);
        // 实际实现中应该更新数据库记录的推荐状态字段
    }

    @Override
    public void savePersonalTrainingCard(Map<String, Object> cardData) {
        log.info("保存私教卡配置: {}", cardData);
        // 实际实现中应该保存到数据库
    }

    @Override
    public void updatePersonalTrainingCard(Map<String, Object> cardData) {
        log.info("更新私教卡配置: {}", cardData);
        // 实际实现中应该更新数据库记录
    }

    @Override
    public void deletePersonalTrainingCard(Long id) {
        log.info("删除私教卡配置: {}", id);
        // 实际实现中应该从数据库删除记录
    }

    @Override
    public void updatePersonalTrainingCardStatus(Long id, Boolean enabled) {
        log.info("更新私教卡状态: id={}, enabled={}", id, enabled);
        // 实际实现中应该更新数据库记录的状态字段
    }

    @Override
    public void saveTrainer(Map<String, Object> trainerData) {
        log.info("保存教练配置: {}", trainerData);
        // 实际实现中应该保存到数据库
    }

    @Override
    public void updateTrainer(Map<String, Object> trainerData) {
        log.info("更新教练配置: {}", trainerData);
        // 实际实现中应该更新数据库记录
    }

    @Override
    public void deleteTrainer(Long id) {
        log.info("删除教练配置: {}", id);
        // 实际实现中应该从数据库删除记录
    }

    @Override
    public void updateTrainerStatus(Long id, Boolean enabled) {
        log.info("更新教练状态: id={}, enabled={}", id, enabled);
        // 实际实现中应该更新数据库记录的状态字段
    }

    @Override
    public void updateTrainerFeatured(Long id, Boolean isFeatured) {
        log.info("更新教练推荐状态: id={}, isFeatured={}", id, isFeatured);
        // 实际实现中应该更新数据库记录的推荐状态字段
    }
} 