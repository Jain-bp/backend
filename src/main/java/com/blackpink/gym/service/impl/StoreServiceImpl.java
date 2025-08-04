package com.blackpink.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.blackpink.gym.entity.Store;
import com.blackpink.gym.mapper.StoreMapper;
import com.blackpink.gym.service.StoreService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 门店服务实现类
 */
@Service
public class StoreServiceImpl extends ServiceImpl<StoreMapper, Store> implements StoreService {
    
    @Override
    public IPage<Store> getStorePage(Integer current, Integer size, String storeName, Integer status) {
        Page<Store> page = new Page<>(current, size);
        QueryWrapper<Store> queryWrapper = new QueryWrapper<>();
        
        if (StringUtils.hasText(storeName)) {
            queryWrapper.like("store_name", storeName);
        }
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        
        queryWrapper.orderByAsc("sort_order", "create_time");
        
        return this.page(page, queryWrapper);
    }
    
    @Override
    public List<Store> getActiveStores() {
        return baseMapper.selectActiveStores();
    }
    
    @Override
    public Store getDefaultStore() {
        return baseMapper.selectDefaultStore();
    }
    
    @Override
    public Store getStoreByCode(String storeCode) {
        return baseMapper.selectByStoreCode(storeCode);
    }
    
    @Override
    @Transactional
    public boolean createStore(Store store) {
        store.setCreateTime(LocalDateTime.now());
        store.setUpdateTime(LocalDateTime.now());
        
        // 如果设置为默认门店，需要取消其他门店的默认状态
        if (store.getIsDefault() != null && store.getIsDefault() == 1) {
            this.clearDefaultStore();
        }
        
        return this.save(store);
    }
    
    @Override
    @Transactional
    public boolean updateStore(Store store) {
        store.setUpdateTime(LocalDateTime.now());
        
        // 如果设置为默认门店，需要取消其他门店的默认状态
        if (store.getIsDefault() != null && store.getIsDefault() == 1) {
            this.clearDefaultStore();
        }
        
        return this.updateById(store);
    }
    
    @Override
    public boolean deleteStore(Long id) {
        // 检查是否为默认门店
        Store store = this.getById(id);
        if (store != null && store.getIsDefault() == 1) {
            throw new RuntimeException("默认门店不能删除");
        }
        
        return this.removeById(id);
    }
    
    @Override
    @Transactional
    public boolean setDefaultStore(Long id) {
        // 先取消所有门店的默认状态
        this.clearDefaultStore();
        
        // 设置指定门店为默认
        UpdateWrapper<Store> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", id);
        updateWrapper.set("is_default", 1);
        updateWrapper.set("update_time", LocalDateTime.now());
        
        return this.update(updateWrapper);
    }
    
    /**
     * 清除所有门店的默认状态
     */
    private void clearDefaultStore() {
        UpdateWrapper<Store> updateWrapper = new UpdateWrapper<>();
        updateWrapper.set("is_default", 0);
        updateWrapper.set("update_time", LocalDateTime.now());
        this.update(updateWrapper);
    }
} 