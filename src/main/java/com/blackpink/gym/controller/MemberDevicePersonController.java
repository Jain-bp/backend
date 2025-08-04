package com.blackpink.gym.controller;

import com.blackpink.gym.common.Result;
import com.blackpink.gym.dto.*;
import com.blackpink.gym.entity.AccessControlDevice;
import com.blackpink.gym.entity.Member;
import com.blackpink.gym.service.MqttPersonManagementService;
import com.blackpink.gym.service.AccessControlDeviceService;
import com.blackpink.gym.service.MemberService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * 会员设备人员查询控制器
 * 用于会员管理页面查询会员在设备中的同步信息
 */
@Slf4j
@RestController
@RequestMapping("/member-device-person")
@RequiredArgsConstructor
public class MemberDevicePersonController {
    
    private final MqttPersonManagementService mqttPersonManagementService;
    private final AccessControlDeviceService accessControlDeviceService;
    private final MemberService memberService;
    
    /**
     * 查询会员在所有设备中的人员信息
     * 
     * @param memberId 会员ID
     * @return 设备人员信息列表
     */
    @GetMapping("/member/{memberId}/device-sync-info")
    public Result<List<MemberDeviceSyncInfo>> getMemberDeviceSyncInfo(@PathVariable Long memberId) {
        try {
            // 1. 获取会员信息
            Member member = memberService.getMemberById(memberId);
            if (member == null) {
                return Result.error("会员不存在");
            }
            
            // 2. 获取所有启用的设备
            List<AccessControlDevice> devices = accessControlDeviceService.list().stream()
                .filter(device -> device.getEnabled() != null && device.getEnabled() == 1)
                .toList();
            
            if (devices.isEmpty()) {
                return Result.success(Collections.emptyList());
            }
            
            // 3. 并发查询每个设备中的人员信息
            List<CompletableFuture<MemberDeviceSyncInfo>> futures = new ArrayList<>();
            String personId = String.valueOf(member.getId()); // 使用会员ID作为设备人员ID
            
            for (AccessControlDevice device : devices) {
                CompletableFuture<MemberDeviceSyncInfo> future = CompletableFuture.supplyAsync(() -> {
                    try {
                        // 创建查询请求
                        MqttPersonRequest.GetPersonInfoRequest request = new MqttPersonRequest.GetPersonInfoRequest();
                        request.setPersonId(personId);
                        
                        // 发送MQTT查询请求
                        CompletableFuture<MqttMessage> mqttFuture = mqttPersonManagementService.getPersonInfo(device, request);
                        MqttMessage response = mqttFuture.get(10, TimeUnit.SECONDS); // 10秒超时
                        
                        // 构建返回信息
                        MemberDeviceSyncInfo syncInfo = new MemberDeviceSyncInfo();
                        syncInfo.setDeviceId(device.getId());
                        syncInfo.setDeviceName(device.getDeviceName());
                        syncInfo.setDeviceSerial(device.getSerialNumber());
                        syncInfo.setDeviceIp(device.getDeviceIp());
                        syncInfo.setPersonId(personId);
                        syncInfo.setMemberName(member.getName());
                        syncInfo.setMemberNumber(member.getMemberNumber());
                        
                        if (response.getCode() == 0 && response.getData() != null) {
                            // 解析设备返回的人员详细信息
                            @SuppressWarnings("unchecked")
                            Map<String, Object> data = (Map<String, Object>) response.getData();
                            
                            syncInfo.setSyncStatus("已同步");
                            syncInfo.setSyncSuccess(true);
                            syncInfo.setDevicePersonInfo(data);
                            
                            // 解析人员基本信息
                            if (data.containsKey("person")) {
                                @SuppressWarnings("unchecked")
                                Map<String, Object> personInfo = (Map<String, Object>) data.get("person");
                                syncInfo.setDevicePersonName((String) personInfo.get("name"));
                                syncInfo.setDeviceCardNo((String) personInfo.get("cardNo"));
                                syncInfo.setCreatedAt((Long) personInfo.get("createdAt"));
                            }
                            
                            // 检查是否有人脸信息
                            syncInfo.setHasFace(data.containsKey("face") || hasPersonWithFace(data));
                            
                            // 检查是否有指纹信息
                            syncInfo.setHasFinger(data.containsKey("finger") || hasPersonWithFinger(data));
                            
                            log.info("查询到会员{}在设备{}中的信息", member.getName(), device.getDeviceName());
                            
                        } else {
                            // 设备中不存在该人员或查询失败
                            syncInfo.setSyncStatus("未同步");
                            syncInfo.setSyncSuccess(false);
                            syncInfo.setHasFace(false);
                            syncInfo.setHasFinger(false);
                            syncInfo.setErrorMessage(response.getMessage());
                            
                            log.warn("会员{}在设备{}中不存在或查询失败: {}", 
                                member.getName(), device.getDeviceName(), response.getMessage());
                        }
                        
                        return syncInfo;
                        
                    } catch (Exception e) {
                        // 查询异常
                        MemberDeviceSyncInfo syncInfo = new MemberDeviceSyncInfo();
                        syncInfo.setDeviceId(device.getId());
                        syncInfo.setDeviceName(device.getDeviceName());
                        syncInfo.setDeviceSerial(device.getSerialNumber());
                        syncInfo.setDeviceIp(device.getDeviceIp());
                        syncInfo.setPersonId(personId);
                        syncInfo.setMemberName(member.getName());
                        syncInfo.setMemberNumber(member.getMemberNumber());
                        syncInfo.setSyncStatus("查询失败");
                        syncInfo.setSyncSuccess(false);
                        syncInfo.setHasFace(false);
                        syncInfo.setHasFinger(false);
                        syncInfo.setErrorMessage("查询异常: " + e.getMessage());
                        
                        log.error("查询会员{}在设备{}中的信息失败", member.getName(), device.getDeviceName(), e);
                        return syncInfo;
                    }
                });
                
                futures.add(future);
            }
            
            // 4. 等待所有查询完成
            List<MemberDeviceSyncInfo> results = new ArrayList<>();
            for (CompletableFuture<MemberDeviceSyncInfo> future : futures) {
                try {
                    MemberDeviceSyncInfo result = future.get(15, TimeUnit.SECONDS);
                    results.add(result);
                } catch (Exception e) {
                    log.error("获取设备人员信息超时", e);
                    // 添加一个失败的记录
                    MemberDeviceSyncInfo failedInfo = new MemberDeviceSyncInfo();
                    failedInfo.setSyncStatus("查询超时");
                    failedInfo.setSyncSuccess(false);
                    failedInfo.setErrorMessage("查询超时: " + e.getMessage());
                    results.add(failedInfo);
                }
            }
            
            return Result.success(results);
            
        } catch (Exception e) {
            log.error("查询会员设备同步信息失败", e);
            return Result.error("查询失败: " + e.getMessage());
        }
    }
    
    /**
     * 检查人员信息中是否包含人脸数据
     */
    private boolean hasPersonWithFace(Map<String, Object> data) {
        if (data.containsKey("person")) {
            @SuppressWarnings("unchecked")
            Map<String, Object> personInfo = (Map<String, Object>) data.get("person");
            // 可以根据实际的字段判断是否有人脸
            return personInfo != null && personInfo.containsKey("hasFace");
        }
        return false;
    }
    
    /**
     * 检查人员信息中是否包含指纹数据
     */
    private boolean hasPersonWithFinger(Map<String, Object> data) {
        if (data.containsKey("person")) {
            @SuppressWarnings("unchecked")
            Map<String, Object> personInfo = (Map<String, Object>) data.get("person");
            // 可以根据实际的字段判断是否有指纹
            return personInfo != null && personInfo.containsKey("hasFinger");
        }
        return false;
    }
    
    /**
     * 会员设备同步信息DTO
     */
    public static class MemberDeviceSyncInfo {
        private Long deviceId;
        private String deviceName;
        private String deviceSerial;
        private String deviceIp;
        private String personId;
        private String memberName;
        private String memberNumber;
        private String syncStatus; // 已同步、未同步、查询失败、查询超时
        private Boolean syncSuccess;
        private Boolean hasFace;
        private Boolean hasFinger;
        private String devicePersonName;
        private String deviceCardNo;
        private Long createdAt;
        private String errorMessage;
        private Object devicePersonInfo; // 设备返回的完整人员信息
        
        // Getters and Setters
        public Long getDeviceId() { return deviceId; }
        public void setDeviceId(Long deviceId) { this.deviceId = deviceId; }
        
        public String getDeviceName() { return deviceName; }
        public void setDeviceName(String deviceName) { this.deviceName = deviceName; }
        
        public String getDeviceSerial() { return deviceSerial; }
        public void setDeviceSerial(String deviceSerial) { this.deviceSerial = deviceSerial; }
        
        public String getDeviceIp() { return deviceIp; }
        public void setDeviceIp(String deviceIp) { this.deviceIp = deviceIp; }
        
        public String getPersonId() { return personId; }
        public void setPersonId(String personId) { this.personId = personId; }
        
        public String getMemberName() { return memberName; }
        public void setMemberName(String memberName) { this.memberName = memberName; }
        
        public String getMemberNumber() { return memberNumber; }
        public void setMemberNumber(String memberNumber) { this.memberNumber = memberNumber; }
        
        public String getSyncStatus() { return syncStatus; }
        public void setSyncStatus(String syncStatus) { this.syncStatus = syncStatus; }
        
        public Boolean getSyncSuccess() { return syncSuccess; }
        public void setSyncSuccess(Boolean syncSuccess) { this.syncSuccess = syncSuccess; }
        
        public Boolean getHasFace() { return hasFace; }
        public void setHasFace(Boolean hasFace) { this.hasFace = hasFace; }
        
        public Boolean getHasFinger() { return hasFinger; }
        public void setHasFinger(Boolean hasFinger) { this.hasFinger = hasFinger; }
        
        public String getDevicePersonName() { return devicePersonName; }
        public void setDevicePersonName(String devicePersonName) { this.devicePersonName = devicePersonName; }
        
        public String getDeviceCardNo() { return deviceCardNo; }
        public void setDeviceCardNo(String deviceCardNo) { this.deviceCardNo = deviceCardNo; }
        
        public Long getCreatedAt() { return createdAt; }
        public void setCreatedAt(Long createdAt) { this.createdAt = createdAt; }
        
        public String getErrorMessage() { return errorMessage; }
        public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
        
        public Object getDevicePersonInfo() { return devicePersonInfo; }
        public void setDevicePersonInfo(Object devicePersonInfo) { this.devicePersonInfo = devicePersonInfo; }
    }
} 