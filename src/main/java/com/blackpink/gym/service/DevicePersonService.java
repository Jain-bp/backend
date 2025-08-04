package com.blackpink.gym.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.blackpink.gym.entity.DevicePerson;
import com.blackpink.gym.entity.Member;

import java.util.List;
import java.util.Map;

/**
 * 设备人员管理服务接口
 * 基于会员-设备关联的人员管理，使用member_no关联会员和设备人员
 */
public interface DevicePersonService extends IService<DevicePerson> {

    // ==================== 新增：会员-设备关联方法 ====================
    
    /**
     * 获取会员设备整合列表
     * 显示所有会员及其在各设备中的注册状态
     */
    IPage<Map<String, Object>> getMemberDeviceIntegratedList(int page, int size, Long deviceId, 
                                                             String memberName, String memberNumber, 
                                                             Integer faceBindingStatus);

    /**
     * 为会员绑定人脸并注册到设备
     * 绑定人脸意味着在设备中进行注册，使用member_no作为设备人员ID
     */
    String bindFaceAndRegisterToDevice(Long memberId, Long deviceId, String faceImageData, 
                                       Map<String, Object> permissions);



    /**
     * 从设备注销会员
     * 解除人脸绑定并从设备中删除
     */
    String unregisterMemberFromDevice(Long memberId, Long deviceId);

    /**
     * 批量注册会员到设备
     */
    Map<String, Object> batchRegisterMembersToDevice(List<Long> memberIds, Long deviceId, 
                                                     Map<String, Object> defaultPermissions);

    /**
     * 同步会员信息到设备
     * 根据会员的最新信息更新设备中的人员信息
     */
    String syncMemberInfoToDevice(Long memberId, Long deviceId);

    /**
     * 获取会员在指定设备中的注册状态
     */
    Map<String, Object> getMemberDeviceRegistrationStatus(Long memberId, Long deviceId);

    /**
     * 获取设备中所有已注册的会员信息
     */
    List<Map<String, Object>> getRegisteredMembersInDevice(Long deviceId);

    /**
     * 检查会员是否需要同步到设备
     * 比较数据库和设备中的信息差异
     */
    Map<String, Object> checkMemberSyncStatus(Long memberId, Long deviceId);

    /**
     * 获取会员人脸绑定历史
     */
    List<Map<String, Object>> getMemberFaceBindingHistory(Long memberId);

    /**
     * 更新会员在设备中的权限配置
     */
    String updateMemberDevicePermissions(Long memberId, Long deviceId, Map<String, Object> permissions);

    /**
     * 获取会员设备统计信息
     */
    Map<String, Object> getMemberDeviceStatistics(Long deviceId);

    /**
     * 批量修复会员设备状态不一致问题
     * 检查数据库状态与设备实际状态，修复不一致的数据
     */
    Map<String, Object> batchFixMemberDeviceStatus(Long deviceId);

    /**
     * 检查并修复单个会员的设备状态
     */
    Map<String, Object> fixMemberDeviceStatus(Long memberId, Long deviceId);

    /**
     * 从设备查询人员信息（重载方法）
     */
    Map<String, Object> queryPersonFromDevice(Long deviceId, String personId);

    /**
     * 获取设备人员列表（从设备查询）
     */
    List<Map<String, Object>> getDevicePersonListFromDevice(Long deviceId);

    /**
     * 分页查询设备人员列表（重载方法）
     */
    IPage<DevicePerson> getDevicePersonPage(int page, int size, Long deviceId, 
                                           String personName, String personPhone, Integer syncStatus);

    /**
     * 获取设备为主的人员列表（优先从设备获取数据）
     * 先从设备查询人员，再关联会员信息
     */
    IPage<Map<String, Object>> getDevicePrimaryPersonList(int page, int size, Long deviceId, 
                                                          String personName, String personId);

    // ==================== 原有方法保持不变 ====================

    /**
     * 分页查询设备人员列表
     */
    IPage<DevicePerson> getDevicePersonPage(Integer current, Integer size, String name, String phone,
                                           Long deviceId, Long memberId, Integer syncStatus, Integer status);

    /**
     * 根据ID查询设备人员
     */
    DevicePerson getDevicePersonById(Long id);

    /**
     * 根据设备人员ID查询
     */
    DevicePerson getByDevicePersonId(String devicePersonId);

    /**
     * 根据会员ID查询设备人员列表
     */
    List<DevicePerson> getByMemberId(Long memberId);

    /**
     * 创建设备人员
     */
    boolean createDevicePerson(DevicePerson devicePerson);

    /**
     * 更新设备人员信息
     */
    boolean updateDevicePerson(DevicePerson devicePerson);

    /**
     * 删除设备人员
     */
    boolean deleteDevicePerson(Long id);

    /**
     * 批量删除设备人员
     */
    boolean deleteBatch(List<Long> ids);

    /**
     * 从会员信息创建设备人员
     */
    DevicePerson createFromMember(Member member, Long deviceId);

    /**
     * 同步设备人员到设备
     */
    boolean syncToDevice(Long id);

    /**
     * 批量同步设备人员到设备
     */
    Map<String, Object> batchSyncToDevice(List<Long> ids);

    /**
     * 从设备删除人员
     */
    boolean deleteFromDevice(Long id);

    /**
     * 批量从设备删除人员
     */
    Map<String, Object> batchDeleteFromDevice(List<Long> ids);

    /**
     * 设置人员权限
     */
    boolean setPersonPermissions(Long id, Map<String, Integer> permissions);

    /**
     * 设置人员时间段权限
     */
    boolean setPersonPasstime(Long id, String passtime);

    /**
     * 批量设置人员时间段权限
     */
    Map<String, Object> batchSetPasstime(List<Long> ids, String passtime);

    /**
     * 设置人员有效期
     */
    boolean setPersonValidPeriod(Long id, String startTime, String endTime);

    /**
     * 批量设置人员有效期
     */
    Map<String, Object> batchSetValidPeriod(List<Long> ids, String startTime, String endTime);

    /**
     * 注册人员卡号
     */
    boolean registerPersonCard(Long id);

    /**
     * 查询设备中的人员信息
     */
    Map<String, Object> queryDevicePersons(Long deviceId, String personId);

    /**
     * 获取设备人员统计信息
     */
    Map<String, Object> getDevicePersonStats();

    /**
     * 查询需要同步的设备人员
     */
    List<DevicePerson> getPendingSyncPersons(Integer limit);

    /**
     * 查询即将过期的设备人员
     */
    List<DevicePerson> getExpiringPersons(Integer days);

    /**
     * 更新同步状态
     */
    boolean updateSyncStatus(Long id, Integer syncStatus, String syncError);

    /**
     * 生成设备人员ID
     */
    String generateDevicePersonId();

    /**
     * 验证设备人员数据
     */
    void validateDevicePerson(DevicePerson devicePerson);

    /**
     * 检查设备人员是否可以删除
     */
    boolean canDelete(Long id);

    /**
     * 获取人员权限配置模板
     */
    Map<String, Integer> getDefaultPermissions();

    /**
     * 自动关联会员和设备人员
     */
    boolean autoLinkMemberAndDevicePerson(String phone, String idcardNum);

    /**
     * 手动关联会员和设备人员
     */
    boolean linkMemberAndDevicePerson(Long memberId, Long devicePersonId);

    /**
     * 取消关联会员和设备人员
     */
    boolean unlinkMemberAndDevicePerson(Long devicePersonId);

    /**
     * 向设备注册人员
     */
    Object registerPersonToDevice(String deviceUrl, Map<String, Object> params);

    /**
     * 从设备删除人员
     */
    Object deletePersonFromDevice(String deviceUrl, Map<String, Object> params);

    /**
     * 向设备更新人员信息
     */
    Object updatePersonToDevice(String deviceUrl, Map<String, Object> params);
} 