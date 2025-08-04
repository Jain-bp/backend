package com.blackpink.gym.controller;

import com.blackpink.gym.common.Result;
import com.blackpink.gym.dto.*;
import com.blackpink.gym.entity.AccessControlDevice;
import com.blackpink.gym.service.MqttPersonManagementService;
import com.blackpink.gym.service.AccessControlDeviceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * MQTT人员管理控制器
 * 提供基于MQTT协议的人员管理REST API接口
 */
@Slf4j
@RestController
@RequestMapping("/mqtt/person")
@RequiredArgsConstructor
public class MqttPersonManagementController {
    
    private final MqttPersonManagementService mqttPersonManagementService;
    private final AccessControlDeviceService accessControlDeviceService;
    
    /**
     * 人员注册
     * 
     * @param deviceId 设备ID
     * @param request 人员注册请求
     * @return 注册结果
     */
    @PostMapping("/{deviceId}/add")
    public Result<Object> addPerson(@PathVariable Long deviceId, 
                                   @RequestBody MqttPersonRequest.AddPersonRequest request) {
        try {
            AccessControlDevice device = accessControlDeviceService.getById(deviceId);
            if (device == null) {
                return Result.error("设备不存在");
            }
            
            CompletableFuture<MqttMessage> future = mqttPersonManagementService.addPerson(device, request);
            MqttMessage response = future.get(); // 同步等待结果
            
            if (response.getCode() == 0) {
                return Result.success(response.getData());
            } else {
                return Result.error(response.getMessage());
            }
            
        } catch (Exception e) {
            log.error("人员注册失败", e);
            return Result.error("人员注册失败: " + e.getMessage());
        }
    }
    
    /**
     * 人员更新
     * 
     * @param deviceId 设备ID
     * @param request 人员更新请求
     * @return 更新结果
     */
    @PutMapping("/{deviceId}/update")
    public Result<Object> updatePerson(@PathVariable Long deviceId,
                                      @RequestBody MqttPersonRequest.UpdatePersonRequest request) {
        try {
            AccessControlDevice device = accessControlDeviceService.getById(deviceId);
            if (device == null) {
                return Result.error("设备不存在");
            }
            
            CompletableFuture<MqttMessage> future = mqttPersonManagementService.updatePerson(device, request);
            MqttMessage response = future.get();
            
            if (response.getCode() == 0) {
                return Result.success(response.getData());
            } else {
                return Result.error(response.getMessage());
            }
            
        } catch (Exception e) {
            log.error("人员更新失败", e);
            return Result.error("人员更新失败: " + e.getMessage());
        }
    }
    
    /**
     * 人员删除
     * 
     * @param deviceId 设备ID
     * @param request 人员删除请求
     * @return 删除结果
     */
    @DeleteMapping("/{deviceId}/delete")
    public Result<Object> deletePerson(@PathVariable Long deviceId,
                                      @RequestBody MqttPersonRequest.DeletePersonRequest request) {
        try {
            AccessControlDevice device = accessControlDeviceService.getById(deviceId);
            if (device == null) {
                return Result.error("设备不存在");
            }
            
            CompletableFuture<MqttMessage> future = mqttPersonManagementService.deletePerson(device, request);
            MqttMessage response = future.get();
            
            if (response.getCode() == 0) {
                return Result.success(response.getData());
            } else {
                return Result.error(response.getMessage());
            }
            
        } catch (Exception e) {
            log.error("人员删除失败", e);
            return Result.error("人员删除失败: " + e.getMessage());
        }
    }
    
    /**
     * 人员查询
     * 
     * @param deviceId 设备ID
     * @param request 人员查询请求
     * @return 查询结果
     */
    @PostMapping("/{deviceId}/find")
    public Result<Object> findPerson(@PathVariable Long deviceId,
                                    @RequestBody MqttPersonRequest.FindPersonRequest request) {
        try {
            AccessControlDevice device = accessControlDeviceService.getById(deviceId);
            if (device == null) {
                return Result.error("设备不存在");
            }
            
            CompletableFuture<MqttMessage> future = mqttPersonManagementService.findPerson(device, request);
            MqttMessage response = future.get();
            
            if (response.getCode() == 0) {
                return Result.success(response.getData());
            } else {
                return Result.error(response.getMessage());
            }
            
        } catch (Exception e) {
            log.error("人员查询失败", e);
            return Result.error("人员查询失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取人员详细信息
     * 
     * @param deviceId 设备ID
     * @param personId 人员ID
     * @return 人员详细信息
     */
    @GetMapping("/{deviceId}/info/{personId}")
    public Result<Object> getPersonInfo(@PathVariable Long deviceId, @PathVariable String personId) {
        try {
            AccessControlDevice device = accessControlDeviceService.getById(deviceId);
            if (device == null) {
                return Result.error("设备不存在");
            }
            
            MqttPersonRequest.GetPersonInfoRequest request = new MqttPersonRequest.GetPersonInfoRequest();
            request.setPersonId(personId);
            
            CompletableFuture<MqttMessage> future = mqttPersonManagementService.getPersonInfo(device, request);
            MqttMessage response = future.get();
            
            if (response.getCode() == 0) {
                return Result.success(response.getData());
            } else {
                return Result.error(response.getMessage());
            }
            
        } catch (Exception e) {
            log.error("获取人员详细信息失败", e);
            return Result.error("获取人员详细信息失败: " + e.getMessage());
        }
    }
    
    /**
     * 将会员同步到设备（基于MQTT协议）
     * 
     * @param deviceId 设备ID
     * @param memberId 会员ID
     * @return 同步结果
     */
    @PostMapping("/{deviceId}/sync-member/{memberId}")
    public Result<String> syncMemberToDevice(@PathVariable Long deviceId, @PathVariable Long memberId) {
        try {
            AccessControlDevice device = accessControlDeviceService.getById(deviceId);
            if (device == null) {
                return Result.error("设备不存在");
            }
            
            // 转换会员信息为MQTT人员信息
            MqttPersonRequest.AddPersonRequest personRequest = 
                mqttPersonManagementService.convertMemberToMqttPerson(memberId, true);
            
            // 发送到设备
            CompletableFuture<MqttMessage> future = mqttPersonManagementService.addPerson(device, personRequest);
            MqttMessage response = future.get();
            
            if (response.getCode() == 0) {
                return Result.success("会员同步成功");
            } else {
                return Result.error("会员同步失败: " + response.getMessage());
            }
            
        } catch (Exception e) {
            log.error("会员同步失败", e);
            return Result.error("会员同步失败: " + e.getMessage());
        }
    }
    
    /**
     * 批量同步会员到设备
     * 
     * @param deviceId 设备ID
     * @param memberIds 会员ID列表
     * @return 同步结果
     */
    @PostMapping("/{deviceId}/batch-sync")
    public Result<String> batchSyncMembersToDevice(@PathVariable Long deviceId, 
                                                  @RequestBody List<Long> memberIds) {
        try {
            AccessControlDevice device = accessControlDeviceService.getById(deviceId);
            if (device == null) {
                return Result.error("设备不存在");
            }
            
            CompletableFuture<Boolean> future = 
                mqttPersonManagementService.batchSyncMembersToDevice(device, memberIds);
            Boolean success = future.get();
            
            if (success) {
                return Result.success("批量同步完成");
            } else {
                return Result.error("批量同步失败");
            }
            
        } catch (Exception e) {
            log.error("批量同步失败", e);
            return Result.error("批量同步失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除设备中的会员信息
     * 
     * @param deviceId 设备ID
     * @param memberNumber 会员编号
     * @return 删除结果
     */
    @DeleteMapping("/{deviceId}/remove-member/{memberNumber}")
    public Result<String> removeMemberFromDevice(@PathVariable Long deviceId, 
                                               @PathVariable String memberNumber) {
        try {
            AccessControlDevice device = accessControlDeviceService.getById(deviceId);
            if (device == null) {
                return Result.error("设备不存在");
            }
            
            MqttPersonRequest.DeletePersonRequest request = new MqttPersonRequest.DeletePersonRequest();
            request.setPersonId(List.of(memberNumber));
            
            CompletableFuture<MqttMessage> future = mqttPersonManagementService.deletePerson(device, request);
            MqttMessage response = future.get();
            
            if (response.getCode() == 0) {
                return Result.success("会员删除成功");
            } else {
                return Result.error("会员删除失败: " + response.getMessage());
            }
            
        } catch (Exception e) {
            log.error("会员删除失败", e);
            return Result.error("会员删除失败: " + e.getMessage());
        }
    }
} 