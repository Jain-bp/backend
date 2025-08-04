package com.blackpink.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.blackpink.gym.entity.*;
import com.blackpink.gym.mapper.*;
import com.blackpink.gym.service.MemberAccessService;
import com.blackpink.gym.service.MemberBillingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 会员进出场服务实现类
 */
@Slf4j
@Service
public class MemberAccessServiceImpl implements MemberAccessService {

    @Autowired
    private MemberMapper memberMapper;

    @Autowired
    private MemberAccessDetailMapper memberAccessDetailMapper;

    @Autowired
    private MemberPresenceStatusMapper memberPresenceStatusMapper;

    @Autowired
    private AccessControlDeviceMapper deviceMapper;

    @Autowired
    private MemberBillingService memberBillingService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> processIdentifyCallback(Map<String, Object> callbackData) {
        log.info("处理设备识别回调: {}", callbackData);
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 提取回调数据
            String memberNo = extractMemberNo(callbackData);
            String deviceKey = (String) callbackData.get("deviceKey");
            String deviceIp = (String) callbackData.get("deviceIp");
            String identifyType = (String) callbackData.get("identifyType");
            String identifyResult = (String) callbackData.get("identifyResult");
            
            // 验证识别结果
            if (!"SUCCESS".equalsIgnoreCase(identifyResult) && !"1".equals(identifyResult)) {
                log.warn("识别失败，不处理进出场逻辑: memberNo={}, result={}", memberNo, identifyResult);
                result.put("success", false);
                result.put("message", "识别失败");
                return result;
            }
            
            // 获取设备信息
            AccessControlDevice device = getDeviceByKeyOrIp(deviceKey, deviceIp);
            if (device == null) {
                log.error("未找到设备信息: deviceKey={}, deviceIp={}", deviceKey, deviceIp);
                result.put("success", false);
                result.put("message", "设备不存在");
                return result;
            }
            
            // 验证会员信息
            Member member = getMemberByNo(memberNo);
            if (member == null) {
                log.error("未找到会员信息: memberNo={}", memberNo);
                result.put("success", false);
                result.put("message", "会员不存在");
                return result;
            }
            
            // 判断进出场类型
            MemberAccessDetail.AccessType accessType = determineAccessType(memberNo, device.getId());
            
            // 处理进出场逻辑
            MemberAccessDetail accessDetail;
            if (accessType == MemberAccessDetail.AccessType.ENTRY) {
                accessDetail = processMemberEntry(memberNo, device.getId(), device.getDeviceName(), 
                                                identifyType, callbackData);
                result.put("accessType", "ENTRY");
                result.put("message", "进场成功");
            } else {
                accessDetail = processMemberExit(memberNo, device.getId(), device.getDeviceName(), 
                                               identifyType, callbackData);
                result.put("accessType", "EXIT");
                result.put("message", "出场成功");
            }
            
            result.put("success", true);
            result.put("memberNo", memberNo);
            result.put("memberName", member.getName());
            result.put("deviceName", device.getDeviceName());
            result.put("accessTime", accessDetail.getAccessTime());
            result.put("sessionId", accessDetail.getSessionId());
            
            // 异步处理计费
            if (accessType == MemberAccessDetail.AccessType.EXIT) {
                processBillingAsync(accessDetail);
            }
            
        } catch (Exception e) {
            log.error("处理识别回调异常", e);
            result.put("success", false);
            result.put("message", "处理异常: " + e.getMessage());
        }
        
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MemberAccessDetail processMemberEntry(String memberNo, Long deviceId, String deviceName, 
                                               String identifyType, Map<String, Object> callbackData) {
        log.info("处理会员进场: memberNo={}, deviceId={}", memberNo, deviceId);
        
        // 生成会话ID
        String sessionId = generateSessionId(memberNo, deviceId);
        
        // 创建进场记录
        MemberAccessDetail accessDetail = new MemberAccessDetail();
        accessDetail.setMemberNo(memberNo);
        accessDetail.setMemberName(getMemberNameByNo(memberNo));
        accessDetail.setDeviceId(deviceId);
        accessDetail.setDeviceName(deviceName);
        accessDetail.setAccessType(MemberAccessDetail.AccessType.ENTRY);
        accessDetail.setIdentifyType(identifyType);
        accessDetail.setIdentifyResult(MemberAccessDetail.IdentifyResult.SUCCESS);
        accessDetail.setAccessTime(LocalDateTime.now());
        accessDetail.setSessionId(sessionId);
        accessDetail.setCallbackData(callbackData.toString());
        accessDetail.setProcessed(false);
        
        // 获取会员信息设置卡类型
        Member member = getMemberByNo(memberNo);
        if (member != null) {
            accessDetail.setMemberId(member.getId());
            // 根据会员当前卡类型设置
            // TODO: 这里需要根据实际业务逻辑获取会员当前使用的卡类型
        }
        
        memberAccessDetailMapper.insert(accessDetail);
        
        // 更新会员状态为在场
        updateMemberPresenceStatus(memberNo, MemberPresenceStatus.PresenceStatus.IN, 
                                 deviceId, deviceName);
        
        log.info("会员进场处理完成: memberNo={}, sessionId={}", memberNo, sessionId);
        return accessDetail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MemberAccessDetail processMemberExit(String memberNo, Long deviceId, String deviceName, 
                                              String identifyType, Map<String, Object> callbackData) {
        log.info("处理会员出场: memberNo={}, deviceId={}", memberNo, deviceId);
        
        // 获取会员当前状态
        MemberPresenceStatus presenceStatus = getMemberPresenceStatus(memberNo);
        if (presenceStatus == null || presenceStatus.getCurrentStatus() == MemberPresenceStatus.PresenceStatus.OUT) {
            log.warn("会员当前不在场，无法处理出场: memberNo={}", memberNo);
            // 仍然创建出场记录，但标记为异常
        }
        
        // 查找对应的进场记录
        QueryWrapper<MemberAccessDetail> entryQuery = new QueryWrapper<>();
        entryQuery.eq("member_no", memberNo)
                 .eq("access_type", MemberAccessDetail.AccessType.ENTRY)
                 .isNull("duration_minutes")
                 .orderByDesc("access_time")
                 .last("LIMIT 1");
        
        MemberAccessDetail entryRecord = memberAccessDetailMapper.selectOne(entryQuery);
        String sessionId;
        LocalDateTime entryTime;
        Integer durationMinutes = 0;
        
        if (entryRecord != null) {
            sessionId = entryRecord.getSessionId();
            entryTime = entryRecord.getAccessTime();
            durationMinutes = calculateDurationMinutes(entryTime, LocalDateTime.now());
            
            // 更新进场记录的时长
            entryRecord.setDurationMinutes(durationMinutes);
            memberAccessDetailMapper.updateById(entryRecord);
        } else {
            sessionId = generateSessionId(memberNo, deviceId);
            entryTime = LocalDateTime.now().minusHours(1); // 默认1小时前进场
            durationMinutes = 60;
            log.warn("未找到对应的进场记录，创建默认会话: memberNo={}, sessionId={}", memberNo, sessionId);
        }
        
        // 创建出场记录
        MemberAccessDetail accessDetail = new MemberAccessDetail();
        accessDetail.setMemberNo(memberNo);
        accessDetail.setMemberName(getMemberNameByNo(memberNo));
        accessDetail.setDeviceId(deviceId);
        accessDetail.setDeviceName(deviceName);
        accessDetail.setAccessType(MemberAccessDetail.AccessType.EXIT);
        accessDetail.setIdentifyType(identifyType);
        accessDetail.setIdentifyResult(MemberAccessDetail.IdentifyResult.SUCCESS);
        accessDetail.setAccessTime(LocalDateTime.now());
        accessDetail.setSessionId(sessionId);
        accessDetail.setDurationMinutes(durationMinutes);
        accessDetail.setCallbackData(callbackData.toString());
        accessDetail.setProcessed(false);
        
        // 获取会员信息
        Member member = getMemberByNo(memberNo);
        if (member != null) {
            accessDetail.setMemberId(member.getId());
        }
        
        memberAccessDetailMapper.insert(accessDetail);
        
        // 更新会员状态为不在场
        updateMemberPresenceStatus(memberNo, MemberPresenceStatus.PresenceStatus.OUT, 
                                 deviceId, deviceName);
        
        log.info("会员出场处理完成: memberNo={}, sessionId={}, duration={}分钟", 
                memberNo, sessionId, durationMinutes);
        return accessDetail;
    }

    @Override
    public MemberAccessDetail.AccessType determineAccessType(String memberNo, Long deviceId) {
        // 获取会员当前状态
        MemberPresenceStatus presenceStatus = getMemberPresenceStatus(memberNo);
        
        if (presenceStatus == null || presenceStatus.getCurrentStatus() == MemberPresenceStatus.PresenceStatus.OUT) {
            // 会员当前不在场，判定为进场
            return MemberAccessDetail.AccessType.ENTRY;
        }
        
        // 会员当前在场，检查是否在同一设备
        if (presenceStatus.getLastEntryDeviceId() != null && 
            presenceStatus.getLastEntryDeviceId().equals(deviceId)) {
            // 同一设备重复识别，判定为进场（更新进场记录）
            return MemberAccessDetail.AccessType.ENTRY;
        } else {
            // 不同设备识别，判定为出场
            return MemberAccessDetail.AccessType.EXIT;
        }
    }

    @Override
    public MemberPresenceStatus getMemberPresenceStatus(String memberNo) {
        QueryWrapper<MemberPresenceStatus> query = new QueryWrapper<>();
        query.eq("member_no", memberNo);
        return memberPresenceStatusMapper.selectOne(query);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMemberPresenceStatus(String memberNo, MemberPresenceStatus.PresenceStatus status, 
                                         Long deviceId, String deviceName) {
        MemberPresenceStatus presenceStatus = getMemberPresenceStatus(memberNo);
        LocalDateTime now = LocalDateTime.now();
        
        if (presenceStatus == null) {
            // 创建新的状态记录
            presenceStatus = new MemberPresenceStatus();
            presenceStatus.setMemberNo(memberNo);
            presenceStatus.setMemberName(getMemberNameByNo(memberNo));
            presenceStatus.setCurrentStatus(status);
            presenceStatus.setTotalDurationMinutes(0);
            
            // 获取会员ID
            Member member = getMemberByNo(memberNo);
            if (member != null) {
                presenceStatus.setMemberId(member.getId());
            }
            
            if (status == MemberPresenceStatus.PresenceStatus.IN) {
                presenceStatus.setLastEntryDeviceId(deviceId);
                presenceStatus.setLastEntryDeviceName(deviceName);
                presenceStatus.setLastEntryTime(now);
            } else {
                presenceStatus.setLastExitDeviceId(deviceId);
                presenceStatus.setLastExitDeviceName(deviceName);
                presenceStatus.setLastExitTime(now);
            }
            
            memberPresenceStatusMapper.insert(presenceStatus);
        } else {
            // 更新现有状态记录
            presenceStatus.setCurrentStatus(status);
            
            if (status == MemberPresenceStatus.PresenceStatus.IN) {
                presenceStatus.setLastEntryDeviceId(deviceId);
                presenceStatus.setLastEntryDeviceName(deviceName);
                presenceStatus.setLastEntryTime(now);
            } else {
                presenceStatus.setLastExitDeviceId(deviceId);
                presenceStatus.setLastExitDeviceName(deviceName);
                presenceStatus.setLastExitTime(now);
                
                // 计算并累加本次在场时长
                if (presenceStatus.getLastEntryTime() != null) {
                    int durationMinutes = calculateDurationMinutes(presenceStatus.getLastEntryTime(), now);
                    int totalDuration = presenceStatus.getTotalDurationMinutes() + durationMinutes;
                    presenceStatus.setTotalDurationMinutes(totalDuration);
                }
            }
            
            memberPresenceStatusMapper.updateById(presenceStatus);
        }
        
        log.info("更新会员状态: memberNo={}, status={}, device={}", memberNo, status, deviceName);
    }

    @Override
    @Async
    public void processBillingAsync(MemberAccessDetail accessDetail) {
        log.info("开始异步处理计费: sessionId={}", accessDetail.getSessionId());
        
        try {
            // 延迟一秒确保事务提交
            Thread.sleep(1000);
            
            // 调用计费服务处理
            memberBillingService.processBilling(accessDetail);
            
            // 标记记录已处理
            accessDetail.setProcessed(true);
            memberAccessDetailMapper.updateById(accessDetail);
            
            log.info("异步计费处理完成: sessionId={}", accessDetail.getSessionId());
        } catch (Exception e) {
            log.error("异步计费处理异常: sessionId={}", accessDetail.getSessionId(), e);
        }
    }

    @Override
    public String generateSessionId(String memberNo, Long deviceId) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        return memberNo + "_" + deviceId + "_" + timestamp + "_" + uuid;
    }

    // 私有辅助方法

    private String extractMemberNo(Map<String, Object> callbackData) {
        // 尝试多种可能的字段名
        String memberNo = (String) callbackData.get("memberNo");
        if (memberNo == null) {
            memberNo = (String) callbackData.get("personId");
        }
        if (memberNo == null) {
            memberNo = (String) callbackData.get("userId");
        }
        if (memberNo == null) {
            memberNo = (String) callbackData.get("cardNo");
        }
        return memberNo;
    }

    private AccessControlDevice getDeviceByKeyOrIp(String deviceKey, String deviceIp) {
        QueryWrapper<AccessControlDevice> query = new QueryWrapper<>();
        if (deviceKey != null && !deviceKey.trim().isEmpty()) {
            query.eq("device_key", deviceKey);
        } else if (deviceIp != null && !deviceIp.trim().isEmpty()) {
            query.eq("device_ip", deviceIp);
        } else {
            return null;
        }
        return deviceMapper.selectOne(query);
    }

    private Member getMemberByNo(String memberNo) {
        QueryWrapper<Member> query = new QueryWrapper<>();
        query.eq("member_number", memberNo);
        return memberMapper.selectOne(query);
    }

    private String getMemberNameByNo(String memberNo) {
        Member member = getMemberByNo(memberNo);
        return member != null ? member.getName() : memberNo;
    }

    private int calculateDurationMinutes(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime == null || endTime == null) {
            return 0;
        }
        long seconds = java.time.Duration.between(startTime, endTime).getSeconds();
        return Math.max(1, (int) Math.ceil(seconds / 60.0)); // 至少计费1分钟，不足1分钟按1分钟计算
    }
} 