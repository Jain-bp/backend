package com.blackpink.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blackpink.gym.entity.Trainer;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 私教Mapper接口
 */
@Mapper
public interface TrainerMapper extends BaseMapper<Trainer> {
    
    /**
     * 根据门店ID获取在职私教列表
     */
    @Select("SELECT * FROM trainers WHERE store_id = #{storeId} AND status = 1 ORDER BY create_time ASC")
    List<Trainer> selectByStoreId(Long storeId);
    
    /**
     * 获取所有在职私教
     */
    @Select("SELECT * FROM trainers WHERE status = 1 ORDER BY store_id, create_time ASC")
    List<Trainer> selectActiveTrainers();
} 