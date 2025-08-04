package com.blackpink.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.blackpink.gym.common.PageQuery;
import com.blackpink.gym.entity.FitnessPlan;
import com.blackpink.gym.mapper.FitnessPlanMapper;
import com.blackpink.gym.service.FitnessPlanService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 健身计划服务实现类
 */
@Service
public class FitnessPlanServiceImpl extends ServiceImpl<FitnessPlanMapper, FitnessPlan> implements FitnessPlanService {

    @Override
    public IPage<FitnessPlan> getPage(PageQuery pageQuery, String planName, String memberName, String planType, String status) {
        Page<FitnessPlan> page = new Page<>(pageQuery.getCurrent(), pageQuery.getSize());
        return baseMapper.selectPageWithMember(page, planName, memberName, planType, status);
    }

    @Override
    public List<FitnessPlan> getByMemberId(Long memberId) {
        return baseMapper.selectByMemberId(memberId);
    }

    @Override
    public boolean createPlan(FitnessPlan plan) {
        plan.setCreateTime(LocalDateTime.now());
        plan.setUpdateTime(LocalDateTime.now());
        return save(plan);
    }

    @Override
    public boolean updatePlan(FitnessPlan plan) {
        plan.setUpdateTime(LocalDateTime.now());
        return updateById(plan);
    }

    @Override
    public boolean deletePlan(Long id) {
        return removeById(id);
    }

    @Override
    public boolean completePlan(Long id) {
        FitnessPlan plan = getById(id);
        if (plan != null) {
            plan.setStatus("COMPLETED");
            plan.setUpdateTime(LocalDateTime.now());
            return updateById(plan);
        }
        return false;
    }

    @Override
    public boolean pausePlan(Long id) {
        FitnessPlan plan = getById(id);
        if (plan != null) {
            plan.setStatus("PAUSED");
            plan.setUpdateTime(LocalDateTime.now());
            return updateById(plan);
        }
        return false;
    }

    @Override
    public boolean resumePlan(Long id) {
        FitnessPlan plan = getById(id);
        if (plan != null) {
            plan.setStatus("ACTIVE");
            plan.setUpdateTime(LocalDateTime.now());
            return updateById(plan);
        }
        return false;
    }
} 