package com.blackpink.gym.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.blackpink.gym.entity.Store;

import java.util.List;

/**
 * 门店服务接口
 */
public interface StoreService extends IService<Store> {
    
    /**
     * 分页查询门店列表
     */
    IPage<Store> getStorePage(Integer current, Integer size, String storeName, Integer status);
    
    /**
     * 获取所有营业中的门店
     */
    List<Store> getActiveStores();
    
    /**
     * 获取默认门店
     */
    Store getDefaultStore();
    
    /**
     * 根据门店编码获取门店
     */
    Store getStoreByCode(String storeCode);
    
    /**
     * 创建门店
     */
    boolean createStore(Store store);
    
    /**
     * 更新门店
     */
    boolean updateStore(Store store);
    
    /**
     * 删除门店
     */
    boolean deleteStore(Long id);
    
    /**
     * 设置默认门店
     */
    boolean setDefaultStore(Long id);
} 