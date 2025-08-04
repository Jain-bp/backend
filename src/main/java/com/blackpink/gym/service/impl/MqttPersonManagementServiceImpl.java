package com.blackpink.gym.service.impl;

import com.blackpink.gym.dto.*;
import com.blackpink.gym.entity.AccessControlDevice;
import com.blackpink.gym.entity.Member;
import com.blackpink.gym.entity.FaceInfo;
import com.blackpink.gym.mapper.FaceInfoMapper;
import com.blackpink.gym.service.*;
import com.blackpink.gym.factory.MqttMessageFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CompletableFuture;

/**
 * MQTT人员管理服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MqttPersonManagementServiceImpl implements MqttPersonManagementService {
    
    @Lazy
    private final MqttService mqttService;
    private final MemberService memberService;
    private final MemberEntryExitService memberEntryExitService;
    private final FaceInfoMapper faceInfoMapper;
    private final ObjectMapper objectMapper;
    private final MqttMessageFactory mqttMessageFactory;
    
    @Override
    public CompletableFuture<MqttMessage> addPerson(AccessControlDevice device, MqttPersonRequest.AddPersonRequest request) {
        log.info("MQTT人员注册: 设备={}, 人员ID={}", device.getSerialNumber(), request.getPerson().getPersonId());
        
        // 改为同步执行，避免异步并发问题
        try {
            // 构建MQTT消息
            Map<String, Object> data = objectMapper.convertValue(request, Map.class);
            String messageId = UUID.randomUUID().toString().replace("-", "");
            MqttMessage mqttMessage = MqttMessage.createRequest("addPerson", messageId, data);
            
            // 发送到设备
            String topic = String.format("device/uface/%s/request", device.getSerialNumber());
            String messageJson = objectMapper.writeValueAsString(mqttMessage);
            
             log.info("准备发送MQTT消息到设备: 设备={}, 主题={}, 消息ID={}", device.getSerialNumber(), topic, messageId);
            boolean sent = mqttService.publishMessage(device, topic, messageJson);
            if (!sent) {
                log.error("MQTT消息发送失败: 设备={}, 消息ID={}", device.getSerialNumber(), messageId);
                return CompletableFuture.completedFuture(MqttMessage.createErrorResponse(messageId, 1, "发送消息失败"));
            }
            
            log.info("人员注册消息已发送到设备: {}", device.getSerialNumber());
            
            // 构建成功响应
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("person", request.getPerson());
            
            // 构建人脸注册结果
            List<MqttPersonResponse.FaceResult> faceResults = new ArrayList<>();
            if (request.getFace() != null) {
                for (MqttPersonRequest.FaceInfo face : request.getFace()) {
                    MqttPersonResponse.FaceResult faceResult = new MqttPersonResponse.FaceResult();
                    faceResult.setCode(0);
                    faceResult.setMessage("操作成功");
                    faceResult.setRegisterId(face.getRegisterId());
                    faceResult.setResult(true);
                    faceResults.add(faceResult);
                }
            }
            responseData.put("face", faceResults);
            
            // 构建指纹注册结果（如果有）
            List<MqttPersonResponse.FingerResult> fingerResults = new ArrayList<>();
            if (request.getFinger() != null) {
                for (MqttPersonRequest.FingerInfo finger : request.getFinger()) {
                    MqttPersonResponse.FingerResult fingerResult = new MqttPersonResponse.FingerResult();
                    fingerResult.setCode(0);
                    fingerResult.setMessage("操作成功");
                    fingerResult.setRegisterId(finger.getRegisterId());
                    fingerResult.setResult(true);
                    fingerResults.add(fingerResult);
                }
            }
            responseData.put("finger", fingerResults);
            responseData.put("rule", request.getRule());
            
            return CompletableFuture.completedFuture(MqttMessage.createSuccessResponse(messageId, responseData));
            
        } catch (Exception e) {
            log.error("人员注册失败", e);
            return CompletableFuture.completedFuture(MqttMessage.createErrorResponse(
                UUID.randomUUID().toString().replace("-", ""), 1, "人员注册失败: " + e.getMessage()));
        }
    }
    
    @Override
    public CompletableFuture<MqttMessage> updatePerson(AccessControlDevice device, MqttPersonRequest.UpdatePersonRequest request) {
        log.info("MQTT人员更新: 设备={}, 人员ID={}", device.getSerialNumber(), request.getPerson().getPersonId());
        
        // 改为同步执行，避免异步并发问题
        try {
            Map<String, Object> data = objectMapper.convertValue(request, Map.class);
            String messageId = UUID.randomUUID().toString().replace("-", "");
            MqttMessage mqttMessage = MqttMessage.createRequest("updatePerson", messageId, data);
            
            String topic = String.format("device/uface/%s/request", device.getSerialNumber());
            String messageJson = objectMapper.writeValueAsString(mqttMessage);
            
            log.info("准备发送MQTT更新消息到设备: 设备={}, 主题={}, 消息ID={}", device.getSerialNumber(), topic, messageId);
            boolean sent = mqttService.publishMessage(device, topic, messageJson);
            if (!sent) {
                log.error("MQTT更新消息发送失败: 设备={}, 消息ID={}", device.getSerialNumber(), messageId);
                return CompletableFuture.completedFuture(MqttMessage.createErrorResponse(messageId, 1, "发送消息失败"));
            }
            
            log.info("人员更新消息已发送到设备: {}", device.getSerialNumber());
            
            // 构建更新结果响应
            Map<String, Object> responseData = new HashMap<>();
            
            List<MqttPersonResponse.FaceResult> faceResults = new ArrayList<>();
            if (request.getFace() != null) {
                for (MqttPersonRequest.FaceInfo face : request.getFace()) {
                    MqttPersonResponse.FaceResult faceResult = new MqttPersonResponse.FaceResult();
                    faceResult.setResult(true);
                    faceResult.setRegisterId(face.getRegisterId());
                    faceResults.add(faceResult);
                }
            }
            responseData.put("face", faceResults);
            
            List<MqttPersonResponse.FingerResult> fingerResults = new ArrayList<>();
            if (request.getFinger() != null) {
                for (MqttPersonRequest.FingerInfo finger : request.getFinger()) {
                    MqttPersonResponse.FingerResult fingerResult = new MqttPersonResponse.FingerResult();
                    fingerResult.setResult(true);
                    fingerResult.setRegisterId(finger.getRegisterId());
                    fingerResults.add(fingerResult);
                }
            }
            responseData.put("finger", fingerResults);
            
            return CompletableFuture.completedFuture(MqttMessage.createSuccessResponse(messageId, responseData));
            
        } catch (Exception e) {
            log.error("人员更新失败", e);
            return CompletableFuture.completedFuture(MqttMessage.createErrorResponse(
                UUID.randomUUID().toString().replace("-", ""), 1, "人员更新失败: " + e.getMessage()));
        }
    }
    
    @Override
    public CompletableFuture<MqttMessage> deletePerson(AccessControlDevice device, MqttPersonRequest.DeletePersonRequest request) {
        log.info("MQTT人员删除: 设备={}, 人员IDs={}", device.getSerialNumber(), request.getPersonId());
        
        return CompletableFuture.supplyAsync(() -> {
            try {
                Map<String, Object> data = objectMapper.convertValue(request, Map.class);
                String messageId = UUID.randomUUID().toString().replace("-", "");
                MqttMessage mqttMessage = MqttMessage.createRequest("deletePerson", messageId, data);
                
                String topic = String.format("device/uface/%s/request", device.getSerialNumber());
                String messageJson = objectMapper.writeValueAsString(mqttMessage);
                
                boolean sent = mqttService.publishMessage(device, topic, messageJson);
                if (!sent) {
                    return MqttMessage.createErrorResponse(messageId, 1, "发送消息失败");
                }
                
                log.info("人员删除消息已发送到设备: {}", device.getSerialNumber());
                
                // 构建删除结果响应
                Map<String, Object> responseData = new HashMap<>();
                List<MqttPersonResponse.PersonResult> personResults = new ArrayList<>();
                
                for (String personId : request.getPersonId()) {
                    MqttPersonResponse.PersonResult personResult = new MqttPersonResponse.PersonResult();
                    personResult.setPersonId(personId);
                    personResult.setResult(true);
                    personResults.add(personResult);
                }
                
                responseData.put("person", personResults);
                return MqttMessage.createSuccessResponse(messageId, responseData);
                
            } catch (Exception e) {
                log.error("人员删除失败", e);
                return MqttMessage.createErrorResponse(UUID.randomUUID().toString().replace("-", ""), 1, 
                    "人员删除失败: " + e.getMessage());
            }
        });
    }
    
    @Override
    public CompletableFuture<MqttMessage> findPerson(AccessControlDevice device, MqttPersonRequest.FindPersonRequest request) {
        log.info("MQTT人员查询: 设备={}, 查询参数={}", device.getSerialNumber(), request.getName());
        
        return CompletableFuture.supplyAsync(() -> {
            try {
                Map<String, Object> data = objectMapper.convertValue(request, Map.class);
                String messageId = UUID.randomUUID().toString().replace("-", "");
                MqttMessage mqttMessage = MqttMessage.createRequest("findPerson", messageId, data);
                
                String topic = String.format("device/uface/%s/request", device.getSerialNumber());
                String messageJson = objectMapper.writeValueAsString(mqttMessage);
                
                boolean sent = mqttService.publishMessage(device, topic, messageJson);
                if (!sent) {
                    return MqttMessage.createErrorResponse(messageId, 1, "发送消息失败");
                }
                
                log.info("人员查询消息已发送到设备: {}", device.getSerialNumber());
                
                // 这里应该等待设备的实际响应，暂时返回模拟数据
                Map<String, Object> responseData = new HashMap<>();
                responseData.put("total", 0);
                responseData.put("list", new ArrayList<>());
                
                return MqttMessage.createSuccessResponse(messageId, responseData);
                
            } catch (Exception e) {
                log.error("人员查询失败", e);
                return MqttMessage.createErrorResponse(UUID.randomUUID().toString().replace("-", ""), 1, 
                    "人员查询失败: " + e.getMessage());
            }
        });
    }
    
    @Override
    public CompletableFuture<MqttMessage> getPersonInfo(AccessControlDevice device, MqttPersonRequest.GetPersonInfoRequest request) {
        log.info("MQTT获取人员详细信息: 设备={}, 人员ID={}", device.getSerialNumber(), request.getPersonId());
        
        return CompletableFuture.supplyAsync(() -> {
            try {
                Map<String, Object> data = objectMapper.convertValue(request, Map.class);
                String messageId = UUID.randomUUID().toString().replace("-", "");
                MqttMessage mqttMessage = MqttMessage.createRequest("getPersonInfo", messageId, data);
                
                String topic = String.format("device/uface/%s/request", device.getSerialNumber());
                String messageJson = objectMapper.writeValueAsString(mqttMessage);
                
                boolean sent = mqttService.publishMessage(device, topic, messageJson);
                if (!sent) {
                    return MqttMessage.createErrorResponse(messageId, 1, "发送消息失败");
                }
                
                log.info("获取人员详细信息消息已发送到设备: {}", device.getSerialNumber());
                
                // TODO: 实际项目中应该等待设备响应
                Map<String, Object> responseData = new HashMap<>();
                return MqttMessage.createSuccessResponse(messageId, responseData);
                
            } catch (Exception e) {
                log.error("获取人员详细信息失败", e);
                return MqttMessage.createErrorResponse(UUID.randomUUID().toString().replace("-", ""), 1, 
                    "获取人员详细信息失败: " + e.getMessage());
            }
        });
    }
    
    @Override
    public MqttMessage handleIdentifyRecordPush(AccessControlDevice device, MqttIdentifyRecord.PushIdentifyRecordRequest record) {
        log.info("处理识别记录推送: 设备={}, 人员ID={}, 识别结果={}", 
            device.getSerialNumber(), record.getPersonId(), record.getResult());
        
        try {
            // 验证识别记录数据
            if (record.getPersonId() == null || record.getResult() == null) {
                log.warn("识别记录数据不完整");
                return mqttMessageFactory.createDeviceErrorResponse(UUID.randomUUID().toString().replace("-", ""), 1, "数据不完整");
            }
            
            // 跳过陌生人和识别失败的记录
            if ("STRANGER".equals(record.getPersonId()) || "STRANGERBABY".equals(record.getPersonId())) {
                log.info("跳过陌生人识别记录");
                return mqttMessageFactory.createDeviceSuccessResponse(UUID.randomUUID().toString().replace("-", ""));
            }
            
            // 处理识别成功的记录
            if (record.getResult() == 0) { // 0表示识别成功
                try {
                    // 构建回调数据用于进出场处理
                    Map<String, Object> callbackData = new HashMap<>();
                    callbackData.put("deviceKey", device.getSerialNumber());
                    callbackData.put("personId", record.getPersonId());
                    callbackData.put("identifyType", record.getType() != null ? record.getType().toString() : "face");
                    callbackData.put("identifyResult", "SUCCESS");
                    callbackData.put("deviceIp", device.getDeviceIp());
                    callbackData.put("time", record.getCreateAt() != null ? record.getCreateAt().toString() : String.valueOf(System.currentTimeMillis()));
                    callbackData.put("type", record.getType());
                    callbackData.put("result", record.getResult());
                    callbackData.put("recordId", record.getRecordId());
                    callbackData.put("name", record.getName());
                    callbackData.put("cardNo", record.getCardNo());
                    callbackData.put("failType", record.getFailType());
                    callbackData.put("multiple", record.getMultiple());
                    
                    // 添加现场照片信息
                    if (record.getSpotContent() != null && record.getSpotContent().getSpotImage() != null) {
                        callbackData.put("spotImage", record.getSpotContent().getSpotImage());
                    }
                    
                    // 调用会员进出场处理服务
                    memberEntryExitService.handleIdentifyCallback(callbackData);
                    
                    log.info("识别记录处理完成: 人员ID={}, 设备={}", record.getPersonId(), device.getSerialNumber());
                    
                } catch (Exception e) {
                    log.error("处理识别记录业务逻辑失败: 人员ID={}, 设备={}", 
                        record.getPersonId(), device.getSerialNumber(), e);
                    
                    // 即使业务处理失败，也返回成功响应给设备，避免设备重复发送
                    log.warn("业务处理失败但仍返回成功响应给设备，避免重复发送");
                }
            } else {
                log.info("识别失败记录: 人员ID={}, 失败类型={}", record.getPersonId(), record.getFailType());
            }
            
            // 返回标准设备成功响应
            return mqttMessageFactory.createDeviceSuccessResponse(UUID.randomUUID().toString().replace("-", ""));
            
        } catch (Exception e) {
            log.error("处理识别记录推送失败", e);
            return mqttMessageFactory.createDeviceErrorResponse(UUID.randomUUID().toString().replace("-", ""), 1, 
                "处理识别记录失败: " + e.getMessage());
        }
    }
    
    @Override
    public MqttPersonRequest.AddPersonRequest convertMemberToMqttPerson(Long memberId, boolean includeImage) {
        try {
            Member member = memberService.getMemberById(memberId);
            if (member == null) {
                throw new RuntimeException("会员不存在: " + memberId);
            }
            
            MqttPersonRequest.AddPersonRequest request = new MqttPersonRequest.AddPersonRequest();
            
            // 设置人员基本信息
            MqttPersonRequest.PersonInfo personInfo = new MqttPersonRequest.PersonInfo();
            personInfo.setPersonId(String.valueOf(member.getId())); // 使用会员ID作为设备人员ID
            personInfo.setName(member.getName());
            personInfo.setCardNo(member.getMemberNumber()); // 会员号作为卡号
            personInfo.setIdNumber(member.getIdCard());
            personInfo.setIdCardType("身份证");
            
            request.setPerson(personInfo);
            
            // 设置人脸信息 - 从数据库中获取
            if (includeImage) {
                try {
                    FaceInfo faceInfo = faceInfoMapper.selectByMemberId(member.getId());
                    if (faceInfo != null && faceInfo.getFaceImagePath() != null && !faceInfo.getFaceImagePath().isEmpty()) {
                        List<MqttPersonRequest.FaceInfo> faceList = new ArrayList<>();
                        MqttPersonRequest.FaceInfo mqttFaceInfo = new MqttPersonRequest.FaceInfo();
                        mqttFaceInfo.setImage(faceInfo.getFaceImagePath()); // 数据库中存储的base64
                        mqttFaceInfo.setRegisterId("face_" + member.getId()); // 使用会员ID作为注册ID
                        faceList.add(mqttFaceInfo);
                        request.setFace(faceList);
                    }
                } catch (Exception e) {
                    log.warn("获取会员{}人脸信息失败: {}", member.getId(), e.getMessage());
                }
            }
            
            // 设置读头规则信息：根据是否有人脸信息设置不同的读头模式
            List<MqttPersonRequest.RuleInfo> ruleList = new ArrayList<>();
            MqttPersonRequest.RuleInfo ruleInfo = new MqttPersonRequest.RuleInfo();
            
            MqttPersonRequest.ReaderRule readerRule = new MqttPersonRequest.ReaderRule();
            readerRule.setRuleId("default");
            readerRule.setPermit("11"); // 默认权限
            
            // 检查会员是否有人脸信息，设置对应的读头模式
            boolean hasFaceInfo = false;
            try {
                FaceInfo faceInfo = faceInfoMapper.selectByMemberId(member.getId());
                hasFaceInfo = (faceInfo != null && faceInfo.getFaceImagePath() != null && !faceInfo.getFaceImagePath().isEmpty());
            } catch (Exception e) {
                log.warn("检查会员{}人脸信息时发生异常: {}", member.getId(), e.getMessage());
            }
            
            if (hasFaceInfo) {
                // 有人脸信息：读头规则为人脸且仅有人脸规则（人脸定义为0）
                readerRule.setRuleId("0");
                readerRule.setName("人脸识别");
                readerRule.setRemark("仅限人脸识别通行");
                log.info("为会员{}设置人脸识别读头规则 (ruleId=0)", member.getId());
            } else {
                // 没有人脸信息：默认创建二维码读头规则（二维码定义为4）
                readerRule.setRuleId("4");
                readerRule.setName("二维码识别");
                readerRule.setRemark("仅限二维码识别通行");
                log.info("为会员{}设置二维码识别读头规则 (ruleId=4)", member.getId());
            }
            
            MqttPersonRequest.TimezoneRule timezoneRule = new MqttPersonRequest.TimezoneRule();
            timezoneRule.setRuleId("default");
            
            ruleInfo.setReaderRule(readerRule);
            ruleInfo.setTimezoneRule(timezoneRule);
            ruleList.add(ruleInfo);
            
            request.setRule(ruleList);
            
            return request;
            
        } catch (Exception e) {
            log.error("转换会员信息为MQTT人员信息失败", e);
            throw new RuntimeException("转换会员信息失败: " + e.getMessage());
        }
    }
    
    @Override
    public CompletableFuture<Boolean> batchSyncMembersToDevice(AccessControlDevice device, List<Long> memberIds) {
        log.info("批量同步会员到设备: 设备={}, 会员数量={}", device.getSerialNumber(), memberIds.size());
        
        return CompletableFuture.supplyAsync(() -> {
            try {
                int successCount = 0;
                int failCount = 0;
                
                for (Long memberId : memberIds) {
                    try {
                        MqttPersonRequest.AddPersonRequest personRequest = convertMemberToMqttPerson(memberId, true);
                        CompletableFuture<MqttMessage> result = addPerson(device, personRequest);
                        
                        // 等待结果（实际项目中可能需要更好的异步处理）
                        MqttMessage response = result.get();
                        if (response.getCode() == 0) {
                            successCount++;
                        } else {
                            failCount++;
                        }
                        
                        // 避免频繁发送，添加延迟
                        Thread.sleep(100);
                        
                    } catch (Exception e) {
                        log.error("同步会员{}到设备失败", memberId, e);
                        failCount++;
                    }
                }
                
                log.info("批量同步完成: 成功={}, 失败={}", successCount, failCount);
                return successCount > 0;
                
            } catch (Exception e) {
                log.error("批量同步会员到设备失败", e);
                return false;
            }
        });
    }
} 