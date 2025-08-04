package com.blackpink.gym.service;

import com.blackpink.gym.entity.AccessControlDevice;
import com.blackpink.gym.dto.DevicePersonRequest;
import com.blackpink.gym.dto.DevicePersonResponse;
import com.blackpink.gym.dto.DevicePersonDeleteRequest;
import com.blackpink.gym.dto.DevicePasswordRequest;
import com.blackpink.gym.common.Result;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
 * 闸机设备管理服务接口
 */
public interface AccessControlDeviceService extends IService<AccessControlDevice> {
    
    /**
     * 获取设备列表（支持搜索）
     * @param deviceName 设备名称（可选）
     * @param deviceIp 设备IP（可选）
     * @param status 设备状态（可选）
     * @return 设备列表
     */
    List<AccessControlDevice> getDeviceList(String deviceName, String deviceIp, Integer status);
    
    /**
     * 向指定设备注册人员
     * @param deviceId 设备ID
     * @param request 人员注册请求
     * @return 注册结果
     */
    DevicePersonResponse registerPersonToDevice(Long deviceId, DevicePersonRequest request);
    
    /**
     * 从指定设备删除人员
     * @param deviceId 设备ID
     * @param request 人员删除请求
     * @return 删除结果
     */
    DevicePersonResponse deletePersonFromDevice(Long deviceId, DevicePersonDeleteRequest request);
    
    /**
     * 向会员同步到所有启用的设备
     * @param memberId 会员ID
     * @param faceBase64 人脸图片base64
     * @return 同步结果
     */
    boolean syncMemberToAllDevices(Long memberId, String faceBase64);
    
    /**
     * 从所有设备删除会员信息
     * @param memberId 会员ID
     * @return 删除结果
     */
    boolean deleteMemberFromAllDevices(Long memberId);
    
    /**
     * 测试设备连接
     * @param deviceId 设备ID
     * @return 连接状态
     */
    boolean testDeviceConnection(Long deviceId);
    
    /**
     * 获取所有启用的设备
     * @return 设备列表
     */
    List<AccessControlDevice> getEnabledDevices();
    
    /**
     * 设备心跳检测
     * @param deviceId 设备ID
     * @return 心跳状态
     */
    boolean deviceHeartbeat(Long deviceId);
    
    /**
     * 远程开门指令
     * @param deviceId 设备ID
     * @param type 开门类型（1-正常开门，2-紧急开门）
     * @param content 开门内容/原因
     * @return 开门结果
     */
    boolean openDoor(Long deviceId, Integer type, String content);
    
    /**
     * 修改设备密码
     * @param deviceId 设备ID
     * @param passwordRequest 密码修改请求
     * @return 修改结果
     */
    Result<String> changeDevicePassword(Long deviceId, DevicePasswordRequest passwordRequest);
    
    /**
     * 重启设备
     * @param deviceId 设备ID
     * @return 重启结果
     */
    Result<String> rebootDevice(Long deviceId);
    
    /**
     * 恢复设备出厂设置
     * @param deviceId 设备ID
     * @return 恢复结果
     */
    Result<String> resetDeviceToFactory(Long deviceId);

    /**
     * 获取设备序列号
     * @param deviceId 设备ID
     * @return 设备序列号
     */
    String getDeviceSerialNumber(Long deviceId);

    /**
     * 根据IP、端口、密码获取设备序列号
     * @param deviceIp 设备IP
     * @param devicePort 设备端口
     * @param devicePassword 设备密码
     * @return 设备序列号
     */
    String getDeviceSerialNumberByIp(String deviceIp, Integer devicePort, String devicePassword);
} 