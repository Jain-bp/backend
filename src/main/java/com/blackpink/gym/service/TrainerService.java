package com.blackpink.gym.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.blackpink.gym.entity.Trainer;

import java.util.List;

/**
 * 私教服务接口
 */
public interface TrainerService extends IService<Trainer> {
    
    /**
     * 分页查询私教列表
     */
    IPage<Trainer> getTrainerPage(Integer current, Integer size, String name, Long storeId, Integer status);
    
    /**
     * 根据门店ID获取在职私教列表
     */
    List<Trainer> getTrainersByStoreId(Long storeId);
    
    /**
     * 获取所有在职私教
     */
    List<Trainer> getActiveTrainers();
    
    /**
     * 创建私教
     */
    boolean createTrainer(Trainer trainer);
    
    /**
     * 更新私教信息
     */
    boolean updateTrainer(Trainer trainer);
    
    /**
     * 删除私教
     */
    boolean deleteTrainer(Long id);
} 