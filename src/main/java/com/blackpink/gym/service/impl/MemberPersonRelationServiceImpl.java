package com.blackpink.gym.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blackpink.gym.entity.AccessControlDevice;
import com.blackpink.gym.entity.DevicePerson;
import com.blackpink.gym.entity.Member;
import com.blackpink.gym.entity.MemberPersonRelation;
import com.blackpink.gym.mapper.AccessControlDeviceMapper;
import com.blackpink.gym.mapper.DevicePersonMapper;
import com.blackpink.gym.mapper.MemberMapper;
import com.blackpink.gym.mapper.MemberPersonRelationMapper;
import com.blackpink.gym.service.DevicePersonService;
import com.blackpink.gym.service.MemberPersonRelationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 会员与设备人员关联服务实现类
 */
@Slf4j
@Service
public class MemberPersonRelationServiceImpl implements MemberPersonRelationService {

    @Autowired
    private MemberPersonRelationMapper memberPersonRelationMapper;

    @Autowired
    private MemberMapper memberMapper;

    @Autowired
    private DevicePersonMapper devicePersonMapper;

    @Autowired
    private AccessControlDeviceMapper accessControlDeviceMapper;

    @Autowired
    private DevicePersonService devicePersonService;

    @Override
    public IPage<MemberPersonRelation> getRelationPage(Integer current, Integer size, 
                                                      Long memberId, Long devicePersonId, Long deviceId,
                                                      Integer relationType, Integer status, Integer syncStatus,
                                                      String memberName, String personName, String phone) {
        Page<MemberPersonRelation> page = new Page<>(current, size);
        return memberPersonRelationMapper.selectPageWithRelations(page, memberId, devicePersonId, deviceId,
                relationType, status, syncStatus, memberName, personName, phone);
    }

    @Override
    public MemberPersonRelation getRelationById(Long id) {
        return memberPersonRelationMapper.selectById(id);
    }

    @Override
    @Transactional
    public boolean createRelation(MemberPersonRelation relation) {
        // 验证数据
        validateRelation(relation);
        
        // 检查是否已存在关联
        if (existsRelation(relation.getMemberId(), relation.getDevicePersonId())) {
            throw new RuntimeException("会员与设备人员已存在关联记录");
        }
        
        // 设置默认值
        if (relation.getRelationType() == null) {
            relation.setRelationType(2); // 默认为手动关联
        }
        if (relation.getStatus() == null) {
            relation.setStatus(1); // 默认有效
        }
        if (relation.getSyncStatus() == null) {
            relation.setSyncStatus(0); // 默认未同步
        }
        if (relation.getBindTime() == null) {
            relation.setBindTime(LocalDateTime.now());
        }
        
        boolean result = memberPersonRelationMapper.insert(relation) > 0;
        
        // 更新设备人员的会员ID
        if (result) {
            DevicePerson devicePerson = devicePersonMapper.selectById(relation.getDevicePersonId());
            if (devicePerson != null && devicePerson.getMemberId() == null) {
                devicePerson.setMemberId(relation.getMemberId());
                devicePersonMapper.updateById(devicePerson);
            }
        }
        
        return result;
    }

    @Override
    @Transactional
    public boolean updateRelation(MemberPersonRelation relation) {
        MemberPersonRelation existing = memberPersonRelationMapper.selectById(relation.getId());
        if (existing == null) {
            throw new RuntimeException("关联记录不存在");
        }
        
        // 验证数据
        validateRelation(relation);
        
        return memberPersonRelationMapper.updateById(relation) > 0;
    }

    @Override
    @Transactional
    public boolean deleteRelation(Long id) {
        MemberPersonRelation relation = memberPersonRelationMapper.selectById(id);
        if (relation == null) {
            return false;
        }
        
        // 检查是否可以删除
        if (!canDeleteRelation(id)) {
            throw new RuntimeException("该关联记录不能删除");
        }
        
        // 更新设备人员的会员ID为null
        DevicePerson devicePerson = devicePersonMapper.selectById(relation.getDevicePersonId());
        if (devicePerson != null && relation.getMemberId().equals(devicePerson.getMemberId())) {
            devicePerson.setMemberId(null);
            devicePersonMapper.updateById(devicePerson);
        }
        
        return memberPersonRelationMapper.deleteById(id) > 0;
    }

    @Override
    @Transactional
    public boolean deleteRelationBatch(List<Long> ids) {
        for (Long id : ids) {
            deleteRelation(id);
        }
        return true;
    }

    @Override
    @Transactional
    public boolean bindMemberAndDevicePerson(Long memberId, Long devicePersonId, Long deviceId, 
                                           Integer relationType, String remark) {
        // 验证会员是否存在
        Member member = memberMapper.selectById(memberId);
        if (member == null) {
            throw new RuntimeException("会员不存在");
        }
        
        // 验证设备人员是否存在
        DevicePerson devicePerson = devicePersonMapper.selectById(devicePersonId);
        if (devicePerson == null) {
            throw new RuntimeException("设备人员不存在");
        }
        
        // 验证设备是否存在
        if (deviceId != null) {
            AccessControlDevice device = accessControlDeviceMapper.selectById(deviceId);
            if (device == null) {
                throw new RuntimeException("设备不存在");
            }
        }
        
        // 检查是否已存在关联
        if (existsRelation(memberId, devicePersonId)) {
            throw new RuntimeException("会员与设备人员已存在关联记录");
        }
        
        // 创建关联记录
        MemberPersonRelation relation = new MemberPersonRelation();
        relation.setMemberId(memberId);
        relation.setDevicePersonId(devicePersonId);
        relation.setDeviceId(deviceId);
        relation.setRelationType(relationType != null ? relationType : 2);
        relation.setRemark(remark);
        relation.setBindTime(LocalDateTime.now());
        
        return createRelation(relation);
    }

    @Override
    @Transactional
    public boolean unbindMemberAndDevicePerson(Long memberId, Long devicePersonId) {
        MemberPersonRelation relation = memberPersonRelationMapper.selectByMemberIdAndDevicePersonId(memberId, devicePersonId);
        if (relation == null) {
            return false;
        }
        
        // 设置解绑时间
        relation.setUnbindTime(LocalDateTime.now());
        relation.setStatus(0); // 设置为无效
        
        return updateRelation(relation);
    }

    @Override
    public List<MemberPersonRelation> getByMemberId(Long memberId) {
        return memberPersonRelationMapper.selectByMemberId(memberId);
    }

    @Override
    public List<MemberPersonRelation> getByDevicePersonId(Long devicePersonId) {
        return memberPersonRelationMapper.selectByDevicePersonId(devicePersonId);
    }

    @Override
    public List<MemberPersonRelation> getByDeviceId(Long deviceId) {
        return memberPersonRelationMapper.selectByDeviceId(deviceId);
    }

    @Override
    public MemberPersonRelation getByMemberIdAndDeviceId(Long memberId, Long deviceId) {
        return memberPersonRelationMapper.selectByMemberIdAndDeviceId(memberId, deviceId);
    }

    @Override
    public MemberPersonRelation getByMemberIdAndDevicePersonId(Long memberId, Long devicePersonId) {
        return memberPersonRelationMapper.selectByMemberIdAndDevicePersonId(memberId, devicePersonId);
    }

    @Override
    public List<MemberPersonRelation> getByPhone(String phone) {
        return memberPersonRelationMapper.selectByPhone(phone);
    }

    @Override
    public List<MemberPersonRelation> getByMemberNumber(String memberNumber) {
        return memberPersonRelationMapper.selectByMemberNumber(memberNumber);
    }

    @Override
    @Transactional
    public Map<String, Object> autoLinkMemberAndDevicePerson(String phone, String memberNumber, 
                                                           String idCard, Long deviceId) {
        Map<String, Object> result = new HashMap<>();
        int successCount = 0;
        int failCount = 0;
        
        try {
            // 根据手机号查找会员
            Member member = null;
            if (StringUtils.hasText(phone)) {
                member = memberMapper.findByPhone(phone);
            } else if (StringUtils.hasText(memberNumber)) {
                member = memberMapper.findByMemberNumber(memberNumber);
            } else if (StringUtils.hasText(idCard)) {
                // 暂时不支持根据身份证号查找会员
                // member = memberMapper.findByIdCard(idCard);
            }
            
            if (member == null) {
                result.put("success", false);
                result.put("message", "未找到匹配的会员");
                return result;
            }
            
            // 查找匹配的设备人员
            DevicePerson devicePerson = null;
            if (StringUtils.hasText(phone)) {
                devicePerson = devicePersonMapper.findByPhone(phone);
            }
            
            if (devicePerson == null) {
                result.put("success", false);
                result.put("message", "未找到匹配的设备人员");
                return result;
            }
            
            // 创建关联
            boolean bindResult = bindMemberAndDevicePerson(member.getId(), devicePerson.getId(), 
                    deviceId, 1, "自动关联");
            
            if (bindResult) {
                successCount++;
                result.put("success", true);
                result.put("message", "自动关联成功");
            } else {
                failCount++;
                result.put("success", false);
                result.put("message", "自动关联失败");
            }
            
        } catch (Exception e) {
            log.error("自动关联失败", e);
            failCount++;
            result.put("success", false);
            result.put("message", "自动关联失败: " + e.getMessage());
        }
        
        result.put("successCount", successCount);
        result.put("failCount", failCount);
        
        return result;
    }

    @Override
    @Transactional
    public Map<String, Object> batchAutoLink(Long deviceId, Integer limit) {
        Map<String, Object> result = new HashMap<>();
        int successCount = 0;
        int failCount = 0;
        
        try {
            // 查找自动匹配的记录
            List<Map<String, Object>> autoMatchRecords = memberPersonRelationMapper.selectAutoMatchRelations(limit);
            
            for (Map<String, Object> record : autoMatchRecords) {
                try {
                    Long memberId = (Long) record.get("memberId");
                    Long devicePersonId = (Long) record.get("devicePersonId");
                    String phone = (String) record.get("phone");
                    
                    boolean bindResult = bindMemberAndDevicePerson(memberId, devicePersonId, deviceId, 1, 
                            "批量自动关联-匹配手机号: " + phone);
                    
                    if (bindResult) {
                        successCount++;
                    } else {
                        failCount++;
                    }
                } catch (Exception e) {
                    log.error("批量自动关联单条记录失败", e);
                    failCount++;
                }
            }
            
            result.put("success", true);
            result.put("message", "批量自动关联完成");
            
        } catch (Exception e) {
            log.error("批量自动关联失败", e);
            result.put("success", false);
            result.put("message", "批量自动关联失败: " + e.getMessage());
        }
        
        result.put("successCount", successCount);
        result.put("failCount", failCount);
        result.put("total", successCount + failCount);
        
        return result;
    }

    @Override
    public boolean syncRelationToDevice(Long id) {
        MemberPersonRelation relation = memberPersonRelationMapper.selectById(id);
        if (relation == null) {
            return false;
        }
        
        try {
            // 同步设备人员到设备
            boolean syncResult = devicePersonService.syncToDevice(relation.getDevicePersonId());
            
            // 更新同步状态
            updateSyncStatus(id, syncResult ? 1 : 2);
            
            return syncResult;
        } catch (Exception e) {
            log.error("同步关联记录到设备失败", e);
            updateSyncStatus(id, 2);
            return false;
        }
    }

    @Override
    public Map<String, Object> batchSyncRelationToDevice(List<Long> ids) {
        Map<String, Object> result = new HashMap<>();
        int successCount = 0;
        int failCount = 0;
        
        for (Long id : ids) {
            try {
                boolean syncResult = syncRelationToDevice(id);
                if (syncResult) {
                    successCount++;
                } else {
                    failCount++;
                }
            } catch (Exception e) {
                log.error("批量同步关联记录失败", e);
                failCount++;
            }
        }
        
        result.put("successCount", successCount);
        result.put("failCount", failCount);
        result.put("total", successCount + failCount);
        
        return result;
    }

    @Override
    public boolean updateSyncStatus(Long id, Integer syncStatus) {
        MemberPersonRelation relation = memberPersonRelationMapper.selectById(id);
        if (relation == null) {
            return false;
        }
        relation.setSyncStatus(syncStatus);
        return memberPersonRelationMapper.updateById(relation) > 0;
    }

    @Override
    public boolean batchUpdateSyncStatus(List<Long> ids, Integer syncStatus) {
        return memberPersonRelationMapper.batchUpdateSyncStatus(ids, syncStatus) > 0;
    }

    @Override
    public boolean updateRelationStatus(Long id, Integer status) {
        MemberPersonRelation relation = new MemberPersonRelation();
        relation.setId(id);
        relation.setStatus(status);
        return memberPersonRelationMapper.updateById(relation) > 0;
    }

    @Override
    public boolean batchUpdateRelationStatus(List<Long> ids, Integer status) {
        return memberPersonRelationMapper.batchUpdateStatus(ids, status) > 0;
    }

    @Override
    public List<MemberPersonRelation> getPendingSyncRelations(Integer limit) {
        return memberPersonRelationMapper.selectPendingSyncRelations(limit);
    }

    @Override
    public List<MemberPersonRelation> getSyncFailedRelations(Integer limit) {
        return memberPersonRelationMapper.selectSyncFailedRelations(limit);
    }

    @Override
    public List<MemberPersonRelation> getActiveRelations(Long memberId, Long deviceId) {
        return memberPersonRelationMapper.selectActiveRelations(memberId, deviceId);
    }

    @Override
    public Integer countByMemberId(Long memberId) {
        return memberPersonRelationMapper.countByMemberId(memberId);
    }

    @Override
    public Integer countByDevicePersonId(Long devicePersonId) {
        return memberPersonRelationMapper.countByDevicePersonId(devicePersonId);
    }

    @Override
    public Integer countByDeviceId(Long deviceId) {
        return memberPersonRelationMapper.countByDeviceId(deviceId);
    }

    @Override
    public Map<String, Object> getRelationStats() {
        return memberPersonRelationMapper.getRelationStats();
    }

    @Override
    public List<Map<String, Object>> getMemberRelationStats(Long memberId) {
        return memberPersonRelationMapper.getMemberRelationStats(memberId);
    }

    @Override
    public List<Map<String, Object>> getDeviceRelationStats(Long deviceId) {
        return memberPersonRelationMapper.getDeviceRelationStats(deviceId);
    }

    @Override
    public Boolean existsRelation(Long memberId, Long devicePersonId) {
        return memberPersonRelationMapper.existsRelation(memberId, devicePersonId);
    }

    @Override
    public List<Map<String, Object>> getUnlinkedDevicePersons(Long deviceId, Integer limit) {
        return memberPersonRelationMapper.selectUnlinkedDevicePersons(deviceId, limit);
    }

    @Override
    public List<Map<String, Object>> getUnlinkedMembers(Long deviceId, Integer limit) {
        return memberPersonRelationMapper.selectUnlinkedMembers(deviceId, limit);
    }

    @Override
    public void validateRelation(MemberPersonRelation relation) {
        if (relation.getMemberId() == null) {
            throw new RuntimeException("会员ID不能为空");
        }
        
        if (relation.getDevicePersonId() == null) {
            throw new RuntimeException("设备人员ID不能为空");
        }
        
        // 验证会员是否存在
        Member member = memberMapper.selectById(relation.getMemberId());
        if (member == null) {
            throw new RuntimeException("会员不存在");
        }
        
        // 验证设备人员是否存在
        DevicePerson devicePerson = devicePersonMapper.selectById(relation.getDevicePersonId());
        if (devicePerson == null) {
            throw new RuntimeException("设备人员不存在");
        }
        
        // 验证设备是否存在
        if (relation.getDeviceId() != null) {
            AccessControlDevice device = accessControlDeviceMapper.selectById(relation.getDeviceId());
            if (device == null) {
                throw new RuntimeException("设备不存在");
            }
        }
    }

    @Override
    public boolean canDeleteRelation(Long id) {
        // 检查是否有关联的进出场记录等
        // TODO: 实现具体的检查逻辑
        return true;
    }

    @Override
    @Transactional
    public Map<String, Object> cleanInvalidRelations() {
        Map<String, Object> result = new HashMap<>();
        int cleanedCount = 0;
        
        try {
            // TODO: 实现清理无效关联记录的逻辑
            result.put("success", true);
            result.put("message", "清理完成");
            result.put("cleanedCount", cleanedCount);
            
        } catch (Exception e) {
            log.error("清理无效关联记录失败", e);
            result.put("success", false);
            result.put("message", "清理失败: " + e.getMessage());
        }
        
        return result;
    }

    @Override
    @Transactional
    public Map<String, Object> repairRelationData() {
        Map<String, Object> result = new HashMap<>();
        int repairedCount = 0;
        
        try {
            // TODO: 实现修复关联记录数据的逻辑
            result.put("success", true);
            result.put("message", "修复完成");
            result.put("repairedCount", repairedCount);
            
        } catch (Exception e) {
            log.error("修复关联记录数据失败", e);
            result.put("success", false);
            result.put("message", "修复失败: " + e.getMessage());
        }
        
        return result;
    }
} 