package com.blackpink.gym.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.blackpink.gym.common.Result;
import com.blackpink.gym.entity.GroupPackage;
import com.blackpink.gym.service.GroupPackageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 团包套餐Controller
 */
@RestController
@RequestMapping("/group-package")
public class GroupPackageController {

    @Autowired
    private GroupPackageService groupPackageService;

    /**
     * 分页查询团包套餐
     */
    @GetMapping("/page")
    public Result<IPage<GroupPackage>> getPackagePage(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String packageType) {
        IPage<GroupPackage> page = groupPackageService.getPackagePage(current, size, packageType);
        return Result.success(page);
    }

    /**
     * 根据类型查询团包套餐
     */
    @GetMapping("/type/{packageType}")
    public Result<List<GroupPackage>> getPackagesByType(@PathVariable String packageType) {
        List<GroupPackage> packages = groupPackageService.getPackagesByType(packageType);
        return Result.success(packages);
    }

    /**
     * 获取推荐团包套餐
     */
    @GetMapping("/recommended")
    public Result<List<GroupPackage>> getRecommendedPackages() {
        List<GroupPackage> packages = groupPackageService.getRecommendedPackages();
        return Result.success(packages);
    }

    /**
     * 根据ID查询团包套餐
     */
    @GetMapping("/{id}")
    public Result<GroupPackage> getPackageById(@PathVariable Long id) {
        GroupPackage groupPackage = groupPackageService.getById(id);
        if (groupPackage == null) {
            return Result.error("团包套餐不存在");
        }
        return Result.success(groupPackage);
    }

    /**
     * 创建团包套餐
     */
    @PostMapping
    public Result<String> createPackage(@RequestBody GroupPackage groupPackage) {
        try {
            boolean success = groupPackageService.createPackage(groupPackage);
            if (success) {
                return Result.success("创建团包套餐成功");
            } else {
                return Result.error("创建团包套餐失败");
            }
        } catch (Exception e) {
            return Result.error("创建团包套餐失败：" + e.getMessage());
        }
    }

    /**
     * 更新团包套餐
     */
    @PutMapping("/{id}")
    public Result<String> updatePackage(@PathVariable Long id, @RequestBody GroupPackage groupPackage) {
        try {
            groupPackage.setId(id);
            boolean success = groupPackageService.updatePackage(groupPackage);
            if (success) {
                return Result.success("更新团包套餐成功");
            } else {
                return Result.error("更新团包套餐失败");
            }
        } catch (Exception e) {
            return Result.error("更新团包套餐失败：" + e.getMessage());
        }
    }

    /**
     * 删除团包套餐
     */
    @DeleteMapping("/{id}")
    public Result<String> deletePackage(@PathVariable Long id) {
        try {
            boolean success = groupPackageService.deletePackage(id);
            if (success) {
                return Result.success("删除团包套餐成功");
            } else {
                return Result.error("删除团包套餐失败");
            }
        } catch (Exception e) {
            return Result.error("删除团包套餐失败：" + e.getMessage());
        }
    }
} 