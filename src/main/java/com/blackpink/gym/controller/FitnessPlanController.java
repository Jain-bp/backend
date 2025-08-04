package com.blackpink.gym.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.blackpink.gym.common.PageQuery;
import com.blackpink.gym.common.Result;
import com.blackpink.gym.entity.FitnessPlan;
import com.blackpink.gym.service.FitnessPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 健身计划控制器
 */
@RestController
@RequestMapping("/fitness-plan")
@CrossOrigin(origins = "*")
public class FitnessPlanController {

    @Autowired
    private FitnessPlanService fitnessPlanService;

    /**
     * 分页查询健身计划
     */
    @GetMapping("/page")
    public Result<IPage<FitnessPlan>> getPage(
            PageQuery pageQuery,
            @RequestParam(required = false) String planName,
            @RequestParam(required = false) String memberName,
            @RequestParam(required = false) String planType,
            @RequestParam(required = false) String status) {
        try {
            IPage<FitnessPlan> page = fitnessPlanService.getPage(pageQuery, planName, memberName, planType, status);
            return Result.success("查询成功", page);
        } catch (Exception e) {
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 根据ID查询健身计划
     */
    @GetMapping("/{id}")
    public Result<FitnessPlan> getById(@PathVariable Long id) {
        try {
            FitnessPlan plan = fitnessPlanService.getById(id);
            if (plan != null) {
                return Result.success("查询成功", plan);
            } else {
                return Result.error("健身计划不存在");
            }
        } catch (Exception e) {
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 根据会员ID查询健身计划
     */
    @GetMapping("/member/{memberId}")
    public Result<List<FitnessPlan>> getByMemberId(@PathVariable Long memberId) {
        try {
            List<FitnessPlan> plans = fitnessPlanService.getByMemberId(memberId);
            return Result.success("查询成功", plans);
        } catch (Exception e) {
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 创建健身计划
     */
    @PostMapping
    public Result<String> create(@RequestBody FitnessPlan plan) {
        try {
            if (fitnessPlanService.createPlan(plan)) {
                return Result.success("创建成功");
            } else {
                return Result.error("创建失败");
            }
        } catch (Exception e) {
            return Result.error("创建失败: " + e.getMessage());
        }
    }

    /**
     * 更新健身计划
     */
    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @RequestBody FitnessPlan plan) {
        try {
            plan.setId(id);
            if (fitnessPlanService.updatePlan(plan)) {
                return Result.success("更新成功");
            } else {
                return Result.error("更新失败");
            }
        } catch (Exception e) {
            return Result.error("更新失败: " + e.getMessage());
        }
    }

    /**
     * 删除健身计划
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        try {
            if (fitnessPlanService.deletePlan(id)) {
                return Result.success("删除成功");
            } else {
                return Result.error("删除失败");
            }
        } catch (Exception e) {
            return Result.error("删除失败: " + e.getMessage());
        }
    }

    /**
     * 完成健身计划
     */
    @PutMapping("/{id}/complete")
    public Result<String> complete(@PathVariable Long id) {
        try {
            if (fitnessPlanService.completePlan(id)) {
                return Result.success("计划已完成");
            } else {
                return Result.error("操作失败");
            }
        } catch (Exception e) {
            return Result.error("操作失败: " + e.getMessage());
        }
    }

    /**
     * 暂停健身计划
     */
    @PutMapping("/{id}/pause")
    public Result<String> pause(@PathVariable Long id) {
        try {
            if (fitnessPlanService.pausePlan(id)) {
                return Result.success("计划已暂停");
            } else {
                return Result.error("操作失败");
            }
        } catch (Exception e) {
            return Result.error("操作失败: " + e.getMessage());
        }
    }

    /**
     * 恢复健身计划
     */
    @PutMapping("/{id}/resume")
    public Result<String> resume(@PathVariable Long id) {
        try {
            if (fitnessPlanService.resumePlan(id)) {
                return Result.success("计划已恢复");
            } else {
                return Result.error("操作失败");
            }
        } catch (Exception e) {
            return Result.error("操作失败: " + e.getMessage());
        }
    }
} 