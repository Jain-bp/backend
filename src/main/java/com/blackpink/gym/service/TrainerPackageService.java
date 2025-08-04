package com.blackpink.gym.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.blackpink.gym.entity.TrainerPackage;

import java.util.List;

/**
 * 私教套餐服务接口
 */
public interface TrainerPackageService extends IService<TrainerPackage> {
    
    /**
     * 分页查询私教套餐列表
     */
    IPage<TrainerPackage> getPackagePage(Integer current, Integer size, String packageName, String packageType, Integer status);
    
    /**
     * 获取有效的私教套餐列表
     */
    List<TrainerPackage> getActivePackages();
    
    /**
     * 根据套餐类型获取套餐列表
     */
    List<TrainerPackage> getPackagesByType(String packageType);
    
    /**
     * 创建私教套餐
     */
    boolean createPackage(TrainerPackage trainerPackage);
    
    /**
     * 更新私教套餐
     */
    boolean updatePackage(TrainerPackage trainerPackage);
    
    /**
     * 删除私教套餐
     */
    boolean deletePackage(Long id);
} 