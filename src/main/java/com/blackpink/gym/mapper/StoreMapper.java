package com.blackpink.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blackpink.gym.entity.Store;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 门店Mapper接口
 */
@Mapper
public interface StoreMapper extends BaseMapper<Store> {
    
    /**
     * 获取所有营业中的门店
     */
    @Select("SELECT * FROM stores WHERE status = 1 ORDER BY sort_order ASC, create_time ASC")
    List<Store> selectActiveStores();
    
    /**
     * 获取默认门店
     */
    @Select("SELECT * FROM stores WHERE is_default = 1 AND status = 1 LIMIT 1")
    Store selectDefaultStore();
    
    /**
     * 根据门店编码查询门店
     */
    @Select("SELECT * FROM stores WHERE store_code = #{storeCode} AND status = 1")
    Store selectByStoreCode(String storeCode);
} 