package com.blackpink.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blackpink.gym.entity.*;
import com.blackpink.gym.mapper.*;
import com.blackpink.gym.service.MemberEntryExitService;
import com.blackpink.gym.service.MqttService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户进出场服务实现类
 */
@Slf4j
@Service
public class MemberEntryExitServiceImpl implements MemberEntryExitService {

    @Autowired
    private MemberEntryExitRecordMapper entryExitRecordMapper;

    @Autowired
    private DeviceDirectionConfigMapper deviceDirectionConfigMapper;

    @Autowired
    private MemberPresenceStatusMapper presenceStatusMapper;

    @Autowired
    private AccessControlDeviceMapper deviceMapper;

    @Autowired
    private MemberMapper memberMapper;

    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private MqttService mqttService;


    /**
     * 处理设备识别回调，记录进出场
     */
    @Override
    @Transactional
    public void handleIdentifyCallback(Map<String, Object> callbackData) {
        try {
            log.info("处理设备识别回调: {}", callbackData);

            // 解析回调数据
            String deviceKey = (String) callbackData.get("deviceKey");
            String personId = (String) callbackData.get("personId");
            String time = (String) callbackData.get("time");
            String identifyType = extractIdentifyType(safeGetString(callbackData, "type"));
            String ip = (String) callbackData.get("deviceIp"); // 修正字段名

            // 跳过陌生人和识别失败的记录
            if ("STRANGERBABY".equals(personId) || "STRANGER".equals(personId)) {
                log.info("跳过陌生人记录: {}", personId);
                return;
            }

            // 根据设备序列号查找设备
            AccessControlDevice device = findDeviceBySerialNumber(deviceKey);
            if (device == null) {
                log.warn("未找到设备，deviceKey: {}", deviceKey);
                return;
            }

            // 查找会员
            Member member = findMemberByPersonId(personId);
            if (member == null) {
                log.warn("会员已被删除或不存在，personId: {}，丢弃消息并向设备发送识别错误", personId);
                
                // 向设备发送识别错误消息
                sendIdentificationErrorToDevice(device, personId, "会员不存在或已被删除");
                
                // 丢弃消息，不再处理
                return;
            }

            log.info("找到会员: {} ({})", member.getName(), member.getMemberNo());

            // 解析时间
            LocalDateTime recordTime = parseTimestamp(time);

            // 确定进出场方向（只调用一次）
            MemberEntryExitRecord.RecordType recordType = determineRecordType(device.getId(), member.getMemberNo());

            // 检查是否已存在相同的记录，避免重复处理
            if (isDuplicateRecord(member.getMemberNo(), device.getSerialNumber(), recordTime, recordType)) {
                log.info("跳过重复的识别回调: {} - {} - {} - {}", member.getMemberNo(), device.getSerialNumber(), recordTime, recordType);
                return;
            }

            // 创建进出场记录
            MemberEntryExitRecord record = createEntryExitRecord(callbackData, device, member, recordType, identifyType, recordTime);

            // 使用事务安全的方式保存记录
            try {
                entryExitRecordMapper.insert(record);
                log.info("成功保存进出场记录: {} - {} - {} - {}", member.getMemberNo(), recordType, recordTime, record.getId());
                
                // 向设备发送识别成功消息
                sendIdentificationSuccessToDevice(device, member, recordType);
                
            } catch (org.springframework.dao.DuplicateKeyException e) {
                // 如果仍然出现重复键错误，记录详细信息但不抛出异常
                log.warn("检测到重复记录，跳过保存: {} - {} - {} - {} (错误: {})", 
                    member.getMemberNo(), device.getSerialNumber(), recordTime, recordType, e.getMessage());
                return; // 直接返回，不继续处理
            }

            // 更新会员在场状态
            updateMemberPresenceStatus(member, device, recordType, recordTime);

            // 如果是出场记录，计算在场时长和计费
            if (recordType == MemberEntryExitRecord.RecordType.EXIT) {
                calculateDurationAndBilling(record);
            }

            log.info("成功处理进出场记录: {} - {} - {}", member.getMemberNo(), recordType, recordTime);

        } catch (Exception e) {
            log.error("处理设备识别回调失败", e);
            throw new RuntimeException("处理设备识别回调失败", e);
        }
    }

    /**
     * 根据设备序列号查找设备
     */
    private AccessControlDevice findDeviceBySerialNumber(String serialNumber) {
        QueryWrapper<AccessControlDevice> wrapper = new QueryWrapper<>();
        wrapper.eq("serial_number", serialNumber);
        return deviceMapper.selectOne(wrapper);
    }

    /**
     * 检查是否已存在相同的记录，避免重复处理
     */
    private boolean isDuplicateRecord(String memberNo, String deviceSerialNumber, LocalDateTime recordTime, MemberEntryExitRecord.RecordType recordType) {
        try {
            QueryWrapper<MemberEntryExitRecord> wrapper = new QueryWrapper<>();
            wrapper.eq("member_no", memberNo)
                   .eq("device_serial_number", deviceSerialNumber)
                   .eq("record_type", recordType.name());
            
            // 检查时间范围：前后30秒内的记录都视为重复
            LocalDateTime startTime = recordTime.minusSeconds(30);
            LocalDateTime endTime = recordTime.plusSeconds(30);
            wrapper.between("record_time", startTime, endTime);
            
            long count = entryExitRecordMapper.selectCount(wrapper);
            
            if (count > 0) {
                log.info("发现重复记录: 会员={}, 设备={}, 时间={}, 类型={}, 匹配数量={}", 
                    memberNo, deviceSerialNumber, recordTime, recordType, count);
                return true;
            }
            
            return false;
        } catch (Exception e) {
            log.error("检查重复记录时发生异常: {}", e.getMessage(), e);
            // 如果检查失败，为了安全起见，假设不重复，让数据库约束来处理
            return false;
        }
    }

    /**
     * 向设备发送识别错误消息
     */
    private void sendIdentificationErrorToDevice(AccessControlDevice device, String personId, String errorMessage) {
        try {
            // 构造错误响应消息
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("result", "error");
            errorResponse.put("personId", personId);
            errorResponse.put("message", errorMessage);
            errorResponse.put("timestamp", System.currentTimeMillis());
            errorResponse.put("deviceKey", device.getSerialNumber());
            
            // 通过MQTT发送错误消息到设备
            String topic = "device/uface/" + device.getSerialNumber() + "/response";
            String errorResponseJson = objectMapper.writeValueAsString(errorResponse);
            mqttService.publishMessage(device, topic, errorResponseJson);
            
            log.info("向设备发送识别错误消息: 设备={}, 会员ID={}, 错误={}", 
                device.getSerialNumber(), personId, errorMessage);
                
        } catch (Exception e) {
            log.error("发送识别错误消息失败: 设备={}, 会员ID={}, 错误: {}", 
                device.getSerialNumber(), personId, e.getMessage(), e);
        }
    }

    /**
     * 向设备发送识别成功消息
     */
    private void sendIdentificationSuccessToDevice(AccessControlDevice device, Member member, MemberEntryExitRecord.RecordType recordType) {
        try {
            // 构造成功响应消息
            Map<String, Object> successResponse = new HashMap<>();
            successResponse.put("result", "success");
            successResponse.put("personId", member.getId());
            successResponse.put("memberNo", member.getMemberNo());
            successResponse.put("memberName", member.getName());
            successResponse.put("recordType", recordType.name());
            successResponse.put("timestamp", System.currentTimeMillis());
            successResponse.put("deviceKey", device.getSerialNumber());
            
            // 通过MQTT发送成功消息到设备
            String topic = "device/" + device.getSerialNumber() + "/identify/response";
            String successResponseJson = objectMapper.writeValueAsString(successResponse);
            mqttService.publishMessage(device, topic, successResponseJson);
            
            log.info("向设备发送识别成功消息: 设备={}, 会员={}({}), 类型={}", 
                device.getSerialNumber(), member.getName(), member.getMemberNo(), recordType);
                
        } catch (Exception e) {
            log.error("发送识别成功消息失败: 设备={}, 会员={}({}), 错误: {}", 
                device.getSerialNumber(), member.getName(), member.getMemberNo(), e.getMessage(), e);
        }
    }

    /**
     * 根据personId查找会员
     * personId对应member表中的id字段
     */
    private Member findMemberByPersonId(String personId) {
        try {
            // personId直接对应member表的id字段
            Long memberId = Long.parseLong(personId);
            return memberMapper.selectById(memberId);
        } catch (NumberFormatException e) {
            log.warn("personId格式错误，无法转换为数字: {}", personId);
            return null;
        }
    }

    /**
     * 确定进出场方向
     */
    private MemberEntryExitRecord.RecordType determineRecordType(Long deviceId, String memberNo) {
        // 获取设备方向配置
        DeviceDirectionConfig config = deviceDirectionConfigMapper.selectByDeviceId(deviceId);
        
        if (config != null && config.getDirection() == DeviceDirectionConfig.Direction.ENTRY) {
            return MemberEntryExitRecord.RecordType.ENTRY;
        } else if (config != null && config.getDirection() == DeviceDirectionConfig.Direction.EXIT) {
            return MemberEntryExitRecord.RecordType.EXIT;
        }

        // 如果设备配置为BOTH或未配置，根据会员当前状态判断
        MemberPresenceStatus presenceStatus = presenceStatusMapper.selectByMemberNo(memberNo);
        
        if (presenceStatus == null || !presenceStatus.getIsPresent()) {
            // 会员不在场，判断为进场
            return MemberEntryExitRecord.RecordType.ENTRY;
        } else {
            // 会员在场，判断为出场
            return MemberEntryExitRecord.RecordType.EXIT;
        }
    }

    /**
     * 解析识别方式
     */
    private String extractIdentifyType(String type) {
        if (type == null) return "unknown";
        
        // 从type字段中提取识别方式，如 "face_0" -> "face"
        String[] parts = type.split("_");
        return parts.length > 0 ? parts[0] : "unknown";
    }

    /**
     * 解析时间戳
     */
    private LocalDateTime parseTimestamp(String timeStr) {
        try {
            long timestamp = Long.parseLong(timeStr);
            return LocalDateTime.ofEpochSecond(timestamp / 1000, 0, java.time.ZoneOffset.ofHours(8));
        } catch (Exception e) {
            log.warn("解析时间戳失败，使用当前时间: {}", timeStr);
            return LocalDateTime.now();
        }
    }

    /**
     * 创建进出场记录
     */
    private MemberEntryExitRecord createEntryExitRecord(Map<String, Object> callbackData,
                                                       AccessControlDevice device,
                                                       Member member,
                                                       MemberEntryExitRecord.RecordType recordType,
                                                       String identifyType,
                                                       LocalDateTime recordTime) {
        MemberEntryExitRecord record = new MemberEntryExitRecord();
        
        // 基本信息
        record.setMemberNo(member.getMemberNo());
        record.setMemberName(member.getName());
        record.setDeviceId(device.getId());
        record.setDeviceName(device.getDeviceName());
        record.setDeviceSerialNumber(device.getSerialNumber());
        record.setDeviceIp(device.getDeviceIp());
        
        // 记录信息
        record.setRecordType(recordType);
        record.setIdentifyType(identifyType);
        record.setIdentifyResult(MemberEntryExitRecord.IdentifyResult.SUCCESS);
        record.setRecordTime(recordTime);
        
        // 解析其他字段
        record.setPassTimeType(parsePassTimeType((String) callbackData.get("passTimeType")));
        record.setPermissionTimeType(parsePermissionTimeType((String) callbackData.get("permissionTimeType")));
        record.setAliveType(parseAliveType((String) callbackData.get("aliveType")));
        record.setMaskState(parseMaskState(callbackData.get("maskState")));
        
        // 照片路径
        record.setPhotoPath((String) callbackData.get("path"));
        
        // 保存完整的回调数据
        try {
            record.setCallbackData(objectMapper.writeValueAsString(callbackData));
        } catch (Exception e) {
            log.warn("序列化回调数据失败", e);
        }
        
        // 计费相关（初始值）
        record.setBillingAmount(BigDecimal.ZERO);
        record.setProcessed(false);
        
        return record;
    }

    /**
     * 更新会员在场状态
     */
    @Transactional
    public void updateMemberPresenceStatus(Member member, AccessControlDevice device,
                                         MemberEntryExitRecord.RecordType recordType, LocalDateTime recordTime) {
        MemberPresenceStatus presenceStatus = presenceStatusMapper.selectByMemberNo(member.getMemberNo());
        
        if (presenceStatus == null) {
            presenceStatus = new MemberPresenceStatus();
            presenceStatus.setMemberId(member.getId());
            presenceStatus.setMemberNo(member.getMemberNo());
            presenceStatus.setMemberName(member.getName());
            presenceStatus.setTotalDurationMinutes(0);
            presenceStatus.setSessionCount(0);
            presenceStatus.setIsPresent(false);
            presenceStatus.setCurrentStatus(MemberPresenceStatus.PresenceStatus.OUT);
        }

        if (recordType == MemberEntryExitRecord.RecordType.ENTRY) {
            // 进场
            presenceStatus.setIsPresent(true);
            presenceStatus.setCurrentStatus(MemberPresenceStatus.PresenceStatus.IN);
            presenceStatus.setEntryTime(recordTime);
            presenceStatus.setEntryDeviceId(device.getId());
            presenceStatus.setEntryDeviceName(device.getDeviceName());
            presenceStatus.setLastEntryTime(recordTime);
            presenceStatus.setLastEntryDeviceId(device.getId());
            presenceStatus.setLastEntryDeviceName(device.getDeviceName());
            presenceStatus.setSessionCount(presenceStatus.getSessionCount() + 1);
        } else {
            // 出场
            presenceStatus.setIsPresent(false);
            presenceStatus.setCurrentStatus(MemberPresenceStatus.PresenceStatus.OUT);
            presenceStatus.setExitTime(recordTime);
            presenceStatus.setExitDeviceId(device.getId());
            presenceStatus.setExitDeviceName(device.getDeviceName());
            presenceStatus.setLastExitTime(recordTime);
            presenceStatus.setLastExitDeviceId(device.getId());
            presenceStatus.setLastExitDeviceName(device.getDeviceName());
            
            // 计算本次在场时长
            if (presenceStatus.getEntryTime() != null) {
                Duration duration = Duration.between(presenceStatus.getEntryTime(), recordTime);
                int durationMinutes = (int) duration.toMinutes();
                presenceStatus.setTotalDurationMinutes(presenceStatus.getTotalDurationMinutes() + durationMinutes);
            }
        }

        if (presenceStatus.getId() == null) {
            presenceStatusMapper.insert(presenceStatus);
        } else {
            presenceStatusMapper.updateById(presenceStatus);
        }
    }

    /**
     * 计算在场时长和计费
     */
    private void calculateDurationAndBilling(MemberEntryExitRecord record) {
        // 查找对应的进场记录
        MemberEntryExitRecord entryRecord = getLastEntryRecord(record.getMemberNo());
        
        if (entryRecord != null) {
            // 计算时长
            Duration duration = Duration.between(entryRecord.getRecordTime(), record.getRecordTime());
            int durationMinutes = (int) duration.toMinutes();
            record.setDurationMinutes(durationMinutes);
            
            // 计算计费（这里需要根据会员类型和计费规则实现）
            BigDecimal billingAmount = calculateBilling(record.getMemberNo(), durationMinutes);
            record.setBillingAmount(billingAmount);
            
            // 更新记录
            entryExitRecordMapper.updateById(record);
        }
    }

    /**
     * 计算计费金额
     */
    private BigDecimal calculateBilling(String memberNo, int durationMinutes) {
        // todo这里需要根据会员的会员卡类型和计费规则来计算
        // 暂时返回0，具体实现需要根据业务规则
        return BigDecimal.ZERO;
    }

    // 解析方法
    private MemberEntryExitRecord.PassTimeType parsePassTimeType(String value) {
        if ("1".equals(value)) return MemberEntryExitRecord.PassTimeType.WITHIN;
        if ("2".equals(value)) return MemberEntryExitRecord.PassTimeType.OUTSIDE;
        return MemberEntryExitRecord.PassTimeType.UNKNOWN;
    }

    private MemberEntryExitRecord.PermissionTimeType parsePermissionTimeType(String value) {
        if ("1".equals(value)) return MemberEntryExitRecord.PermissionTimeType.VALID;
        if ("2".equals(value)) return MemberEntryExitRecord.PermissionTimeType.INVALID;
        return MemberEntryExitRecord.PermissionTimeType.UNKNOWN;
    }

    private MemberEntryExitRecord.AliveType parseAliveType(String value) {
        if ("1".equals(value)) return MemberEntryExitRecord.AliveType.SUCCESS;
        if ("2".equals(value)) return MemberEntryExitRecord.AliveType.FAILED;
        return MemberEntryExitRecord.AliveType.UNKNOWN;
    }

    private MemberEntryExitRecord.MaskState parseMaskState(Object value) {
        if (value == null) return MemberEntryExitRecord.MaskState.UNKNOWN;
        String strValue = value.toString();
        if ("1".equals(strValue)) return MemberEntryExitRecord.MaskState.WEARING;
        if ("2".equals(strValue)) return MemberEntryExitRecord.MaskState.NOT_WEARING;
        return MemberEntryExitRecord.MaskState.UNKNOWN;
    }

    // 实现其他接口方法
    @Override
    public IPage<MemberEntryExitRecord> getRecordsPage(Page<MemberEntryExitRecord> page,
                                                       String memberNo, String memberName, Long deviceId,
                                                       String recordType, String identifyResult,
                                                       LocalDateTime startTime, LocalDateTime endTime) {
        // 暂时使用简化的查询方法，后续可以根据需要添加条件过滤
        return entryExitRecordMapper.selectPageWithConditions(page);
    }

    @Override
    public MemberEntryExitRecord getLastEntryRecord(String memberNo) {
        return entryExitRecordMapper.selectLastEntryRecord(memberNo);
    }

    @Override
    public Map<String, Object> getEntryExitStatistics(LocalDateTime startTime, LocalDateTime endTime) {
        return entryExitRecordMapper.selectEntryExitStatistics(startTime, endTime);
    }

    @Override
    public Integer getCurrentPresentCount() {
        return presenceStatusMapper.selectPresentCount();
    }

    @Override
    public List<Map<String, Object>> getMemberStatistics(String memberNo, LocalDateTime startTime, LocalDateTime endTime) {
        if (memberNo != null && !memberNo.trim().isEmpty()) {
            // 查询特定会员的统计信息
            Map<String, Object> memberStats = entryExitRecordMapper.selectMemberStatisticsByMemberNo(memberNo, startTime, endTime);
            List<Map<String, Object>> result = new ArrayList<>();
            if (memberStats != null) {
                result.add(memberStats);
            }
            return result;
        } else {
            // 查询所有会员的统计信息
            return entryExitRecordMapper.selectMemberStatistics(startTime, endTime);
        }
    }

    @Override
    @Transactional
    public void recordManualEntryExit(String memberNo, String recordType, Long deviceId, String remark) {
        // 实现手动记录进出场的逻辑
        // 这个方法可以用于管理员手动记录会员的进出场
        log.info("手动记录进出场: {} - {} - {}", memberNo, recordType, deviceId);
    }

    @Override
    @Transactional
    public void processBilling(Long recordId) {
        // 实现计费处理逻辑
        log.info("处理计费: {}", recordId);
    }

    @Override
    public List<Map<String, Object>> getCurrentPresentMembers() {
        List<MemberPresenceStatus> presentMembers = presenceStatusMapper.selectPresentMembers();
        return presentMembers.stream().map(this::convertToMap).toList();
    }

    private Map<String, Object> convertToMap(MemberPresenceStatus status) {
        Map<String, Object> map = new HashMap<>();
        map.put("memberNo", status.getMemberNo());
        map.put("memberName", status.getMemberName());
        map.put("entryTime", status.getEntryTime());
        map.put("entryDeviceName", status.getEntryDeviceName());
        map.put("sessionCount", status.getSessionCount());
        return map;
    }
    
    /**
     * 安全地从Map中获取String值，支持Integer到String的转换
     */
    private String safeGetString(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) {
            return null;
        }
        if (value instanceof String) {
            return (String) value;
        }
        if (value instanceof Integer) {
            return value.toString();
        }
        if (value instanceof Long) {
            return value.toString();
        }
        // 对于其他类型，也转换为字符串
        return value.toString();
    }
} 