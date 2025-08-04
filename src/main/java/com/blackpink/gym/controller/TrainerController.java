package com.blackpink.gym.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.blackpink.gym.common.Result;
import com.blackpink.gym.entity.Trainer;
import com.blackpink.gym.entity.TrainerPackage;
import com.blackpink.gym.service.TrainerService;
import com.blackpink.gym.service.TrainerPackageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 私教控制器
 */
@RestController
@RequestMapping("/trainer")
@CrossOrigin(origins = "*")
public class TrainerController {
    
    @Autowired
    private TrainerService trainerService;
    
    @Autowired
    private TrainerPackageService trainerPackageService;
    
    /**
     * 分页查询私教列表（管理端）
     */
    @GetMapping("/page")
    public Result<IPage<Trainer>> getTrainerPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long storeId,
            @RequestParam(required = false) Integer status) {
        try {
            IPage<Trainer> page = trainerService.getTrainerPage(current, size, name, storeId, status);
            return Result.success(page);
        } catch (Exception e) {
            return Result.error("获取私教列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取所有在职私教（小程序端）
     */
    @GetMapping("/active")
    public Result<List<Trainer>> getActiveTrainers() {
        try {
            List<Trainer> trainers = trainerService.getActiveTrainers();
            return Result.success(trainers);
        } catch (Exception e) {
            return Result.error("获取私教列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据门店ID获取私教列表（小程序端）
     */
    @GetMapping("/store/{storeId}")
    public Result<List<Trainer>> getTrainersByStore(@PathVariable Long storeId) {
        try {
            List<Trainer> trainers = trainerService.getTrainersByStoreId(storeId);
            return Result.success(trainers);
        } catch (Exception e) {
            return Result.error("获取私教列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取私教详情
     */
    @GetMapping("/{id}")
    public Result<Trainer> getTrainerById(@PathVariable Long id) {
        try {
            Trainer trainer = trainerService.getById(id);
            if (trainer == null) {
                return Result.error("私教不存在");
            }
            return Result.success(trainer);
        } catch (Exception e) {
            return Result.error("获取私教详情失败: " + e.getMessage());
        }
    }
    
    /**
     * 创建私教
     */
    @PostMapping
    public Result<String> createTrainer(@RequestBody Trainer trainer) {
        try {
            boolean success = trainerService.createTrainer(trainer);
            if (success) {
                return Result.success("私教创建成功");
            } else {
                return Result.error("私教创建失败");
            }
        } catch (Exception e) {
            return Result.error("私教创建失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新私教
     */
    @PutMapping("/{id}")
    public Result<String> updateTrainer(@PathVariable Long id, @RequestBody Trainer trainer) {
        try {
            trainer.setId(id);
            boolean success = trainerService.updateTrainer(trainer);
            if (success) {
                return Result.success("私教更新成功");
            } else {
                return Result.error("私教更新失败");
            }
        } catch (Exception e) {
            return Result.error("私教更新失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除私教
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteTrainer(@PathVariable Long id) {
        try {
            boolean success = trainerService.deleteTrainer(id);
            if (success) {
                return Result.success("私教删除成功");
            } else {
                return Result.error("私教删除失败");
            }
        } catch (Exception e) {
            return Result.error("私教删除失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取私教套餐列表（小程序端）
     */
    @GetMapping("/packages")
    public Result<List<TrainerPackage>> getTrainerPackages() {
        try {
            List<TrainerPackage> packages = trainerPackageService.getPackagesByType("TRAINER_COURSE");
            return Result.success(packages);
        } catch (Exception e) {
            return Result.error("获取私教套餐失败: " + e.getMessage());
        }
    }
    
    /**
     * 分页查询私教套餐列表（管理端）
     */
    @GetMapping("/packages/page")
    public Result<IPage<TrainerPackage>> getPackagePage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String packageName,
            @RequestParam(required = false) String packageType,
            @RequestParam(required = false) Integer status) {
        try {
            IPage<TrainerPackage> page = trainerPackageService.getPackagePage(current, size, packageName, packageType, status);
            return Result.success(page);
        } catch (Exception e) {
            return Result.error("获取私教套餐列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 创建私教套餐
     */
    @PostMapping("/packages")
    public Result<String> createPackage(@RequestBody TrainerPackage trainerPackage) {
        try {
            boolean success = trainerPackageService.createPackage(trainerPackage);
            if (success) {
                return Result.success("私教套餐创建成功");
            } else {
                return Result.error("私教套餐创建失败");
            }
        } catch (Exception e) {
            return Result.error("私教套餐创建失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新私教套餐
     */
    @PutMapping("/packages/{id}")
    public Result<String> updatePackage(@PathVariable Long id, @RequestBody TrainerPackage trainerPackage) {
        try {
            trainerPackage.setId(id);
            boolean success = trainerPackageService.updatePackage(trainerPackage);
            if (success) {
                return Result.success("私教套餐更新成功");
            } else {
                return Result.error("私教套餐更新失败");
            }
        } catch (Exception e) {
            return Result.error("私教套餐更新失败: " + e.getMessage());
        }
    }
} 