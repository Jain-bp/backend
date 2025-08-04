package com.blackpink.gym.controller;

import com.blackpink.gym.common.Result;
import com.blackpink.gym.service.MiniprogramConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 小程序配置控制器
 */
@RestController
@RequestMapping("/miniprogram-config")
@RequiredArgsConstructor
@Slf4j
public class MiniprogramConfigController {

    private final MiniprogramConfigService miniprogramConfigService;

    // ==================== 查询接口 ====================

    /**
     * 获取轮播图配置
     */
    @GetMapping("/banners")
    public Result<?> getBanners() {
        try {
            return Result.success(miniprogramConfigService.getActiveBanners());
        } catch (Exception e) {
            log.error("获取轮播图配置失败", e);
            return Result.error("获取轮播图配置失败: " + e.getMessage());
        }
    }

    /**
     * 获取场馆信息配置
     */
    @GetMapping("/gym-info")
    public Result<?> getGymInfo() {
        try {
            return Result.success(miniprogramConfigService.getActiveGymInfo());
        } catch (Exception e) {
            log.error("获取场馆信息失败", e);
            return Result.error("获取场馆信息失败: " + e.getMessage());
        }
    }

    /**
     * 获取充值优惠配置
     */
    @GetMapping("/recharge-promotions")
    public Result<?> getRechargePromotions() {
        try {
            return Result.success(miniprogramConfigService.getActiveRechargePromotions());
        } catch (Exception e) {
            log.error("获取充值优惠配置失败", e);
            return Result.error("获取充值优惠配置失败: " + e.getMessage());
        }
    }

    /**
     * 获取会员卡配置
     */
    @GetMapping("/membership-cards")
    public Result<?> getMembershipCards() {
        try {
            return Result.success(miniprogramConfigService.getActiveMembershipCards());
        } catch (Exception e) {
            log.error("获取会员卡配置失败", e);
            return Result.error("获取会员卡配置失败: " + e.getMessage());
        }
    }

    /**
     * 获取私教卡配置
     */
    @GetMapping("/personal-training-cards")
    public Result<?> getPersonalTrainingCards() {
        try {
            return Result.success(miniprogramConfigService.getActivePersonalTrainingCards());
        } catch (Exception e) {
            log.error("获取私教卡配置失败", e);
            return Result.error("获取私教卡配置失败: " + e.getMessage());
        }
    }

    /**
     * 获取教练信息配置
     */
    @GetMapping("/trainers")
    public Result<?> getTrainers() {
        try {
            return Result.success(miniprogramConfigService.getFeaturedTrainers());
        } catch (Exception e) {
            log.error("获取教练信息失败", e);
            return Result.error("获取教练信息失败: " + e.getMessage());
        }
    }

    /**
     * 获取首页所有配置信息（一次性获取）
     */
    @GetMapping("/home-config")
    public Result<?> getHomeConfig() {
        try {
            Map<String, Object> config = miniprogramConfigService.getHomePageConfig();
            return Result.success(config);
        } catch (Exception e) {
            log.error("获取首页配置失败", e);
            return Result.error("获取首页配置失败: " + e.getMessage());
        }
    }

    /**
     * 获取充值页面配置信息
     */
    @GetMapping("/recharge-config")
    public Result<?> getRechargeConfig() {
        try {
            Map<String, Object> config = miniprogramConfigService.getRechargePageConfig();
            return Result.success(config);
        } catch (Exception e) {
            log.error("获取充值页面配置失败", e);
            return Result.error("获取充值页面配置失败: " + e.getMessage());
        }
    }

    // ==================== 轮播图管理 ====================

    /**
     * 保存轮播图配置
     */
    @PostMapping("/banner")
    public Result<?> saveBanner(@RequestBody Map<String, Object> bannerData) {
        try {
            miniprogramConfigService.saveBanner(bannerData);
            return Result.success("轮播图保存成功");
        } catch (Exception e) {
            log.error("保存轮播图失败", e);
            return Result.error("保存轮播图失败: " + e.getMessage());
        }
    }

    /**
     * 更新轮播图配置
     */
    @PutMapping("/banner")
    public Result<?> updateBanner(@RequestBody Map<String, Object> bannerData) {
        try {
            miniprogramConfigService.updateBanner(bannerData);
            return Result.success("轮播图更新成功");
        } catch (Exception e) {
            log.error("更新轮播图失败", e);
            return Result.error("更新轮播图失败: " + e.getMessage());
        }
    }

    /**
     * 删除轮播图配置
     */
    @DeleteMapping("/banner/{id}")
    public Result<?> deleteBanner(@PathVariable Long id) {
        try {
            miniprogramConfigService.deleteBanner(id);
            return Result.success("轮播图删除成功");
        } catch (Exception e) {
            log.error("删除轮播图失败", e);
            return Result.error("删除轮播图失败: " + e.getMessage());
        }
    }

    /**
     * 更新轮播图状态
     */
    @PutMapping("/banner/{id}/status")
    public Result<?> updateBannerStatus(@PathVariable Long id, @RequestBody Map<String, Object> statusData) {
        try {
            Boolean enabled = (Boolean) statusData.get("enabled");
            miniprogramConfigService.updateBannerStatus(id, enabled);
            return Result.success("轮播图状态更新成功");
        } catch (Exception e) {
            log.error("更新轮播图状态失败", e);
            return Result.error("更新轮播图状态失败: " + e.getMessage());
        }
    }

    // ==================== 场馆信息管理 ====================

    /**
     * 保存场馆信息配置
     */
    @PutMapping("/gym-info")
    public Result<?> saveGymInfo(@RequestBody Map<String, Object> gymInfoData) {
        try {
            miniprogramConfigService.saveGymInfo(gymInfoData);
            return Result.success("场馆信息保存成功");
        } catch (Exception e) {
            log.error("保存场馆信息失败", e);
            return Result.error("保存场馆信息失败: " + e.getMessage());
        }
    }

    // ==================== 充值优惠管理 ====================

    /**
     * 保存充值优惠配置
     */
    @PostMapping("/recharge-promotion")
    public Result<?> saveRechargePromotion(@RequestBody Map<String, Object> promotionData) {
        try {
            miniprogramConfigService.saveRechargePromotion(promotionData);
            return Result.success("充值优惠保存成功");
        } catch (Exception e) {
            log.error("保存充值优惠失败", e);
            return Result.error("保存充值优惠失败: " + e.getMessage());
        }
    }

    /**
     * 更新充值优惠配置
     */
    @PutMapping("/recharge-promotion")
    public Result<?> updateRechargePromotion(@RequestBody Map<String, Object> promotionData) {
        try {
            miniprogramConfigService.updateRechargePromotion(promotionData);
            return Result.success("充值优惠更新成功");
        } catch (Exception e) {
            log.error("更新充值优惠失败", e);
            return Result.error("更新充值优惠失败: " + e.getMessage());
        }
    }

    /**
     * 删除充值优惠配置
     */
    @DeleteMapping("/recharge-promotion/{id}")
    public Result<?> deleteRechargePromotion(@PathVariable Long id) {
        try {
            miniprogramConfigService.deleteRechargePromotion(id);
            return Result.success("充值优惠删除成功");
        } catch (Exception e) {
            log.error("删除充值优惠失败", e);
            return Result.error("删除充值优惠失败: " + e.getMessage());
        }
    }

    /**
     * 更新充值优惠状态
     */
    @PutMapping("/recharge-promotion/{id}/status")
    public Result<?> updatePromotionStatus(@PathVariable Long id, @RequestBody Map<String, Object> statusData) {
        try {
            Boolean enabled = (Boolean) statusData.get("enabled");
            miniprogramConfigService.updatePromotionStatus(id, enabled);
            return Result.success("充值优惠状态更新成功");
        } catch (Exception e) {
            log.error("更新充值优惠状态失败", e);
            return Result.error("更新充值优惠状态失败: " + e.getMessage());
        }
    }

    // ==================== 会员卡管理 ====================

    /**
     * 保存会员卡配置
     */
    @PostMapping("/membership-card")
    public Result<?> saveMembershipCard(@RequestBody Map<String, Object> cardData) {
        try {
            miniprogramConfigService.saveMembershipCard(cardData);
            return Result.success("会员卡保存成功");
        } catch (Exception e) {
            log.error("保存会员卡失败", e);
            return Result.error("保存会员卡失败: " + e.getMessage());
        }
    }

    /**
     * 更新会员卡配置
     */
    @PutMapping("/membership-card")
    public Result<?> updateMembershipCard(@RequestBody Map<String, Object> cardData) {
        try {
            miniprogramConfigService.updateMembershipCard(cardData);
            return Result.success("会员卡更新成功");
        } catch (Exception e) {
            log.error("更新会员卡失败", e);
            return Result.error("更新会员卡失败: " + e.getMessage());
        }
    }

    /**
     * 删除会员卡配置
     */
    @DeleteMapping("/membership-card/{id}")
    public Result<?> deleteMembershipCard(@PathVariable Long id) {
        try {
            miniprogramConfigService.deleteMembershipCard(id);
            return Result.success("会员卡删除成功");
        } catch (Exception e) {
            log.error("删除会员卡失败", e);
            return Result.error("删除会员卡失败: " + e.getMessage());
        }
    }

    /**
     * 更新会员卡状态
     */
    @PutMapping("/membership-card/{id}/status")
    public Result<?> updateMembershipCardStatus(@PathVariable Long id, @RequestBody Map<String, Object> statusData) {
        try {
            Boolean enabled = (Boolean) statusData.get("enabled");
            miniprogramConfigService.updateMembershipCardStatus(id, enabled);
            return Result.success("会员卡状态更新成功");
        } catch (Exception e) {
            log.error("更新会员卡状态失败", e);
            return Result.error("更新会员卡状态失败: " + e.getMessage());
        }
    }

    /**
     * 更新会员卡推荐状态
     */
    @PutMapping("/membership-card/{id}/recommend")
    public Result<?> updateMembershipCardRecommend(@PathVariable Long id, @RequestBody Map<String, Object> recommendData) {
        try {
            Boolean isRecommended = (Boolean) recommendData.get("isRecommended");
            miniprogramConfigService.updateMembershipCardRecommend(id, isRecommended);
            return Result.success("会员卡推荐状态更新成功");
        } catch (Exception e) {
            log.error("更新会员卡推荐状态失败", e);
            return Result.error("更新会员卡推荐状态失败: " + e.getMessage());
        }
    }

    // ==================== 私教卡管理 ====================

    /**
     * 保存私教卡配置
     */
    @PostMapping("/personal-training-card")
    public Result<?> savePersonalTrainingCard(@RequestBody Map<String, Object> cardData) {
        try {
            miniprogramConfigService.savePersonalTrainingCard(cardData);
            return Result.success("私教卡保存成功");
        } catch (Exception e) {
            log.error("保存私教卡失败", e);
            return Result.error("保存私教卡失败: " + e.getMessage());
        }
    }

    /**
     * 更新私教卡配置
     */
    @PutMapping("/personal-training-card")
    public Result<?> updatePersonalTrainingCard(@RequestBody Map<String, Object> cardData) {
        try {
            miniprogramConfigService.updatePersonalTrainingCard(cardData);
            return Result.success("私教卡更新成功");
        } catch (Exception e) {
            log.error("更新私教卡失败", e);
            return Result.error("更新私教卡失败: " + e.getMessage());
        }
    }

    /**
     * 删除私教卡配置
     */
    @DeleteMapping("/personal-training-card/{id}")
    public Result<?> deletePersonalTrainingCard(@PathVariable Long id) {
        try {
            miniprogramConfigService.deletePersonalTrainingCard(id);
            return Result.success("私教卡删除成功");
        } catch (Exception e) {
            log.error("删除私教卡失败", e);
            return Result.error("删除私教卡失败: " + e.getMessage());
        }
    }

    /**
     * 更新私教卡状态
     */
    @PutMapping("/personal-training-card/{id}/status")
    public Result<?> updatePersonalTrainingCardStatus(@PathVariable Long id, @RequestBody Map<String, Object> statusData) {
        try {
            Boolean enabled = (Boolean) statusData.get("enabled");
            miniprogramConfigService.updatePersonalTrainingCardStatus(id, enabled);
            return Result.success("私教卡状态更新成功");
        } catch (Exception e) {
            log.error("更新私教卡状态失败", e);
            return Result.error("更新私教卡状态失败: " + e.getMessage());
        }
    }

    // ==================== 教练管理 ====================

    /**
     * 保存教练配置
     */
    @PostMapping("/trainer")
    public Result<?> saveTrainer(@RequestBody Map<String, Object> trainerData) {
        try {
            miniprogramConfigService.saveTrainer(trainerData);
            return Result.success("教练信息保存成功");
        } catch (Exception e) {
            log.error("保存教练信息失败", e);
            return Result.error("保存教练信息失败: " + e.getMessage());
        }
    }

    /**
     * 更新教练配置
     */
    @PutMapping("/trainer")
    public Result<?> updateTrainer(@RequestBody Map<String, Object> trainerData) {
        try {
            miniprogramConfigService.updateTrainer(trainerData);
            return Result.success("教练信息更新成功");
        } catch (Exception e) {
            log.error("更新教练信息失败", e);
            return Result.error("更新教练信息失败: " + e.getMessage());
        }
    }

    /**
     * 删除教练配置
     */
    @DeleteMapping("/trainer/{id}")
    public Result<?> deleteTrainer(@PathVariable Long id) {
        try {
            miniprogramConfigService.deleteTrainer(id);
            return Result.success("教练信息删除成功");
        } catch (Exception e) {
            log.error("删除教练信息失败", e);
            return Result.error("删除教练信息失败: " + e.getMessage());
        }
    }

    /**
     * 更新教练状态
     */
    @PutMapping("/trainer/{id}/status")
    public Result<?> updateTrainerStatus(@PathVariable Long id, @RequestBody Map<String, Object> statusData) {
        try {
            Boolean enabled = (Boolean) statusData.get("enabled");
            miniprogramConfigService.updateTrainerStatus(id, enabled);
            return Result.success("教练状态更新成功");
        } catch (Exception e) {
            log.error("更新教练状态失败", e);
            return Result.error("更新教练状态失败: " + e.getMessage());
        }
    }

    /**
     * 更新教练推荐状态
     */
    @PutMapping("/trainer/{id}/featured")
    public Result<?> updateTrainerFeatured(@PathVariable Long id, @RequestBody Map<String, Object> featuredData) {
        try {
            Boolean isFeatured = (Boolean) featuredData.get("isFeatured");
            miniprogramConfigService.updateTrainerFeatured(id, isFeatured);
            return Result.success("教练推荐状态更新成功");
        } catch (Exception e) {
            log.error("更新教练推荐状态失败", e);
            return Result.error("更新教练推荐状态失败: " + e.getMessage());
        }
    }
} 