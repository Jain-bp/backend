package com.blackpink.gym.service;

import com.blackpink.gym.dto.*;
import com.blackpink.gym.entity.AccessControlDevice;

import java.util.concurrent.CompletableFuture;

/**
 * MQTT人员管理服务接口
 * 基于MQTT协议的人员管理功能，包括人员注册、更新、删除、查询等
 */
public interface MqttPersonManagementService {
    
    /**
     * 人员注册
     * 
     * @param device 目标设备
     * @param request 人员注册请求
     * @return 注册结果
     */
    CompletableFuture<MqttMessage> addPerson(AccessControlDevice device, MqttPersonRequest.AddPersonRequest request);
    
    /**
     * 人员更新
     * 
     * @param device 目标设备
     * @param request 人员更新请求
     * @return 更新结果
     */
    CompletableFuture<MqttMessage> updatePerson(AccessControlDevice device, MqttPersonRequest.UpdatePersonRequest request);
    
    /**
     * 人员删除
     * 
     * @param device 目标设备
     * @param request 人员删除请求
     * @return 删除结果
     */
    CompletableFuture<MqttMessage> deletePerson(AccessControlDevice device, MqttPersonRequest.DeletePersonRequest request);
    
    /**
     * 人员查询
     * 
     * @param device 目标设备
     * @param request 人员查询请求
     * @return 查询结果
     */
    CompletableFuture<MqttMessage> findPerson(AccessControlDevice device, MqttPersonRequest.FindPersonRequest request);
    
    /**
     * 获取人员详细信息
     * 
     * @param device 目标设备
     * @param request 获取人员详细信息请求
     * @return 人员详细信息
     */
    CompletableFuture<MqttMessage> getPersonInfo(AccessControlDevice device, MqttPersonRequest.GetPersonInfoRequest request);
    
    /**
     * 处理识别记录推送
     * 
     * @param device 源设备
     * @param record 识别记录
     * @return 处理结果
     */
    MqttMessage handleIdentifyRecordPush(AccessControlDevice device, MqttIdentifyRecord.PushIdentifyRecordRequest record);
    
    /**
     * 将会员信息转换为MQTT人员信息
     * 
     * @param memberId 会员ID
     * @param includeImage 是否包含人脸图片
     * @return MQTT人员信息
     */
    MqttPersonRequest.AddPersonRequest convertMemberToMqttPerson(Long memberId, boolean includeImage);
    
    /**
     * 批量同步会员到设备
     * 
     * @param device 目标设备
     * @param memberIds 会员ID列表
     * @return 同步结果
     */
    CompletableFuture<Boolean> batchSyncMembersToDevice(AccessControlDevice device, java.util.List<Long> memberIds);
} 