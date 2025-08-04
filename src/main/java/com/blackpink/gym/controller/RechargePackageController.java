package com.blackpink.gym.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.blackpink.gym.common.Result;
import com.blackpink.gym.entity.Package;
import com.blackpink.gym.service.PackageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 充值套餐控制器（兼容旧版API）
 * 将请求转发到新的统一套餐管理系统
 */
@RestController
@RequestMapping("/recharge-package")
@CrossOrigin(origins = "*")
public class RechargePackageController {
    
    @Autowired
    private PackageService packageService;
    
    /**
     * 分页查询充值套餐
     */
    @GetMapping("/page")
    public Result<IPage<Package>> getPackagePage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String platform,
            @RequestParam(required = false) Integer status) {
        try {
            // 转发到新的统一套餐管理API
            IPage<Package> page = packageService.getPackagePage(current, size, name, type, null, status);
            return Result.success(page);
        } catch (Exception e) {
            return Result.error("查询充值套餐失败：" + e.getMessage());
        }
    }
    
    /**
     * 根据ID获取套餐详情
     */
    @GetMapping("/{id}")
    public Result<Package> getPackageById(@PathVariable Long id) {
        try {
            Package packageInfo = packageService.getById(id);
            if (packageInfo != null) {
                return Result.success(packageInfo);
            }
            return Result.error("套餐不存在");
        } catch (Exception e) {
            return Result.error("获取套餐详情失败：" + e.getMessage());
        }
    }
    
    /**
     * 创建充值套餐
     */
    @PostMapping
    public Result<String> createPackage(@RequestBody Package packageInfo) {
        try {
            // 确保是余额充值类型
            if (packageInfo.getPackageType() == null) {
                packageInfo.setPackageType("BALANCE");
            }
            boolean success = packageService.createPackage(packageInfo);
            if (success) {
                return Result.success("创建成功");
            }
            return Result.error("创建失败");
        } catch (Exception e) {
            return Result.error("创建充值套餐失败：" + e.getMessage());
        }
    }
    
    /**
     * 更新充值套餐
     */
    @PutMapping("/{id}")
    public Result<String> updatePackage(@PathVariable Long id, @RequestBody Package packageInfo) {
        try {
            packageInfo.setId(id);
            boolean success = packageService.updatePackage(packageInfo);
            if (success) {
                return Result.success("更新成功");
            }
            return Result.error("更新失败");
        } catch (Exception e) {
            return Result.error("更新充值套餐失败：" + e.getMessage());
        }
    }
    
    /**
     * 删除充值套餐
     */
    @DeleteMapping("/{id}")
    public Result<String> deletePackage(@PathVariable Long id) {
        try {
            boolean success = packageService.deletePackage(id);
            if (success) {
                return Result.success("删除成功");
            }
            return Result.error("删除失败");
        } catch (Exception e) {
            return Result.error("删除充值套餐失败：" + e.getMessage());
        }
    }
    
    /**
     * 启用/禁用套餐
     */
    @PutMapping("/{id}/status")
    public Result<String> togglePackageStatus(@PathVariable Long id, @RequestParam Integer status) {
        try {
            Package packageInfo = packageService.getById(id);
            if (packageInfo != null) {
                packageInfo.setStatus(status);
                boolean success = packageService.updatePackage(packageInfo);
                if (success) {
                    return Result.success("状态更新成功");
                }
            }
            return Result.error("状态更新失败");
        } catch (Exception e) {
            return Result.error("更新套餐状态失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取小程序端套餐列表
     */
    @GetMapping("/miniprogram")
    public Result<List<Package>> getMiniprogramPackages(@RequestParam(required = false) String type) {
        try {
            List<Package> packages;
            if (type != null && !type.trim().isEmpty()) {
                packages = packageService.getPackagesByType(type);
            } else {
                // 默认返回余额充值套餐
                packages = packageService.getPackagesByType("BALANCE");
            }
            return Result.success(packages);
        } catch (Exception e) {
            return Result.error("获取小程序套餐失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取推荐套餐
     */
    @GetMapping("/recommended")
    public Result<List<Package>> getRecommendedPackages(@RequestParam(defaultValue = "MINIPROGRAM") String platform) {
        try {
            List<Package> packages = packageService.getRecommendedPackages();
            return Result.success(packages);
        } catch (Exception e) {
            return Result.error("获取推荐套餐失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取热门套餐
     */
    @GetMapping("/popular")
    public Result<List<Package>> getPopularPackages(@RequestParam(defaultValue = "MINIPROGRAM") String platform) {
        try {
            // 返回推荐套餐作为热门套餐
            List<Package> packages = packageService.getRecommendedPackages();
            return Result.success(packages);
        } catch (Exception e) {
            return Result.error("获取热门套餐失败：" + e.getMessage());
        }
    }
    
    /**
     * 验证套餐有效性
     */
    @GetMapping("/{id}/validate")
    public Result<Boolean> validatePackage(@PathVariable Long id) {
        try {
            Package packageInfo = packageService.getById(id);
            boolean isValid = packageInfo != null && packageInfo.getStatus() == 1;
            return Result.success(isValid);
        } catch (Exception e) {
            return Result.error("验证套餐失败：" + e.getMessage());
        }
    }
} 