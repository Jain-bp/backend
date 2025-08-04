package com.blackpink.gym.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.blackpink.gym.entity.MemberPersonRelation;

import java.util.List;
import java.util.Map;

/**
 * 会员与设备人员关联服务接口
 */
public interface MemberPersonRelationService {

    /**
     * 分页查询关联记录
     */
    IPage<MemberPersonRelation> getRelationPage(Integer current, Integer size, 
                                               Long memberId, Long devicePersonId, Long deviceId,
                                               Integer relationType, Integer status, Integer syncStatus,
                                               String memberName, String personName, String phone);

    /**
     * 根据ID查询关联记录
     */
    MemberPersonRelation getRelationById(Long id);

    /**
     * 创建关联记录
     */
    boolean createRelation(MemberPersonRelation relation);

    /**
     * 更新关联记录
     */
    boolean updateRelation(MemberPersonRelation relation);

    /**
     * 删除关联记录
     */
    boolean deleteRelation(Long id);

    /**
     * 批量删除关联记录
     */
    boolean deleteRelationBatch(List<Long> ids);

    /**
     * 绑定会员与设备人员
     */
    boolean bindMemberAndDevicePerson(Long memberId, Long devicePersonId, Long deviceId, 
                                     Integer relationType, String remark);

    /**
     * 解绑会员与设备人员
     */
    boolean unbindMemberAndDevicePerson(Long memberId, Long devicePersonId);

    /**
     * 根据会员ID查询关联记录
     */
    List<MemberPersonRelation> getByMemberId(Long memberId);

    /**
     * 根据设备人员ID查询关联记录
     */
    List<MemberPersonRelation> getByDevicePersonId(Long devicePersonId);

    /**
     * 根据设备ID查询关联记录
     */
    List<MemberPersonRelation> getByDeviceId(Long deviceId);

    /**
     * 查询会员在指定设备上的关联记录
     */
    MemberPersonRelation getByMemberIdAndDeviceId(Long memberId, Long deviceId);

    /**
     * 查询会员和设备人员的关联记录
     */
    MemberPersonRelation getByMemberIdAndDevicePersonId(Long memberId, Long devicePersonId);

    /**
     * 根据手机号查询关联记录
     */
    List<MemberPersonRelation> getByPhone(String phone);

    /**
     * 根据会员号查询关联记录
     */
    List<MemberPersonRelation> getByMemberNumber(String memberNumber);

    /**
     * 自动关联会员与设备人员
     */
    Map<String, Object> autoLinkMemberAndDevicePerson(String phone, String memberNumber, 
                                                     String idCard, Long deviceId);

    /**
     * 批量自动关联
     */
    Map<String, Object> batchAutoLink(Long deviceId, Integer limit);

    /**
     * 同步关联记录到设备
     */
    boolean syncRelationToDevice(Long id);

    /**
     * 批量同步关联记录到设备
     */
    Map<String, Object> batchSyncRelationToDevice(List<Long> ids);

    /**
     * 更新同步状态
     */
    boolean updateSyncStatus(Long id, Integer syncStatus);

    /**
     * 批量更新同步状态
     */
    boolean batchUpdateSyncStatus(List<Long> ids, Integer syncStatus);

    /**
     * 更新关联状态
     */
    boolean updateRelationStatus(Long id, Integer status);

    /**
     * 批量更新关联状态
     */
    boolean batchUpdateRelationStatus(List<Long> ids, Integer status);

    /**
     * 查询待同步的关联记录
     */
    List<MemberPersonRelation> getPendingSyncRelations(Integer limit);

    /**
     * 查询同步失败的关联记录
     */
    List<MemberPersonRelation> getSyncFailedRelations(Integer limit);

    /**
     * 查询有效的关联记录
     */
    List<MemberPersonRelation> getActiveRelations(Long memberId, Long deviceId);

    /**
     * 统计会员的关联记录数
     */
    Integer countByMemberId(Long memberId);

    /**
     * 统计设备人员的关联记录数
     */
    Integer countByDevicePersonId(Long devicePersonId);

    /**
     * 统计设备的关联记录数
     */
    Integer countByDeviceId(Long deviceId);

    /**
     * 获取关联统计信息
     */
    Map<String, Object> getRelationStats();

    /**
     * 获取会员关联统计信息
     */
    List<Map<String, Object>> getMemberRelationStats(Long memberId);

    /**
     * 获取设备关联统计信息
     */
    List<Map<String, Object>> getDeviceRelationStats(Long deviceId);

    /**
     * 检查是否存在关联记录
     */
    Boolean existsRelation(Long memberId, Long devicePersonId);

    /**
     * 查询未关联会员的设备人员
     */
    List<Map<String, Object>> getUnlinkedDevicePersons(Long deviceId, Integer limit);

    /**
     * 查询未关联设备人员的会员
     */
    List<Map<String, Object>> getUnlinkedMembers(Long deviceId, Integer limit);

    /**
     * 验证关联记录数据
     */
    void validateRelation(MemberPersonRelation relation);

    /**
     * 检查是否可以删除关联记录
     */
    boolean canDeleteRelation(Long id);

    /**
     * 清理无效的关联记录
     */
    Map<String, Object> cleanInvalidRelations();

    /**
     * 修复关联记录数据
     */
    Map<String, Object> repairRelationData();
} 