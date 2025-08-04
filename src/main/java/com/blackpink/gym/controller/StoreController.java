package com.blackpink.gym.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.blackpink.gym.common.Result;
import com.blackpink.gym.entity.Store;
import com.blackpink.gym.service.StoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

/**
 * 门店控制器
 */
@RestController
@RequestMapping("/store")
@CrossOrigin(origins = "*")
public class StoreController {
    
    @Autowired
    private StoreService storeService;
    
    /**
     * 分页查询门店列表（管理端）
     */
    @GetMapping("/page")
    public Result<IPage<Store>> getStorePage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String storeName,
            @RequestParam(required = false) Integer status) {
        try {
            IPage<Store> page = storeService.getStorePage(current, size, storeName, status);
            return Result.success(page);
        } catch (Exception e) {
            return Result.error("获取门店列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取所有营业中的门店（小程序端）
     */
    @GetMapping("/active")
    public Result<List<Store>> getActiveStores() {
        try {
            List<Store> stores = storeService.getActiveStores();
            return Result.success(stores);
        } catch (Exception e) {
            return Result.error("获取门店列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取默认门店（小程序端）
     */
    @GetMapping("/default")
    public Result<Store> getDefaultStore() {
        try {
            Store store = storeService.getDefaultStore();
            return Result.success(store);
        } catch (Exception e) {
            return Result.error("获取默认门店失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据门店编码获取门店信息
     */
    @GetMapping("/code/{storeCode}")
    public Result<Store> getStoreByCode(@PathVariable String storeCode) {
        try {
            Store store = storeService.getStoreByCode(storeCode);
            if (store == null) {
                return Result.error("门店不存在");
            }
            return Result.success(store);
        } catch (Exception e) {
            return Result.error("获取门店信息失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取门店详情
     */
    @GetMapping("/{id}")
    public Result<Store> getStoreById(@PathVariable Long id) {
        try {
            Store store = storeService.getById(id);
            if (store == null) {
                return Result.error("门店不存在");
            }
            return Result.success(store);
        } catch (Exception e) {
            return Result.error("获取门店详情失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取门店实时状态（小程序端）
     */
    @GetMapping("/{id}/status")
    public Result<Map<String, Object>> getStoreStatus(@PathVariable Long id) {
        try {
            Store store = storeService.getById(id);
            if (store == null) {
                return Result.error("门店不存在");
            }
            
            // 模拟获取实时在线人数（实际应该从设备或会员签到记录中统计）
            int currentCount = (int) (Math.random() * store.getMaxCapacity());
            
            // 计算状态级别
            String level = "free";
            String text = "空闲";
            
            if (currentCount >= store.getFullThreshold()) {
                level = "full";
                text = "爆满";
            } else if (currentCount >= store.getBusyThreshold()) {
                level = "busy";
                text = "繁忙";
            }
            
            Map<String, Object> status = new HashMap<>();
            status.put("currentCount", currentCount);
            status.put("maxCapacity", store.getMaxCapacity());
            status.put("busyThreshold", store.getBusyThreshold());
            status.put("fullThreshold", store.getFullThreshold());
            status.put("level", level);
            status.put("text", text);
            
            return Result.success(status);
        } catch (Exception e) {
            return Result.error("获取门店状态失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取门店在线会员列表（小程序端）
     */
    @GetMapping("/{id}/online-members")
    public Result<List<Map<String, Object>>> getOnlineMembers(@PathVariable Long id) {
        try {
            Store store = storeService.getById(id);
            if (store == null) {
                return Result.error("门店不存在");
            }
            
            // 模拟在线会员数据（实际应该从会员签到记录中查询）
            List<Map<String, Object>> onlineMembers = new ArrayList<>();
            
            // 模拟数据
            String[] names = {"张三", "李四", "王五", "赵六", "钱七", "孙八"};
            String[] cardNos = {"12345678", "87654321", "11223344", "44332211", "55667788", "99887766"};
            String[] durations = {"1小时23分", "45分钟", "2小时15分", "30分钟", "1小时50分", "25分钟"};
            
            int memberCount = Math.min(6, (int) (Math.random() * 6) + 1);
            for (int i = 0; i < memberCount; i++) {
                Map<String, Object> member = new HashMap<>();
                member.put("id", i + 1);
                member.put("name", names[i]);
                member.put("cardNo", cardNos[i]);
                member.put("avatar", "/images/default-avatar.png");
                member.put("duration", durations[i]);
                onlineMembers.add(member);
            }
            
            return Result.success(onlineMembers);
        } catch (Exception e) {
            return Result.error("获取在线会员失败: " + e.getMessage());
        }
    }
    
    /**
     * 创建门店
     */
    @PostMapping
    public Result<String> createStore(@RequestBody Store store) {
        try {
            // 设置默认阈值
            if (store.getMaxCapacity() == null) {
                store.setMaxCapacity(50);
            }
            if (store.getBusyThreshold() == null) {
                store.setBusyThreshold(30);
            }
            if (store.getFullThreshold() == null) {
                store.setFullThreshold(45);
            }
            
            boolean success = storeService.createStore(store);
            if (success) {
                return Result.success("门店创建成功");
            } else {
                return Result.error("门店创建失败");
            }
        } catch (Exception e) {
            return Result.error("门店创建失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新门店
     */
    @PutMapping("/{id}")
    public Result<String> updateStore(@PathVariable Long id, @RequestBody Store store) {
        try {
            store.setId(id);
            boolean success = storeService.updateStore(store);
            if (success) {
                return Result.success("门店更新成功");
            } else {
                return Result.error("门店更新失败");
            }
        } catch (Exception e) {
            return Result.error("门店更新失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新门店饱和度设置
     */
    @PutMapping("/{id}/saturation")
    public Result<String> updateStoreSaturation(
            @PathVariable Long id,
            @RequestParam Integer maxCapacity,
            @RequestParam Integer busyThreshold,
            @RequestParam Integer fullThreshold) {
        try {
            Store store = storeService.getById(id);
            if (store == null) {
                return Result.error("门店不存在");
            }
            
            // 验证阈值合理性
            if (busyThreshold >= fullThreshold || fullThreshold > maxCapacity) {
                return Result.error("阈值设置不合理，请确保：繁忙阈值 < 爆满阈值 <= 最大容量");
            }
            
            store.setMaxCapacity(maxCapacity);
            store.setBusyThreshold(busyThreshold);
            store.setFullThreshold(fullThreshold);
            
            boolean success = storeService.updateStore(store);
            if (success) {
                return Result.success("饱和度设置更新成功");
            } else {
                return Result.error("饱和度设置更新失败");
            }
        } catch (Exception e) {
            return Result.error("饱和度设置更新失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除门店
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteStore(@PathVariable Long id) {
        try {
            boolean success = storeService.deleteStore(id);
            if (success) {
                return Result.success("门店删除成功");
            } else {
                return Result.error("门店删除失败");
            }
        } catch (Exception e) {
            return Result.error("门店删除失败: " + e.getMessage());
        }
    }
    
    /**
     * 设置默认门店
     */
    @PutMapping("/{id}/default")
    public Result<String> setDefaultStore(@PathVariable Long id) {
        try {
            boolean success = storeService.setDefaultStore(id);
            if (success) {
                return Result.success("设置默认门店成功");
            } else {
                return Result.error("设置默认门店失败");
            }
        } catch (Exception e) {
            return Result.error("设置默认门店失败: " + e.getMessage());
        }
    }
} 