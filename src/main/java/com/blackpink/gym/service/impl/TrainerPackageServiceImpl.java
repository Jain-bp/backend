package com.blackpink.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.blackpink.gym.entity.TrainerPackage;
import com.blackpink.gym.mapper.TrainerPackageMapper;
import com.blackpink.gym.service.TrainerPackageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 私教套餐服务实现类
 */
@Service
public class TrainerPackageServiceImpl extends ServiceImpl<TrainerPackageMapper, TrainerPackage> implements TrainerPackageService {

    @Override
    public IPage<TrainerPackage> getPackagePage(Integer current, Integer size, String packageName, String packageType, Integer status) {
        Page<TrainerPackage> page = new Page<>(current, size);
        QueryWrapper<TrainerPackage> wrapper = new QueryWrapper<>();
        
        if (packageName != null && !packageName.trim().isEmpty()) {
            wrapper.like("package_name", packageName);
        }
        if (packageType != null && !packageType.trim().isEmpty()) {
            wrapper.eq("package_type", packageType);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }
        
        wrapper.orderByAsc("sort_order")
               .orderByDesc("create_time");
        
        return this.page(page, wrapper);
    }

    @Override
    public List<TrainerPackage> getActivePackages() {
        QueryWrapper<TrainerPackage> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1)
               .orderByAsc("sort_order")
               .orderByDesc("create_time");
        
        return this.list(wrapper);
    }

    @Override
    public List<TrainerPackage> getPackagesByType(String packageType) {
        QueryWrapper<TrainerPackage> wrapper = new QueryWrapper<>();
        wrapper.eq("package_type", packageType)
               .eq("status", 1)
               .orderByAsc("sort_order")
               .orderByDesc("create_time");
        
        return this.list(wrapper);
    }

    @Override
    @Transactional
    public boolean createPackage(TrainerPackage trainerPackage) {
        trainerPackage.setCreateTime(LocalDateTime.now());
        trainerPackage.setUpdateTime(LocalDateTime.now());
        if (trainerPackage.getStatus() == null) {
            trainerPackage.setStatus(1);
        }
        if (trainerPackage.getSortOrder() == null) {
            trainerPackage.setSortOrder(0);
        }
        return this.save(trainerPackage);
    }

    @Override
    @Transactional
    public boolean updatePackage(TrainerPackage trainerPackage) {
        trainerPackage.setUpdateTime(LocalDateTime.now());
        return this.updateById(trainerPackage);
    }

    @Override
    @Transactional
    public boolean deletePackage(Long id) {
        return this.removeById(id);
    }
} 