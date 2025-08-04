package com.blackpink.gym.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.blackpink.gym.common.PageQuery;
import com.blackpink.gym.entity.FitnessPlan;

import java.util.List;

/**
 * 健身计划服务接口
 */
public interface FitnessPlanService extends IService<FitnessPlan> {

    /**
     * 分页查询健身计划
     */
    IPage<FitnessPlan> getPage(PageQuery pageQuery, String planName, String memberName, String planType, String status);

    /**
     * 根据会员ID查询健身计划
     */
    List<FitnessPlan> getByMemberId(Long memberId);

    /**
     * 创建健身计划
     */
    boolean createPlan(FitnessPlan plan);

    /**
     * 更新健身计划
     */
    boolean updatePlan(FitnessPlan plan);

    /**
     * 删除健身计划
     */
    boolean deletePlan(Long id);

    /**
     * 完成健身计划
     */
    boolean completePlan(Long id);

    /**
     * 暂停健身计划
     */
    boolean pausePlan(Long id);

    /**
     * 恢复健身计划
     */
    boolean resumePlan(Long id);
} 