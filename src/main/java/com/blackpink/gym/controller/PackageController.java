package com.blackpink.gym.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.blackpink.gym.common.Result;
import com.blackpink.gym.entity.Package;
import com.blackpink.gym.service.PackageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 套餐管理控制器
 */
@RestController
@RequestMapping("/package")
@CrossOrigin(origins = "*")
public class PackageController {
    
    @Autowired
    private PackageService packageService;
    
    /**
     * 分页查询套餐列表（管理端）
     */
    @GetMapping("/page")
    public Result<IPage<Package>> getPackagePage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String packageName,
            @RequestParam(required = false) String packageType,
            @RequestParam(required = false) String packageCategory,
            @RequestParam(required = false) Integer status) {
        try {
            IPage<Package> page = packageService.getPackagePage(current, size, packageName, packageType, packageCategory, status);
            return Result.success(page);
        } catch (Exception e) {
            return Result.error("获取套餐列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据套餐类型获取套餐列表（小程序端）
     */
    @GetMapping("/type/{packageType}")
    public Result<List<Package>> getPackagesByType(@PathVariable String packageType) {
        try {
            List<Package> packages = packageService.getPackagesByType(packageType);
            return Result.success(packages);
        } catch (Exception e) {
            return Result.error("获取套餐列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据套餐类型和分类获取套餐列表（小程序端）
     */
    @GetMapping("/type/{packageType}/category/{packageCategory}")
    public Result<List<Package>> getPackagesByTypeAndCategory(
            @PathVariable String packageType, 
            @PathVariable String packageCategory) {
        try {
            List<Package> packages = packageService.getPackagesByTypeAndCategory(packageType, packageCategory);
            return Result.success(packages);
        } catch (Exception e) {
            return Result.error("获取套餐列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取所有有效套餐（小程序端）
     */
    @GetMapping("/all")
    public Result<Map<String, List<Package>>> getAllPackages() {
        try {
            Map<String, List<Package>> packages = packageService.getAllPackagesGrouped();
            return Result.success(packages);
        } catch (Exception e) {
            return Result.error("获取套餐列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取推荐套餐（小程序端）
     */
    @GetMapping("/recommended")
    public Result<List<Package>> getRecommendedPackages() {
        try {
            List<Package> packages = packageService.getRecommendedPackages();
            return Result.success(packages);
        } catch (Exception e) {
            return Result.error("获取推荐套餐失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取套餐详情
     */
    @GetMapping("/{id}")
    public Result<Package> getPackageById(@PathVariable Long id) {
        try {
            Package packageInfo = packageService.getById(id);
            if (packageInfo == null) {
                return Result.error("套餐不存在");
            }
            return Result.success(packageInfo);
        } catch (Exception e) {
            return Result.error("获取套餐详情失败: " + e.getMessage());
        }
    }
    
    /**
     * 创建套餐（管理端）
     */
    @PostMapping
    public Result<String> createPackage(@RequestBody Package packageInfo) {
        try {
            boolean success = packageService.createPackage(packageInfo);
            if (success) {
                return Result.success("套餐创建成功");
            } else {
                return Result.error("套餐创建失败");
            }
        } catch (Exception e) {
            return Result.error("套餐创建失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新套餐（管理端）
     */
    @PutMapping("/{id}")
    public Result<String> updatePackage(@PathVariable Long id, @RequestBody Package packageInfo) {
        try {
            packageInfo.setId(id);
            boolean success = packageService.updatePackage(packageInfo);
            if (success) {
                return Result.success("套餐更新成功");
            } else {
                return Result.error("套餐更新失败");
            }
        } catch (Exception e) {
            return Result.error("套餐更新失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除套餐（管理端）
     */
    @DeleteMapping("/{id}")
    public Result<String> deletePackage(@PathVariable Long id) {
        try {
            boolean success = packageService.deletePackage(id);
            if (success) {
                return Result.success("套餐删除成功");
            } else {
                return Result.error("套餐删除失败");
            }
        } catch (Exception e) {
            return Result.error("套餐删除失败: " + e.getMessage());
        }
    }
    
    /**
     * 批量更新套餐排序（管理端）
     */
    @PutMapping("/sort")
    public Result<String> updatePackageSort(@RequestBody List<Map<String, Object>> sortData) {
        try {
            boolean success = packageService.updatePackageSort(sortData);
            if (success) {
                return Result.success("排序更新成功");
            } else {
                return Result.error("排序更新失败");
            }
        } catch (Exception e) {
            return Result.error("排序更新失败: " + e.getMessage());
        }
    }
    
    /**
     * 设置推荐套餐（管理端）
     */
    @PutMapping("/{id}/recommend")
    public Result<String> setRecommended(@PathVariable Long id, @RequestParam Boolean recommended) {
        try {
            boolean success = packageService.setRecommended(id, recommended);
            if (success) {
                return Result.success(recommended ? "设置推荐成功" : "取消推荐成功");
            } else {
                return Result.error("操作失败");
            }
        } catch (Exception e) {
            return Result.error("操作失败: " + e.getMessage());
        }
    }
} 