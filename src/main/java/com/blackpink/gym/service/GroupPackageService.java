package com.blackpink.gym.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.blackpink.gym.entity.GroupPackage;

import java.util.List;

/**
 * 团包套餐Service接口
 */
public interface GroupPackageService extends IService<GroupPackage> {

    /**
     * 分页查询团包套餐
     */
    IPage<GroupPackage> getPackagePage(int current, int size, String packageType);

    /**
     * 根据类型查询团包套餐
     */
    List<GroupPackage> getPackagesByType(String packageType);

    /**
     * 获取推荐团包套餐
     */
    List<GroupPackage> getRecommendedPackages();

    /**
     * 创建团包套餐
     */
    boolean createPackage(GroupPackage groupPackage);

    /**
     * 更新团包套餐
     */
    boolean updatePackage(GroupPackage groupPackage);

    /**
     * 删除团包套餐
     */
    boolean deletePackage(Long id);
} 