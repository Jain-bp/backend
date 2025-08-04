package com.blackpink.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.blackpink.gym.entity.Trainer;
import com.blackpink.gym.mapper.TrainerMapper;
import com.blackpink.gym.service.TrainerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 私教服务实现类
 */
@Service
public class TrainerServiceImpl extends ServiceImpl<TrainerMapper, Trainer> implements TrainerService {

    @Override
    public IPage<Trainer> getTrainerPage(Integer current, Integer size, String name, Long storeId, Integer status) {
        Page<Trainer> page = new Page<>(current, size);
        QueryWrapper<Trainer> wrapper = new QueryWrapper<>();
        
        if (name != null && !name.trim().isEmpty()) {
            wrapper.like("name", name);
        }
        if (storeId != null) {
            wrapper.eq("store_id", storeId);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }
        
        wrapper.orderByDesc("create_time");
        
        return this.page(page, wrapper);
    }

    @Override
    public List<Trainer> getTrainersByStoreId(Long storeId) {
        QueryWrapper<Trainer> wrapper = new QueryWrapper<>();
        wrapper.eq("store_id", storeId)
               .eq("status", 1)
               .orderBy(true, true, "name");
        
        return this.list(wrapper);
    }

    @Override
    public List<Trainer> getActiveTrainers() {
        QueryWrapper<Trainer> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1)
               .orderBy(true, true, "name");
        
        return this.list(wrapper);
    }

    @Override
    @Transactional
    public boolean createTrainer(Trainer trainer) {
        trainer.setCreateTime(LocalDateTime.now());
        trainer.setUpdateTime(LocalDateTime.now());
        if (trainer.getStatus() == null) {
            trainer.setStatus(1);
        }
        return this.save(trainer);
    }

    @Override
    @Transactional
    public boolean updateTrainer(Trainer trainer) {
        trainer.setUpdateTime(LocalDateTime.now());
        return this.updateById(trainer);
    }

    @Override
    @Transactional
    public boolean deleteTrainer(Long id) {
        return this.removeById(id);
    }
} 