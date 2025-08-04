package com.blackpink.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.blackpink.gym.entity.GroupPackage;
import com.blackpink.gym.mapper.GroupPackageMapper;
import com.blackpink.gym.service.GroupPackageService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 团包套餐Service实现类
 */
@Service
public class GroupPackageServiceImpl extends ServiceImpl<GroupPackageMapper, GroupPackage> implements GroupPackageService {

    @Override
    public IPage<GroupPackage> getPackagePage(int current, int size, String packageType) {
        Page<GroupPackage> page = new Page<>(current, size);
        QueryWrapper<GroupPackage> queryWrapper = new QueryWrapper<>();
        
        if (StringUtils.hasText(packageType)) {
            queryWrapper.eq("package_type", packageType);
        }
        
        queryWrapper.eq("status", 1)
                   .orderByAsc("sort_order")
                   .orderByDesc("create_time");
        
        return page(page, queryWrapper);
    }

    @Override
    public List<GroupPackage> getPackagesByType(String packageType) {
        QueryWrapper<GroupPackage> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("package_type", packageType)
                   .eq("status", 1)
                   .orderByAsc("sort_order")
                   .orderByDesc("create_time");
        
        return list(queryWrapper);
    }

    @Override
    public List<GroupPackage> getRecommendedPackages() {
        QueryWrapper<GroupPackage> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1)
                   .eq("is_recommended", 1)
                   .orderByAsc("sort_order")
                   .orderByDesc("create_time");
        
        return list(queryWrapper);
    }

    @Override
    public boolean createPackage(GroupPackage groupPackage) {
        groupPackage.setCreateTime(LocalDateTime.now());
        groupPackage.setUpdateTime(LocalDateTime.now());
        
        if (groupPackage.getStatus() == null) {
            groupPackage.setStatus(1);
        }
        if (groupPackage.getIsRecommended() == null) {
            groupPackage.setIsRecommended(0);
        }
        if (groupPackage.getSortOrder() == null) {
            groupPackage.setSortOrder(0);
        }
        if (groupPackage.getMaxMembers() == null) {
            groupPackage.setMaxMembers(10);
        }
        
        // 确保features是有效的JSON数组
        if (groupPackage.getFeatures() == null || groupPackage.getFeatures().trim().isEmpty()) {
            groupPackage.setFeatures("[]");
        }
        
        return save(groupPackage);
    }

    @Override
    public boolean updatePackage(GroupPackage groupPackage) {
        groupPackage.setUpdateTime(LocalDateTime.now());
        
        // 确保features是有效的JSON数组
        if (groupPackage.getFeatures() == null || groupPackage.getFeatures().trim().isEmpty()) {
            groupPackage.setFeatures("[]");
        }
        
        return updateById(groupPackage);
    }

    @Override
    public boolean deletePackage(Long id) {
        return removeById(id);
    }
} 