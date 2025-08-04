package com.blackpink.gym.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.blackpink.gym.entity.Package;

import java.util.List;
import java.util.Map;

/**
 * 套餐服务接口
 */
public interface PackageService extends IService<Package> {
    
    /**
     * 分页查询套餐列表（管理端）
     */
    IPage<Package> getPackagePage(Integer current, Integer size, String packageName, 
                                 String packageType, String packageCategory, Integer status);
    
    /**
     * 根据套餐类型获取套餐列表（小程序端）
     */
    List<Package> getPackagesByType(String packageType);
    
    /**
     * 根据套餐类型和分类获取套餐列表（小程序端）
     */
    List<Package> getPackagesByTypeAndCategory(String packageType, String packageCategory);
    
    /**
     * 获取所有有效套餐，按类型分组（小程序端）
     */
    Map<String, List<Package>> getAllPackagesGrouped();
    
    /**
     * 获取推荐套餐（小程序端）
     */
    List<Package> getRecommendedPackages();
    
    /**
     * 创建套餐（管理端）
     */
    boolean createPackage(Package packageInfo);
    
    /**
     * 更新套餐（管理端）
     */
    boolean updatePackage(Package packageInfo);
    
    /**
     * 删除套餐（管理端）
     */
    boolean deletePackage(Long id);
    
    /**
     * 批量更新套餐排序（管理端）
     */
    boolean updatePackageSort(List<Map<String, Object>> sortData);
    
    /**
     * 设置推荐套餐（管理端）
     */
    boolean setRecommended(Long id, Boolean recommended);
    
    /**
     * 根据会员卡类型获取价格
     */
    java.math.BigDecimal getPriceByMemberCardType(String cardType);
} 