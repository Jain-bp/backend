package com.blackpink.gym.service;

import com.blackpink.gym.entity.MemberAccessDetail;
import com.blackpink.gym.entity.MemberPresenceStatus;

import java.util.Map;

/**
 * 会员进出场服务接口
 */
public interface MemberAccessService {

    /**
     * 处理设备识别回调
     * 
     * @param callbackData 回调数据
     * @return 处理结果
     */
    Map<String, Object> processIdentifyCallback(Map<String, Object> callbackData);

    /**
     * 处理会员进场逻辑
     * 
     * @param memberNo 会员编号
     * @param deviceId 设备ID
     * @param deviceName 设备名称
     * @param identifyType 识别方式
     * @param callbackData 原始回调数据
     * @return 进场记录
     */
    MemberAccessDetail processMemberEntry(String memberNo, Long deviceId, String deviceName, 
                                         String identifyType, Map<String, Object> callbackData);

    /**
     * 处理会员出场逻辑
     * 
     * @param memberNo 会员编号
     * @param deviceId 设备ID
     * @param deviceName 设备名称
     * @param identifyType 识别方式
     * @param callbackData 原始回调数据
     * @return 出场记录
     */
    MemberAccessDetail processMemberExit(String memberNo, Long deviceId, String deviceName, 
                                        String identifyType, Map<String, Object> callbackData);

    /**
     * 判断进出场类型
     * 同一会员同一设备重复识别判定为进场
     * 同一会员不同设备识别判定为出场
     * 
     * @param memberNo 会员编号
     * @param deviceId 设备ID
     * @return 进出场类型：ENTRY 或 EXIT
     */
    MemberAccessDetail.AccessType determineAccessType(String memberNo, Long deviceId);

    /**
     * 获取会员当前状态
     * 
     * @param memberNo 会员编号
     * @return 会员状态
     */
    MemberPresenceStatus getMemberPresenceStatus(String memberNo);

    /**
     * 更新会员状态
     * 
     * @param memberNo 会员编号
     * @param status 新状态
     * @param deviceId 设备ID
     * @param deviceName 设备名称
     */
    void updateMemberPresenceStatus(String memberNo, MemberPresenceStatus.PresenceStatus status, 
                                   Long deviceId, String deviceName);

    /**
     * 异步处理计费逻辑
     * 
     * @param accessDetail 进出场记录
     */
    void processBillingAsync(MemberAccessDetail accessDetail);

    /**
     * 生成会话ID
     * 
     * @param memberNo 会员编号
     * @param deviceId 设备ID
     * @return 会话ID
     */
    String generateSessionId(String memberNo, Long deviceId);
} 