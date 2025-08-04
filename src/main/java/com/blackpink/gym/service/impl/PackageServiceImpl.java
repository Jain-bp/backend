package com.blackpink.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.blackpink.gym.entity.Package;
import com.blackpink.gym.mapper.PackageMapper;
import com.blackpink.gym.service.PackageService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 套餐服务实现类
 */
@Service
public class PackageServiceImpl extends ServiceImpl<PackageMapper, Package> implements PackageService {

    @Override
    public IPage<Package> getPackagePage(Integer current, Integer size, String packageName, 
                                        String packageType, String packageCategory, Integer status) {
        Page<Package> page = new Page<>(current, size);
        QueryWrapper<Package> wrapper = new QueryWrapper<>();
        
        if (packageName != null && !packageName.trim().isEmpty()) {
            wrapper.like("package_name", packageName.trim());
        }
        if (packageType != null && !packageType.trim().isEmpty()) {
            wrapper.eq("package_type", packageType);
        }
        if (packageCategory != null && !packageCategory.trim().isEmpty()) {
            wrapper.eq("package_category", packageCategory);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }
        
        wrapper.orderByAsc("package_type", "sort_order", "create_time");
        
        return page(page, wrapper);
    }

    @Override
    public List<Package> getPackagesByType(String packageType) {
        return baseMapper.selectByPackageType(packageType);
    }

    @Override
    public List<Package> getPackagesByTypeAndCategory(String packageType, String packageCategory) {
        return baseMapper.selectByTypeAndCategory(packageType, packageCategory);
    }

    @Override
    public Map<String, List<Package>> getAllPackagesGrouped() {
        List<Package> allPackages = baseMapper.selectAllActive();
        
        Map<String, List<Package>> groupedPackages = new HashMap<>();
        groupedPackages.put("BALANCE", allPackages.stream()
                .filter(p -> "BALANCE".equals(p.getPackageType()))
                .collect(Collectors.toList()));
        groupedPackages.put("MEMBER_CARD", allPackages.stream()
                .filter(p -> "MEMBER_CARD".equals(p.getPackageType()))
                .collect(Collectors.toList()));
        groupedPackages.put("TRAINER_COURSE", allPackages.stream()
                .filter(p -> "TRAINER_COURSE".equals(p.getPackageType()))
                .collect(Collectors.toList()));
        
        return groupedPackages;
    }

    @Override
    public List<Package> getRecommendedPackages() {
        return baseMapper.selectRecommended();
    }

    @Override
    public boolean createPackage(Package packageInfo) {
        packageInfo.setCreateTime(LocalDateTime.now());
        packageInfo.setUpdateTime(LocalDateTime.now());
        if (packageInfo.getStatus() == null) {
            packageInfo.setStatus(1);
        }
        if (packageInfo.getIsRecommended() == null) {
            packageInfo.setIsRecommended(0);
        }
        if (packageInfo.getSortOrder() == null) {
            packageInfo.setSortOrder(0);
        }
        
        // 处理JSON字段，避免空字符串导致的JSON解析错误
        if (packageInfo.getFeatures() != null && packageInfo.getFeatures().trim().isEmpty()) {
            packageInfo.setFeatures(null);
        }
        if (packageInfo.getDescription() != null && packageInfo.getDescription().trim().isEmpty()) {
            packageInfo.setDescription(null);
        }
        
        return save(packageInfo);
    }

    @Override
    public boolean updatePackage(Package packageInfo) {
        packageInfo.setUpdateTime(LocalDateTime.now());
        
        // 处理JSON字段，避免空字符串导致的JSON解析错误
        if (packageInfo.getFeatures() != null && packageInfo.getFeatures().trim().isEmpty()) {
            packageInfo.setFeatures(null);
        }
        if (packageInfo.getDescription() != null && packageInfo.getDescription().trim().isEmpty()) {
            packageInfo.setDescription(null);
        }
        
        return updateById(packageInfo);
    }

    @Override
    public boolean deletePackage(Long id) {
        return removeById(id);
    }

    @Override
    public boolean updatePackageSort(List<Map<String, Object>> sortData) {
        try {
            for (Map<String, Object> item : sortData) {
                Long id = Long.valueOf(item.get("id").toString());
                Integer sortOrder = Integer.valueOf(item.get("sortOrder").toString());
                
                Package packageInfo = new Package();
                packageInfo.setId(id);
                packageInfo.setSortOrder(sortOrder);
                packageInfo.setUpdateTime(LocalDateTime.now());
                
                updateById(packageInfo);
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public boolean setRecommended(Long id, Boolean recommended) {
        Package packageInfo = new Package();
        packageInfo.setId(id);
        packageInfo.setIsRecommended(recommended ? 1 : 0);
        packageInfo.setUpdateTime(LocalDateTime.now());
        
        return updateById(packageInfo);
    }
    
    @Override
    public BigDecimal getPriceByMemberCardType(String cardType) {
        QueryWrapper<Package> wrapper = new QueryWrapper<>();
        wrapper.eq("package_type", "MEMBER_CARD")
               .eq("package_category", cardType)
               .eq("status", 1)
               .orderByAsc("sort_order")
               .last("LIMIT 1");
        
        Package packageInfo = getOne(wrapper);
        if (packageInfo != null && packageInfo.getPrice() != null) {
            return packageInfo.getPrice();
        }
        
        // 如果没有配置，返回默认价格
        switch (cardType) {
            case "TIMES":
                return new BigDecimal("50");
            case "MONTHLY":
                return new BigDecimal("299");
            case "QUARTERLY":
                return new BigDecimal("799");
            case "YEARLY":
                return new BigDecimal("2999");
            case "GROUP_PACKAGE":
                return new BigDecimal("9999");
            case "TRAINER":
                return new BigDecimal("19999");
            default:
                return new BigDecimal("100");
        }
    }
} 