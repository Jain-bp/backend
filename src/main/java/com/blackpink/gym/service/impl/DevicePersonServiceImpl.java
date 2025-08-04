package com.blackpink.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.blackpink.gym.entity.AccessControlDevice;
import com.blackpink.gym.entity.DevicePerson;
import com.blackpink.gym.entity.Member;
import com.blackpink.gym.mapper.AccessControlDeviceMapper;
import com.blackpink.gym.mapper.DevicePersonMapper;
import com.blackpink.gym.mapper.MemberMapper;
import com.blackpink.gym.service.DevicePersonService;
import com.blackpink.gym.service.FaceRecognitionService;
import com.blackpink.gym.service.MqttService;
import com.blackpink.gym.service.MqttPersonManagementService;
import com.blackpink.gym.dto.DeviceApiResponse;
import com.blackpink.gym.dto.MqttMessage;
import com.blackpink.gym.dto.MqttPersonRequest;
import com.blackpink.gym.utils.DeviceApiUtils;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.multipart.MultipartFile;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import java.util.concurrent.CompletableFuture;

/**
 * 设备人员管理服务实现类
 * 基于会员-设备关联的人员管理，使用member_no关联会员和设备人员
 */
@Slf4j
@Service
public class DevicePersonServiceImpl extends ServiceImpl<DevicePersonMapper, DevicePerson> implements DevicePersonService {

    @Autowired
    private DevicePersonMapper devicePersonMapper;

    @Autowired
    private MemberMapper memberMapper;

    @Autowired
    private AccessControlDeviceMapper accessControlDeviceMapper;

        @Autowired
    private RestTemplate restTemplate;
    
    @Autowired
    private FaceRecognitionService faceRecognitionService;
    
    @Autowired
    private MqttService mqttService;
    
    @Autowired
    @Lazy
    private MqttPersonManagementService mqttPersonManagementService;
    
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 清理Base64数据，确保返回纯base64编码（移除data URL前缀）
     * @param base64Data 可能包含data URL前缀的base64数据
     * @return 纯base64编码字符串
     */
    private String cleanBase64Data(String base64Data) {
        if (base64Data == null || base64Data.isEmpty()) {
            return base64Data;
        }
        
        // 如果包含data URL前缀，移除它
        if (base64Data.startsWith("data:image/")) {
            int commaIndex = base64Data.indexOf(",");
            if (commaIndex != -1) {
                return base64Data.substring(commaIndex + 1);
            }
        }
        
        return base64Data;
    }

    /**
     * 照片注册API - 新的设备API格式
     * @param deviceUrl 设备URL
     * @param params 请求参数
     * @return 注册结果
     */
    private Object registerFaceToDevice(String deviceUrl, Map<String, Object> params) {
        try {
            log.info("向设备注册照片: {}", deviceUrl);
            
            // 构建表单数据
            MultiValueMap<String, Object> formData = new LinkedMultiValueMap<>();
            
            // 添加设备密码
            if (params.containsKey("pass")) {
                formData.add("pass", params.get("pass").toString());
            }
            
            // 添加人员ID
            if (params.containsKey("personId")) {
                formData.add("personId", params.get("personId").toString());
            }
            
            // 添加照片ID
            if (params.containsKey("faceId")) {
                formData.add("faceId", params.get("faceId").toString());
            }
            
            // 添加base64数据（确保是纯base64）
            if (params.containsKey("base64")) {
                String base64Data = cleanBase64Data(params.get("base64").toString());
                formData.add("base64", base64Data);
            }
            
            // 添加检测模式
            if (params.containsKey("isEasyWay")) {
                formData.add("isEasyWay", params.get("isEasyWay").toString());
            } else {
                formData.add("isEasyWay", "false"); // 默认严格检测
            }
            
            // 添加人像框位置（如果有）
            if (params.containsKey("bbox")) {
                formData.add("bbox", params.get("bbox").toString());
            }
            
            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            
            HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(formData, headers);
            
            // 发送POST请求
            ResponseEntity<Object> response = restTemplate.postForEntity(deviceUrl, request, Object.class);
            
            if (response.getStatusCode() == HttpStatus.OK) {
                log.info("照片注册成功，响应: {}", response.getBody());
                return response.getBody();
            } else {
                log.error("照片注册失败: {}", response.getStatusCode());
                throw new RuntimeException("照片注册失败");
            }
        } catch (Exception e) {
            log.error("照片注册异常: {}", e.getMessage(), e);
            throw new RuntimeException("照片注册异常: " + e.getMessage());
        }
    }

    // ==================== 新增：会员-设备关联方法实现 ====================

    @Override
    public IPage<Map<String, Object>> getMemberDeviceIntegratedList(int page, int size, Long deviceId, 
                                                                   String memberName, String memberNumber, 
                                                                   Integer faceBindingStatus) {
        Page<Map<String, Object>> pageObj = new Page<>(page, size);
        
        try {
            // 查询会员列表
            List<Member> members = memberMapper.selectList(null);
            
            // 过滤会员
            if (StringUtils.hasText(memberName)) {
                members = members.stream()
                    .filter(m -> m.getName().contains(memberName))
                    .collect(Collectors.toList());
            }
            if (StringUtils.hasText(memberNumber)) {
                members = members.stream()
                    .filter(m -> m.getMemberNumber().contains(memberNumber))
                    .collect(Collectors.toList());
            }
            
            // 转换为整合数据
            List<Map<String, Object>> resultList = new ArrayList<>();
            for (Member member : members) {
                Map<String, Object> memberInfo = buildMemberDeviceInfo(member, deviceId);
                
                // 按人脸绑定状态过滤
                if (faceBindingStatus != null) {
                    Integer status = (Integer) memberInfo.get("faceBindingStatus");
                    if (!faceBindingStatus.equals(status)) {
                        continue;
                    }
                }
                
                resultList.add(memberInfo);
            }
            
            // 分页处理
            int start = (page - 1) * size;
            int end = Math.min(start + size, resultList.size());
            List<Map<String, Object>> pageData = resultList.subList(start, end);
            
            pageObj.setRecords(pageData);
            pageObj.setTotal(resultList.size());
            pageObj.setCurrent(page);
            pageObj.setSize(size);
            
            return pageObj;
            
        } catch (Exception e) {
            log.error("获取会员设备整合列表失败", e);
            throw new RuntimeException("获取会员设备整合列表失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public String bindFaceAndRegisterToDevice(Long memberId, Long deviceId, String faceImageData, 
                                             Map<String, Object> permissions) {
        try {
            // 获取会员信息
            Member member = memberMapper.selectById(memberId);
            if (member == null) {
                throw new RuntimeException("会员不存在");
            }
            
            // 获取设备信息
            AccessControlDevice device = accessControlDeviceMapper.selectById(deviceId);
            if (device == null) {
                throw new RuntimeException("设备不存在");
            }
            
            // 统一使用memberId作为设备人员ID
            String devicePersonId = String.valueOf(memberId);
            
            // 1. 先保存到数据库（如果有人脸数据且数据库中不存在）
            if (StringUtils.hasText(faceImageData)) {
                try {
                    // 检查是否已存在人脸信息
                    String existingFaceBase64 = faceRecognitionService.getMemberFaceBase64(memberId);
                    if (existingFaceBase64 == null) {
                        log.info("会员{}尚未绑定人脸，将保存到数据库", memberId);
                        // 注意：这里只是标记需要保存，实际保存逻辑可以后续完善
                        // 现在先专注于设备同步逻辑的统一
                    }
                } catch (Exception e) {
                    log.warn("检查人脸信息失败: {}", e.getMessage());
                    // 不影响设备注册流程
                }
            }
            
            // 2. 更新会员的人脸绑定状态
            member.setFaceBindingStatus(1); // 已绑定
            memberMapper.updateById(member);
            
            // 3. 记录绑定历史
            recordFaceBindingHistory(memberId, deviceId, "人脸绑定", 1);
            
            // 4. 统一使用MQTT人员注册到指定设备
            String resultMessage = "人脸绑定成功";
            
            // 如果有人脸数据，使用MQTT人员注册
            if (StringUtils.hasText(faceImageData)) {
                try {
                    // 检查会员是否已经在设备中存在，决定使用注册还是更新
                    boolean isUpdate = member.getFaceBindingStatus() != null && member.getFaceBindingStatus() == 1;
                    
                    // 构建MQTT人员请求
                    if (isUpdate) {
                        // 使用MQTT人员更新
                        MqttPersonRequest.UpdatePersonRequest updateRequest = new MqttPersonRequest.UpdatePersonRequest();
                        MqttPersonRequest.PersonInfo personInfo = new MqttPersonRequest.PersonInfo();
                        personInfo.setPersonId(String.valueOf(member.getId()));
                        personInfo.setName(member.getName());
                        personInfo.setCardNo(member.getMemberNumber());
                        updateRequest.setPerson(personInfo);
                        
                        // 设置人脸信息
                        MqttPersonRequest.FaceInfo faceInfo = new MqttPersonRequest.FaceInfo();
                        faceInfo.setRegisterId("face_" + member.getId());
                        faceInfo.setImage(cleanBase64Data(faceImageData));
                        updateRequest.setFace(List.of(faceInfo));
                        
                        CompletableFuture<MqttMessage> future = mqttPersonManagementService.updatePerson(device, updateRequest);
                        
                        // 等待结果
                        MqttMessage response = future.get();
                        if (response.getCode() == 0) {
                            log.info("MQTT人员更新到设备成功，会员: {}, 设备: {}", member.getName(), device.getDeviceName());
                            resultMessage = "人脸绑定并通过MQTT更新到设备成功";
                        } else {
                            log.warn("MQTT人员更新到设备失败，会员: {}, 设备: {}, 错误: {}", 
                                    member.getName(), device.getDeviceName(), response.getMessage());
                            resultMessage = "人脸绑定成功，但MQTT更新到设备失败: " + response.getMessage();
                        }
                    } else {
                        // 使用MQTT人员注册
                        MqttPersonRequest.AddPersonRequest addRequest = mqttPersonManagementService.convertMemberToMqttPerson(member.getId(), false);
                        
                        // 手动设置人脸信息（因为convertMemberToMqttPerson可能无法获取到刚上传的图片）
                        MqttPersonRequest.FaceInfo faceInfo = new MqttPersonRequest.FaceInfo();
                        faceInfo.setRegisterId("face_" + member.getId());
                        faceInfo.setImage(cleanBase64Data(faceImageData));
                        addRequest.setFace(List.of(faceInfo));
                        
                        CompletableFuture<MqttMessage> future = mqttPersonManagementService.addPerson(device, addRequest);
                        
                        // 等待结果
                        MqttMessage response = future.get();
                        if (response.getCode() == 0) {
                            log.info("MQTT人员注册到设备成功，会员: {}, 设备: {}", member.getName(), device.getDeviceName());
                            resultMessage = "人脸绑定并通过MQTT注册到设备成功";
                        } else {
                            log.warn("MQTT人员注册到设备失败，会员: {}, 设备: {}, 错误: {}", 
                                    member.getName(), device.getDeviceName(), response.getMessage());
                            resultMessage = "人脸绑定成功，但MQTT注册到设备失败: " + response.getMessage();
                        }
                    }
                } catch (Exception e) {
                    log.error("MQTT同步到设备异常，会员: {}, 设备: {}", member.getName(), device.getDeviceName(), e);
                    resultMessage = "人脸绑定成功，但MQTT同步到设备异常: " + e.getMessage();
                }
            }
            
            return resultMessage;
            
        } catch (Exception e) {
            log.error("人脸绑定失败", e);
            throw new RuntimeException("人脸绑定失败: " + e.getMessage());
        }
    }



    @Override
    @Transactional
    public String unregisterMemberFromDevice(Long memberId, Long deviceId) {
        try {
            // 获取会员信息
            Member member = memberMapper.selectById(memberId);
            if (member == null) {
                throw new RuntimeException("会员不存在");
            }
            
            // 获取设备信息
            AccessControlDevice device = accessControlDeviceMapper.selectById(deviceId);
            if (device == null) {
                throw new RuntimeException("设备不存在");
            }
            
            // 使用member_no作为设备人员ID
            String devicePersonId = member.getMemberNumber();
            
            // 构建设备API URL
            String deviceUrl = "http://" + device.getDeviceIp() + ":" + device.getDevicePort() + "/person/delete";
            
            // 构建请求参数
            Map<String, Object> params = new HashMap<>();
            params.put("pass", device.getDevicePassword());
            params.put("id", devicePersonId);
            
            // 调用设备API
            Object result = deletePersonFromDevice(deviceUrl, params);
            
            // 更新会员的人脸绑定状态
            member.setFaceBindingStatus(0); // 未绑定
            memberMapper.updateById(member);
            
            // 记录注销历史
            recordFaceBindingHistory(memberId, deviceId, "从设备注销", 0);
            
            return "从设备注销成功";
            
        } catch (Exception e) {
            log.error("从设备注销会员失败", e);
            throw new RuntimeException("从设备注销会员失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Map<String, Object> batchRegisterMembersToDevice(List<Long> memberIds, Long deviceId, 
                                                           Map<String, Object> defaultPermissions) {
        Map<String, Object> result = new HashMap<>();
        int successCount = 0;
        int failedCount = 0;
        List<String> errorMessages = new ArrayList<>();
        
        for (Long memberId : memberIds) {
            try {
                bindFaceAndRegisterToDevice(memberId, deviceId, null, defaultPermissions);
                successCount++;
            } catch (Exception e) {
                failedCount++;
                errorMessages.add("会员ID " + memberId + ": " + e.getMessage());
            }
        }
        
        result.put("success", successCount);
        result.put("failed", failedCount);
        result.put("errors", errorMessages);
        
        return result;
    }

    @Override
    @Transactional
    public String syncMemberInfoToDevice(Long memberId, Long deviceId) {
        try {
            // 获取会员信息
            Member member = memberMapper.selectById(memberId);
            if (member == null) {
                throw new RuntimeException("会员不存在");
            }
            
            // 检查会员是否已在设备中注册
            Map<String, Object> registrationStatus = getMemberDeviceRegistrationStatus(memberId, deviceId);
            boolean isRegistered = (Boolean) registrationStatus.get("isRegistered");
            
            // 获取人脸数据
            String faceBase64 = faceRecognitionService.getMemberFaceBase64(memberId);
            // 统一使用bindFaceAndRegisterToDevice方法，它会自动判断是注册还是更新
            return bindFaceAndRegisterToDevice(memberId, deviceId, faceBase64, null);
            
        } catch (Exception e) {
            log.error("同步会员信息到设备失败", e);
            throw new RuntimeException("同步会员信息到设备失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getMemberDeviceRegistrationStatus(Long memberId, Long deviceId) {
        Map<String, Object> status = new HashMap<>();
        
        try {
            // 获取会员信息
            Member member = memberMapper.selectById(memberId);
            if (member == null) {
                status.put("isRegistered", false);
                status.put("error", "会员不存在");
                return status;
            }
            
            // 获取设备信息
            AccessControlDevice device = accessControlDeviceMapper.selectById(deviceId);
            if (device == null) {
                status.put("isRegistered", false);
                status.put("error", "设备不存在");
                return status;
            }
            
            // 查询设备中是否存在该会员
            String devicePersonId = member.getMemberNumber();
            Map<String, Object> deviceResult = queryPersonFromDevice(deviceId, devicePersonId);
            
            // 处理设备查询结果
            boolean isRegistered = false;
            String deviceError = null;
            
            if (deviceResult.get("success") != null && (Boolean) deviceResult.get("success")) {
                // 设备查询成功
                Object deviceData = deviceResult.get("data");
                if (deviceData != null) {
                    // 进一步解析设备返回的数据
                    if (deviceData instanceof Map) {
                        Map<String, Object> deviceResponse = (Map<String, Object>) deviceData;
                        String code = (String) deviceResponse.get("code");
                        Boolean success = (Boolean) deviceResponse.get("success");
                        
                        if ("LAN_EXP-3009".equals(code) || (success != null && !success)) {
                            // 设备返回人员不存在
                            isRegistered = false;
                            deviceError = (String) deviceResponse.get("msg");
                            
                            // 如果数据库中显示已绑定，但设备中不存在，则更新数据库状态
                            if (member.getFaceBindingStatus() != null && member.getFaceBindingStatus() == 1) {
                                log.warn("检测到状态不一致：会员{}在数据库中显示已绑定，但设备中不存在，正在修复状态", member.getName());
                                member.setFaceBindingStatus(0); // 重置为未绑定
                                memberMapper.updateById(member);
                                log.info("已修复会员{}的人脸绑定状态", member.getName());
                            }
                        } else if (success != null && success) {
                            // 设备中确实存在该人员
                            isRegistered = true;
                        } else {
                            // 其他错误情况
                            isRegistered = false;
                            deviceError = (String) deviceResponse.get("msg");
                        }
                    } else {
                        // 有数据返回但格式不是预期的Map，认为已注册
                        isRegistered = true;
                    }
                } else {
                    // 无数据返回，认为未注册
                    isRegistered = false;
                }
            } else {
                // 设备查询失败
                isRegistered = false;
                deviceError = (String) deviceResult.get("message");
            }
            
            status.put("isRegistered", isRegistered);
            status.put("devicePersonId", devicePersonId);
            status.put("memberInfo", buildMemberBasicInfo(member));
            
            if (isRegistered && deviceResult.get("data") != null) {
                status.put("devicePersonInfo", deviceResult.get("data"));
            }
            
            if (deviceError != null) {
                status.put("deviceError", deviceError);
            }
            
            return status;
            
        } catch (Exception e) {
            log.error("获取会员设备注册状态失败", e);
            status.put("isRegistered", false);
            status.put("error", e.getMessage());
            return status;
        }
    }

    @Override
    public List<Map<String, Object>> getRegisteredMembersInDevice(Long deviceId) {
        List<Map<String, Object>> result = new ArrayList<>();
        
        try {
            // 获取设备中的所有人员
            List<Map<String, Object>> devicePersons = getDevicePersonListFromDevice(deviceId);
            
            // 遍历设备人员，查找对应的会员
            for (Map<String, Object> devicePerson : devicePersons) {
                String personId = (String) devicePerson.get("id");
                
                // 根据member_no查找会员
                Member member = memberMapper.selectByMemberNumber(personId);
                if (member != null) {
                    Map<String, Object> memberInfo = buildMemberBasicInfo(member);
                    memberInfo.put("devicePersonInfo", devicePerson);
                    result.add(memberInfo);
                }
            }
            
            return result;
            
        } catch (Exception e) {
            log.error("获取设备已注册会员失败", e);
            throw new RuntimeException("获取设备已注册会员失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> checkMemberSyncStatus(Long memberId, Long deviceId) {
        Map<String, Object> syncStatus = new HashMap<>();
        
        try {
            // 获取会员信息
            Member member = memberMapper.selectById(memberId);
            if (member == null) {
                syncStatus.put("needSync", false);
                syncStatus.put("error", "会员不存在");
                return syncStatus;
            }
            
            // 获取设备注册状态
            Map<String, Object> registrationStatus = getMemberDeviceRegistrationStatus(memberId, deviceId);
            boolean isRegistered = (Boolean) registrationStatus.get("isRegistered");
            
            if (!isRegistered) {
                syncStatus.put("needSync", true);
                syncStatus.put("reason", "会员未在设备中注册");
                return syncStatus;
            }
            
            // 检查信息是否一致
            Map<String, Object> devicePersonInfo = (Map<String, Object>) registrationStatus.get("devicePersonInfo");
            boolean needSync = false;
            List<String> differences = new ArrayList<>();
            
            // 比较姓名
            if (!member.getName().equals(devicePersonInfo.get("name"))) {
                needSync = true;
                differences.add("姓名不一致");
            }
            
            // 比较电话
            if (!member.getPhone().equals(devicePersonInfo.get("phone"))) {
                needSync = true;
                differences.add("电话不一致");
            }
            
            // 比较身份证
            if (!member.getIdCard().equals(devicePersonInfo.get("ic_number"))) {
                needSync = true;
                differences.add("身份证不一致");
            }
            
            syncStatus.put("needSync", needSync);
            syncStatus.put("differences", differences);
            
            return syncStatus;
            
        } catch (Exception e) {
            log.error("检查会员同步状态失败", e);
            syncStatus.put("needSync", false);
            syncStatus.put("error", e.getMessage());
            return syncStatus;
        }
    }

    @Override
    public List<Map<String, Object>> getMemberFaceBindingHistory(Long memberId) {
        // 这里应该从数据库查询历史记录，暂时返回空列表
        // 实际应该有一个专门的历史记录表
        return new ArrayList<>();
    }

    @Override
    @Transactional
    public String updateMemberDevicePermissions(Long memberId, Long deviceId, Map<String, Object> permissions) {
        try {
            // 获取会员信息
            Member member = memberMapper.selectById(memberId);
            if (member == null) {
                throw new RuntimeException("会员不存在");
            }
            
            // 获取设备信息
            AccessControlDevice device = accessControlDeviceMapper.selectById(deviceId);
            if (device == null) {
                throw new RuntimeException("设备不存在");
            }
            
            // 统一使用memberId作为设备人员ID
            String devicePersonId = String.valueOf(memberId);
            
            // 构建人员信息（按照设备API文档格式）
            Map<String, Object> personInfo = new HashMap<>();
            personInfo.put("id", devicePersonId);
            personInfo.put("name", member.getName());
            personInfo.put("idcardNum", member.getMemberNumber()); // 使用会员卡号
            personInfo.put("iDNumber", member.getIdCard() != null ? member.getIdCard() : ""); // 身份证号
            personInfo.put("phone", member.getPhone() != null ? member.getPhone() : "");
            personInfo.put("tag", "健身房会员");
            personInfo.put("password", ""); // 密码可以为空
            personInfo.put("qrCode", ""); // 二维码可以为空
            
            // 设置默认验证权限
            personInfo.put("facePermission", 2); // 默认开启人脸验证
            personInfo.put("idCardPermission", 2); // 默认开启刷卡验证
            personInfo.put("iDNumberPermission", 2); // 默认开启身份证验证
            personInfo.put("passwordPermission", 1); // 默认关闭密码验证
            personInfo.put("fingerPermission", 1); // 默认关闭指纹验证
            personInfo.put("qrCodePermission", 1); // 默认关闭二维码验证
            personInfo.put("faceAndCardPermission", 1); // 默认关闭人脸+卡验证
            personInfo.put("cardAndPasswordPermission", 1); // 默认关闭卡+密码验证
            personInfo.put("faceAndQrCodePermission", 1); // 默认关闭人脸+二维码验证
            personInfo.put("faceAndFingerPermission", 1); // 默认关闭人脸+指纹验证
            personInfo.put("role", 0); // 长期人员
            personInfo.put("scheduleId", ""); // 计划表ID可以为空
            
            // 映射前端权限参数
            Map<String, Object> mappedPermissions = mapFrontendPermissions(permissions);
            
            // 如果传入了权限参数，覆盖默认权限
            if (mappedPermissions != null && !mappedPermissions.isEmpty()) {
                for (Map.Entry<String, Object> entry : mappedPermissions.entrySet()) {
                    personInfo.put(entry.getKey(), entry.getValue());
                }
            }
            
            // 构建设备API URL
            String deviceUrl = "http://" + device.getDeviceIp() + ":" + device.getDevicePort() + "/person/update";
            
            // 构建请求参数
            Map<String, Object> params = new HashMap<>();
            params.put("pass", device.getDevicePassword());
            params.put("person", personInfo);
            
            // 调用设备API
            Object result = updatePersonToDevice(deviceUrl, params);
            
            return "更新会员设备权限成功";
            
        } catch (Exception e) {
            log.error("更新会员设备权限失败", e);
            throw new RuntimeException("更新会员设备权限失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getMemberDeviceStatistics(Long deviceId) {
        Map<String, Object> statistics = new HashMap<>();
        
        try {
            // 获取会员总数
            long totalMembersLong = memberMapper.selectCount(null);
            int totalMembers = (int) totalMembersLong;
            statistics.put("totalMembers", totalMembers);
            
            // 获取已绑定人脸的会员数
            int boundMembers = memberMapper.selectCountByFaceBindingStatus(1);
            statistics.put("boundMembers", boundMembers);
            
            // 获取未绑定人脸的会员数
            int unboundMembers = totalMembers - boundMembers;
            statistics.put("unboundMembers", unboundMembers);
            
            if (deviceId != null) {
                // 获取设备中注册的会员数
                List<Map<String, Object>> registeredMembers = getRegisteredMembersInDevice(deviceId);
                statistics.put("registeredInDevice", registeredMembers.size());
                
                // 获取未在设备中注册的会员数
                statistics.put("notRegisteredInDevice", totalMembers - registeredMembers.size());
            }
            
            return statistics;
            
        } catch (Exception e) {
            log.error("获取会员设备统计信息失败", e);
            throw new RuntimeException("获取会员设备统计信息失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> queryPersonFromDevice(Long deviceId, String personId) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 获取设备信息
            AccessControlDevice device = accessControlDeviceMapper.selectById(deviceId);
            if (device == null) {
                result.put("success", false);
                result.put("message", "设备不存在");
                return result;
            }
            
            // 构建设备API URL
            String deviceUrl = "http://" + device.getDeviceIp() + ":" + device.getDevicePort() + "/person/find";
            
            // 构建请求参数
            Map<String, Object> params = new HashMap<>();
            params.put("pass", device.getDevicePassword());
            params.put("id", personId != null ? personId : "-1");
            
            // 调用设备API
            Object deviceResult = queryPersonFromDeviceInternal(deviceUrl, params);
            
            result.put("success", true);
            result.put("data", deviceResult);
            
            return result;
            
        } catch (Exception e) {
            log.error("从设备查询人员失败", e);
            result.put("success", false);
            result.put("message", e.getMessage());
            return result;
        }
    }

    @Override
    public List<Map<String, Object>> getDevicePersonListFromDevice(Long deviceId) {
        try {
            // 获取设备信息
            AccessControlDevice device = accessControlDeviceMapper.selectById(deviceId);
            if (device == null) {
                throw new RuntimeException("设备不存在");
            }
            
            // 构建设备API URL
            String deviceUrl = "http://" + device.getDeviceIp() + ":" + device.getDevicePort() + "/person/find";
            
            // 构建请求参数
            Map<String, Object> params = new HashMap<>();
            params.put("pass", device.getDevicePassword());
            params.put("id", "-1"); // -1表示查询所有人员
            
            // 调用设备API
            Object deviceResult = queryPersonFromDeviceInternal(deviceUrl, params);
            
            // 解析结果
            if (deviceResult instanceof Map) {
                Map<String, Object> resultMap = (Map<String, Object>) deviceResult;
                Object data = resultMap.get("data");
                if (data instanceof List) {
                    return (List<Map<String, Object>>) data;
                }
            }
            
            return new ArrayList<>();
            
        } catch (Exception e) {
            log.error("获取设备人员列表失败", e);
            throw new RuntimeException("获取设备人员列表失败: " + e.getMessage());
        }
    }

    @Override
    public IPage<DevicePerson> getDevicePersonPage(int page, int size, Long deviceId, 
                                                  String personName, String personPhone, Integer syncStatus) {
        Page<DevicePerson> pageObj = new Page<>(page, size);
        return devicePersonMapper.selectPageWithCondition(pageObj, personName, personPhone, deviceId, null, syncStatus, null);
    }

    // ==================== 辅助方法 ====================

    private Map<String, Object> buildMemberDeviceInfo(Member member, Long deviceId) {
        Map<String, Object> info = new HashMap<>();
        
        // 会员基本信息
        info.put("memberId", member.getId());
        info.put("memberName", member.getName());
        info.put("memberNumber", member.getMemberNumber());
        info.put("memberPhone", member.getPhone());
        info.put("memberIdCard", member.getIdCard());
        info.put("memberStatus", member.getStatus());
        
        // 人脸绑定状态
        info.put("faceBindingStatus", member.getFaceBindingStatus() != null ? member.getFaceBindingStatus() : 0);
        
        // 会员卡信息
        info.put("priorityCardType", member.getPriorityCardType());
        // 不再支持周卡
        info.put("monthCardExpireTime", member.getMonthCardExpireTime());
        info.put("yearCardExpireTime", member.getYearCardExpireTime());
        
        // 设备注册状态
        if (deviceId != null) {
            try {
                Map<String, Object> registrationStatus = getMemberDeviceRegistrationStatus(member.getId(), deviceId);
                info.put("isRegisteredInDevice", registrationStatus.get("isRegistered"));
                info.put("devicePersonId", member.getMemberNumber());
                
                if ((Boolean) registrationStatus.get("isRegistered")) {
                    info.put("devicePersonInfo", registrationStatus.get("devicePersonInfo"));
                }
            } catch (Exception e) {
                info.put("isRegisteredInDevice", false);
                info.put("deviceError", e.getMessage());
            }
        }
        
        return info;
    }

    private Map<String, Object> buildMemberBasicInfo(Member member) {
        Map<String, Object> info = new HashMap<>();
        info.put("memberId", member.getId());
        info.put("memberName", member.getName());
        info.put("memberNumber", member.getMemberNumber());
        info.put("memberPhone", member.getPhone());
        info.put("memberIdCard", member.getIdCard());
        info.put("memberStatus", member.getStatus());
        info.put("faceBindingStatus", member.getFaceBindingStatus());
        return info;
    }

    private void recordFaceBindingHistory(Long memberId, Long deviceId, String action, Integer status) {
        // 这里应该记录到历史表中
        // 实际实现需要创建专门的历史记录表和对应的Mapper
        log.info("记录人脸绑定历史 - 会员ID: {}, 设备ID: {}, 操作: {}, 状态: {}", 
                memberId, deviceId, action, status);
    }

    // ==================== 原有方法实现 ====================

    @Override
    public IPage<DevicePerson> getDevicePersonPage(Integer current, Integer size, String name, String phone, 
                                                  Long deviceId, Long memberId, Integer syncStatus, Integer status) {
        Page<DevicePerson> page = new Page<>(current, size);
        return devicePersonMapper.selectPageWithCondition(page, name, phone, deviceId, memberId, syncStatus, status);
    }

    @Override
    public DevicePerson getDevicePersonById(Long id) {
        return devicePersonMapper.selectById(id);
    }

    @Override
    public DevicePerson getByDevicePersonId(String devicePersonId) {
        return devicePersonMapper.findByDevicePersonId(devicePersonId);
    }

    @Override
    public List<DevicePerson> getByMemberId(Long memberId) {
        return devicePersonMapper.findByMemberId(memberId);
    }

    @Override
    @Transactional
    public boolean createDevicePerson(DevicePerson devicePerson) {
        // 验证数据
        validateDevicePerson(devicePerson);
        
        // 生成设备人员ID
        if (!StringUtils.hasText(devicePerson.getDevicePersonId())) {
            devicePerson.setDevicePersonId(generateDevicePersonId());
        }
        
        // 设置默认权限
        setDefaultPermissionsIfNull(devicePerson);
        
        // 设置默认状态
        if (devicePerson.getStatus() == null) {
            devicePerson.setStatus(1);
        }
        if (devicePerson.getSyncStatus() == null) {
            devicePerson.setSyncStatus(0); // 未同步
        }
        
        boolean result = devicePersonMapper.insert(devicePerson) > 0;
        
        // 如果创建成功，尝试同步到设备
        if (result && devicePerson.getDeviceId() != null) {
            syncToDevice(devicePerson.getId());
        }
        
        return result;
    }

    @Override
    @Transactional
    public boolean updateDevicePerson(DevicePerson devicePerson) {
        DevicePerson existing = devicePersonMapper.selectById(devicePerson.getId());
        if (existing == null) {
            throw new RuntimeException("设备人员不存在");
        }
        
        // 验证数据
        validateDevicePerson(devicePerson);
        
        boolean result = devicePersonMapper.updateById(devicePerson) > 0;
        
        // 如果更新成功且已同步过，重新同步到设备
        if (result && existing.getSyncStatus() == 1 && devicePerson.getDeviceId() != null) {
            syncToDevice(devicePerson.getId());
        }
        
        return result;
    }

    @Override
    @Transactional
    public boolean deleteDevicePerson(Long id) {
        DevicePerson devicePerson = devicePersonMapper.selectById(id);
        if (devicePerson == null) {
            throw new RuntimeException("设备人员不存在");
        }
        
        // 如果已同步到设备，先从设备删除
        if (devicePerson.getSyncStatus() == 1) {
            deleteFromDevice(id);
        }
        
        return devicePersonMapper.deleteById(id) > 0;
    }

    @Override
    @Transactional
    public boolean deleteBatch(List<Long> ids) {
        // 批量从设备删除
        batchDeleteFromDevice(ids);
        
        return devicePersonMapper.deleteBatchIds(ids) > 0;
    }

    @Override
    @Transactional
    public DevicePerson createFromMember(Member member, Long deviceId) {
        if (member == null) {
            throw new RuntimeException("会员信息不能为空");
        }
        
        // 检查是否已存在
        DevicePerson existing = devicePersonMapper.findByPhone(member.getPhone());
        if (existing != null) {
            log.info("会员{}已存在对应的设备人员，ID: {}", member.getName(), existing.getId());
            return existing;
        }
        
        DevicePerson devicePerson = new DevicePerson();
        devicePerson.setDevicePersonId(generateDevicePersonId());
        devicePerson.setName(member.getName());
        devicePerson.setPhone(member.getPhone());
        devicePerson.setIdNumber(member.getIdCard());
        devicePerson.setMemberId(member.getId());
        devicePerson.setDeviceId(deviceId);
        devicePerson.setTag("从会员" + member.getMemberNumber() + "创建");
        
        // 设置默认权限（主要启用人脸识别）
        setDefaultPermissionsIfNull(devicePerson);
        
        // 根据会员卡类型设置有效期
        setValidPeriodFromMember(devicePerson, member);
        
        createDevicePerson(devicePerson);
        
        return devicePerson;
    }

    @Override
    public boolean syncToDevice(Long id) {
        DevicePerson devicePerson = devicePersonMapper.selectById(id);
        if (devicePerson == null) {
            log.error("设备人员不存在: {}", id);
            return false;
        }
        
        if (devicePerson.getDeviceId() == null) {
            log.error("设备人员{}未关联设备", id);
            updateSyncStatus(id, 2, "未关联设备");
            return false;
        }
        
        AccessControlDevice device = accessControlDeviceMapper.selectById(devicePerson.getDeviceId());
        if (device == null) {
            log.error("关联的设备不存在: {}", devicePerson.getDeviceId());
            updateSyncStatus(id, 2, "关联的设备不存在");
            return false;
        }
        
        try {
            // 调用设备API创建人员
            String deviceUrl = "http://" + device.getDeviceIp() + ":" + device.getDevicePort();
            String apiUrl = deviceUrl + "/person/create";
            
            // 构建请求参数
            MultiValueMap<String, Object> params = new LinkedMultiValueMap<>();
            params.add("pass", device.getDevicePassword());
            
            // 构建人员信息JSON
            Map<String, Object> personInfo = buildPersonInfo(devicePerson);
            params.add("person", objectMapper.writeValueAsString(personInfo));
            
            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            
            HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(params, headers);
            
            // 发送请求
            ResponseEntity<String> response = restTemplate.postForEntity(apiUrl, request, String.class);
            
            if (response.getStatusCode() == HttpStatus.OK) {
                log.info("设备人员{}同步成功", id);
                updateSyncStatus(id, 1, null);
                return true;
            } else {
                log.error("设备人员{}同步失败，响应状态: {}", id, response.getStatusCode());
                updateSyncStatus(id, 2, "HTTP状态码: " + response.getStatusCode());
                return false;
            }
            
        } catch (Exception e) {
            log.error("设备人员{}同步异常: {}", id, e.getMessage(), e);
            updateSyncStatus(id, 2, e.getMessage());
            return false;
        }
    }

    @Override
    public Map<String, Object> batchSyncToDevice(List<Long> ids) {
        Map<String, Object> result = new HashMap<>();
        List<Long> successIds = new ArrayList<>();
        List<Long> failIds = new ArrayList<>();
        
        for (Long id : ids) {
            if (syncToDevice(id)) {
                successIds.add(id);
            } else {
                failIds.add(id);
            }
        }
        
        result.put("success", successIds);
        result.put("fail", failIds);
        result.put("successCount", successIds.size());
        result.put("failCount", failIds.size());
        
        return result;
    }

    @Override
    public boolean deleteFromDevice(Long id) {
        DevicePerson devicePerson = devicePersonMapper.selectById(id);
        if (devicePerson == null) {
            return false;
        }
        
        if (devicePerson.getDeviceId() == null) {
            log.warn("设备人员{}未关联设备，无需从设备删除", id);
            return true;
        }
        
        AccessControlDevice device = accessControlDeviceMapper.selectById(devicePerson.getDeviceId());
        if (device == null) {
            log.error("关联的设备不存在: {}", devicePerson.getDeviceId());
            return false;
        }
        
        try {
            // 调用设备API删除人员
            String deviceUrl = "http://" + device.getDeviceIp() + ":" + device.getDevicePort();
            String apiUrl = deviceUrl + "/person/delete";
            
            // 构建请求参数
            MultiValueMap<String, Object> params = new LinkedMultiValueMap<>();
            params.add("pass", device.getDevicePassword());
            params.add("id", devicePerson.getDevicePersonId());
            
            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            
            HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(params, headers);
            
            // 发送请求
            ResponseEntity<String> response = restTemplate.postForEntity(apiUrl, request, String.class);
            
            if (response.getStatusCode() == HttpStatus.OK) {
                log.info("设备人员{}从设备删除成功", id);
                return true;
            } else {
                log.error("设备人员{}从设备删除失败，响应状态: {}", id, response.getStatusCode());
                return false;
            }
            
        } catch (Exception e) {
            log.error("设备人员{}从设备删除异常: {}", id, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public Map<String, Object> batchDeleteFromDevice(List<Long> ids) {
        Map<String, Object> result = new HashMap<>();
        List<Long> successIds = new ArrayList<>();
        List<Long> failIds = new ArrayList<>();
        
        for (Long id : ids) {
            if (deleteFromDevice(id)) {
                successIds.add(id);
            } else {
                failIds.add(id);
            }
        }
        
        result.put("success", successIds);
        result.put("fail", failIds);
        result.put("successCount", successIds.size());
        result.put("failCount", failIds.size());
        
        return result;
    }

    @Override
    public boolean setPersonPermissions(Long id, Map<String, Integer> permissions) {
        DevicePerson devicePerson = devicePersonMapper.selectById(id);
        if (devicePerson == null) {
            return false;
        }
        
        // 更新权限
        if (permissions.containsKey("facePermission")) {
            devicePerson.setFacePermission(permissions.get("facePermission"));
        }
        if (permissions.containsKey("idCardPermission")) {
            devicePerson.setIdCardPermission(permissions.get("idCardPermission"));
        }
        if (permissions.containsKey("passwordPermission")) {
            devicePerson.setPasswordPermission(permissions.get("passwordPermission"));
        }
        // ... 其他权限设置
        
        boolean result = devicePersonMapper.updateById(devicePerson) > 0;
        
        // 重新同步到设备
        if (result && devicePerson.getSyncStatus() == 1) {
            syncToDevice(id);
        }
        
        return result;
    }

    @Override
    public boolean setPersonPasstime(Long id, String passtime) {
        DevicePerson devicePerson = devicePersonMapper.selectById(id);
        if (devicePerson == null) {
            return false;
        }
        
        devicePerson.setPasstime(passtime);
        return devicePersonMapper.updateById(devicePerson) > 0;
    }

    @Override
    public Map<String, Object> batchSetPasstime(List<Long> ids, String passtime) {
        Map<String, Object> result = new HashMap<>();
        int successCount = 0;
        
        for (Long id : ids) {
            if (setPersonPasstime(id, passtime)) {
                successCount++;
            }
        }
        
        result.put("successCount", successCount);
        result.put("failCount", ids.size() - successCount);
        
        return result;
    }

    @Override
    public boolean setPersonValidPeriod(Long id, String startTime, String endTime) {
        DevicePerson devicePerson = devicePersonMapper.selectById(id);
        if (devicePerson == null) {
            return false;
        }
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        if (StringUtils.hasText(startTime)) {
            devicePerson.setStartTime(LocalDateTime.parse(startTime, formatter));
        }
        if (StringUtils.hasText(endTime)) {
            devicePerson.setEndTime(LocalDateTime.parse(endTime, formatter));
        }
        
        return devicePersonMapper.updateById(devicePerson) > 0;
    }

    @Override
    public Map<String, Object> batchSetValidPeriod(List<Long> ids, String startTime, String endTime) {
        Map<String, Object> result = new HashMap<>();
        int successCount = 0;
        
        for (Long id : ids) {
            if (setPersonValidPeriod(id, startTime, endTime)) {
                successCount++;
            }
        }
        
        result.put("successCount", successCount);
        result.put("failCount", ids.size() - successCount);
        
        return result;
    }

    @Override
    public boolean registerPersonCard(Long id) {
        // TODO: 实现刷卡注册功能
        log.info("人员{}刷卡注册功能待实现", id);
        return true;
    }

    @Override
    public Map<String, Object> queryDevicePersons(Long deviceId, String personId) {
        AccessControlDevice device = accessControlDeviceMapper.selectById(deviceId);
        if (device == null) {
            throw new RuntimeException("设备不存在");
        }
        
        try {
            String deviceUrl = "http://" + device.getDeviceIp() + ":" + device.getDevicePort();
            String apiUrl = deviceUrl + "/person/find?pass=" + device.getDevicePassword() + "&id=" + personId;
            
            ResponseEntity<String> response = restTemplate.getForEntity(apiUrl, String.class);
            
            if (response.getStatusCode() == HttpStatus.OK) {
                return Map.of("success", true, "data", response.getBody());
            } else {
                return Map.of("success", false, "message", "查询失败");
            }
            
        } catch (Exception e) {
            log.error("查询设备人员异常: {}", e.getMessage(), e);
            return Map.of("success", false, "message", e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getDevicePersonStats() {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("total", devicePersonMapper.countTotal());
        stats.put("syncStatusStats", devicePersonMapper.countBySyncStatus());
        stats.put("deviceStats", devicePersonMapper.countByDevice());
        
        return stats;
    }

    @Override
    public List<DevicePerson> getPendingSyncPersons(Integer limit) {
        return devicePersonMapper.findPendingSyncPersons(limit);
    }

    @Override
    public List<DevicePerson> getExpiringPersons(Integer days) {
        return devicePersonMapper.findExpiringPersons(days);
    }

    @Override
    public boolean updateSyncStatus(Long id, Integer syncStatus, String syncError) {
        String syncTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        return devicePersonMapper.updateSyncStatus(id, syncStatus, syncTime, syncError) > 0;
    }

    @Override
    public String generateDevicePersonId() {
        // 生成格式：DP + 时间戳 + 3位随机数
        String timestamp = String.valueOf(System.currentTimeMillis() / 1000);
        String random = String.format("%03d", (int)(Math.random() * 999) + 1);
        return "DP" + timestamp + random;
    }

    @Override
    public void validateDevicePerson(DevicePerson devicePerson) {
        if (!StringUtils.hasText(devicePerson.getName())) {
            throw new RuntimeException("人员名称不能为空");
        }
        
        if (StringUtils.hasText(devicePerson.getPhone())) {
            DevicePerson existing = devicePersonMapper.findByPhone(devicePerson.getPhone());
            if (existing != null && !existing.getId().equals(devicePerson.getId())) {
                throw new RuntimeException("手机号已存在");
            }
        }
        
        if (StringUtils.hasText(devicePerson.getIdcardNum())) {
            DevicePerson existing = devicePersonMapper.findByIdcardNum(devicePerson.getIdcardNum());
            if (existing != null && !existing.getId().equals(devicePerson.getId())) {
                throw new RuntimeException("卡号已存在");
            }
        }
    }

    @Override
    public boolean canDelete(Long id) {
        // 检查是否有关联的进出场记录等
        // TODO: 实现具体的检查逻辑
        return true;
    }

    @Override
    public Map<String, Integer> getDefaultPermissions() {
        Map<String, Integer> permissions = new HashMap<>();
        permissions.put("facePermission", 2); // 启用人脸识别
        permissions.put("idCardPermission", 2); // 启用刷卡
        permissions.put("idNumberPermission", 1); // 关闭身份证
        permissions.put("passwordPermission", 1); // 关闭密码
        permissions.put("fingerPermission", 1); // 关闭指纹
        permissions.put("qrCodePermission", 1); // 关闭二维码
        permissions.put("faceAndCardPermission", 1); // 关闭复合验证
        permissions.put("cardAndPasswordPermission", 1);
        permissions.put("faceAndQrCodePermission", 1);
        permissions.put("faceAndFingerPermission", 1);
        return permissions;
    }

    @Override
    public boolean autoLinkMemberAndDevicePerson(String phone, String idcardNum) {
        // 根据手机号或卡号自动关联
        Member member = null;
        if (StringUtils.hasText(phone)) {
            member = memberMapper.findByPhone(phone);
        }
        
        DevicePerson devicePerson = null;
        if (StringUtils.hasText(phone)) {
            devicePerson = devicePersonMapper.findByPhone(phone);
        } else if (StringUtils.hasText(idcardNum)) {
            devicePerson = devicePersonMapper.findByIdcardNum(idcardNum);
        }
        
        if (member != null && devicePerson != null && devicePerson.getMemberId() == null) {
            devicePerson.setMemberId(member.getId());
            return devicePersonMapper.updateById(devicePerson) > 0;
        }
        
        return false;
    }

    @Override
    public boolean linkMemberAndDevicePerson(Long memberId, Long devicePersonId) {
        DevicePerson devicePerson = devicePersonMapper.selectById(devicePersonId);
        if (devicePerson == null) {
            throw new RuntimeException("设备人员不存在");
        }
        
        Member member = memberMapper.selectById(memberId);
        if (member == null) {
            throw new RuntimeException("会员不存在");
        }
        
        devicePerson.setMemberId(memberId);
        return devicePersonMapper.updateById(devicePerson) > 0;
    }

    @Override
    public boolean unlinkMemberAndDevicePerson(Long devicePersonId) {
        DevicePerson devicePerson = devicePersonMapper.selectById(devicePersonId);
        if (devicePerson == null) {
            return false;
        }
        
        devicePerson.setMemberId(null);
        return devicePersonMapper.updateById(devicePerson) > 0;
    }

    /**
     * 设置默认权限（如果为空）
     */
    private void setDefaultPermissionsIfNull(DevicePerson devicePerson) {
        if (devicePerson.getFacePermission() == null) {
            devicePerson.setFacePermission(2); // 启用人脸识别
        }
        if (devicePerson.getIdCardPermission() == null) {
            devicePerson.setIdCardPermission(2); // 启用刷卡
        }
        if (devicePerson.getIdNumberPermission() == null) {
            devicePerson.setIdNumberPermission(1); // 关闭身份证
        }
        if (devicePerson.getPasswordPermission() == null) {
            devicePerson.setPasswordPermission(1); // 关闭密码
        }
        if (devicePerson.getFingerPermission() == null) {
            devicePerson.setFingerPermission(1); // 关闭指纹
        }
        if (devicePerson.getQrCodePermission() == null) {
            devicePerson.setQrCodePermission(1); // 关闭二维码
        }
        if (devicePerson.getFaceAndCardPermission() == null) {
            devicePerson.setFaceAndCardPermission(1); // 关闭复合验证
        }
        if (devicePerson.getCardAndPasswordPermission() == null) {
            devicePerson.setCardAndPasswordPermission(1);
        }
        if (devicePerson.getFaceAndQrCodePermission() == null) {
            devicePerson.setFaceAndQrCodePermission(1);
        }
        if (devicePerson.getFaceAndFingerPermission() == null) {
            devicePerson.setFaceAndFingerPermission(1);
        }
        if (devicePerson.getRole() == null) {
            devicePerson.setRole(0); // 长期人员
        }
    }

    /**
     * 根据会员信息设置有效期
     */
    private void setValidPeriodFromMember(DevicePerson devicePerson, Member member) {
        LocalDateTime now = LocalDateTime.now();
        devicePerson.setStartTime(now);
        
        // 根据会员卡类型设置结束时间
        if (member.getExpiryDate() != null) {
            devicePerson.setEndTime(member.getExpiryDate());
        } else {
            // 默认设置为1年后
            devicePerson.setEndTime(now.plusYears(1));
        }
    }

    /**
     * 构建发送给设备的人员信息
     */
    private Map<String, Object> buildPersonInfo(DevicePerson devicePerson) {
        Map<String, Object> personInfo = new HashMap<>();
        
        personInfo.put("id", devicePerson.getDevicePersonId());
        personInfo.put("name", devicePerson.getName());
        
        if (StringUtils.hasText(devicePerson.getIdcardNum())) {
            personInfo.put("idcardNum", devicePerson.getIdcardNum());
        }
        if (StringUtils.hasText(devicePerson.getIdNumber())) {
            personInfo.put("iDNumber", devicePerson.getIdNumber());
        }
        if (StringUtils.hasText(devicePerson.getPhone())) {
            personInfo.put("phone", devicePerson.getPhone());
        }
        if (StringUtils.hasText(devicePerson.getPassword())) {
            personInfo.put("password", devicePerson.getPassword());
        }
        if (StringUtils.hasText(devicePerson.getTag())) {
            personInfo.put("tag", devicePerson.getTag());
        }
        if (StringUtils.hasText(devicePerson.getQrCode())) {
            personInfo.put("qrCode", devicePerson.getQrCode());
        }
        
        // 权限设置
        personInfo.put("facePermission", devicePerson.getFacePermission());
        personInfo.put("idCardPermission", devicePerson.getIdCardPermission());
        personInfo.put("iDNumberPermission", devicePerson.getIdNumberPermission());
        personInfo.put("passwordPermission", devicePerson.getPasswordPermission());
        personInfo.put("fingerPermission", devicePerson.getFingerPermission());
        personInfo.put("qrCodePermission", devicePerson.getQrCodePermission());
        personInfo.put("faceAndCardPermission", devicePerson.getFaceAndCardPermission());
        personInfo.put("cardAndPasswordPermission", devicePerson.getCardAndPasswordPermission());
        personInfo.put("faceAndQrCodePermission", devicePerson.getFaceAndQrCodePermission());
        personInfo.put("faceAndFingerPermission", devicePerson.getFaceAndFingerPermission());
        
        if (devicePerson.getRole() != null) {
            personInfo.put("role", devicePerson.getRole());
        }
        
        return personInfo;
    }

    // 内部方法，用于向设备发送查询请求
    private Object queryPersonFromDeviceInternal(String deviceUrl, Map<String, Object> params) {
        try {
            // 构建URL参数
            StringBuilder urlBuilder = new StringBuilder(deviceUrl);
            urlBuilder.append("?");
            for (Map.Entry<String, Object> entry : params.entrySet()) {
                urlBuilder.append(entry.getKey()).append("=").append(entry.getValue()).append("&");
            }
            String url = urlBuilder.toString();
            if (url.endsWith("&")) {
                url = url.substring(0, url.length() - 1);
            }
            
            log.info("从设备查询人员: {}", url);
            
            // 发送GET请求
            ResponseEntity<Object> response = restTemplate.getForEntity(url, Object.class);
            
            if (response.getStatusCode() == HttpStatus.OK) {
                log.info("设备查询成功");
                return response.getBody();
            } else {
                log.error("设备查询失败: {}", response.getStatusCode());
                throw new RuntimeException("设备查询失败");
            }
        } catch (Exception e) {
            log.error("设备查询异常: {}", e.getMessage(), e);
            throw new RuntimeException("设备查询异常: " + e.getMessage());
        }
    }

    @Override
    public Object registerPersonToDevice(String deviceUrl, Map<String, Object> params) {
        try {
            log.info("向设备注册人员: {}", deviceUrl);
            
            // 构建表单数据
            MultiValueMap<String, Object> formData = new LinkedMultiValueMap<>();
            for (Map.Entry<String, Object> entry : params.entrySet()) {
                if (entry.getValue() != null) {
                    if (entry.getValue() instanceof Map || entry.getValue() instanceof List) {
                        // 将复杂对象转换为JSON字符串
                        formData.add(entry.getKey(), objectMapper.writeValueAsString(entry.getValue()));
                    } else {
                        formData.add(entry.getKey(), entry.getValue().toString());
                    }
                }
            }
            
            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            
            HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(formData, headers);
            
            // 发送POST请求
            ResponseEntity<Object> response = restTemplate.postForEntity(deviceUrl, request, Object.class);
            
            if (response.getStatusCode() == HttpStatus.OK) {
                log.info("设备注册成功");
                return response.getBody();
            } else {
                log.error("设备注册失败: {}", response.getStatusCode());
                throw new RuntimeException("设备注册失败");
            }
        } catch (Exception e) {
            log.error("设备注册异常: {}", e.getMessage(), e);
            throw new RuntimeException("设备注册异常: " + e.getMessage());
        }
    }

    @Override
    public Object deletePersonFromDevice(String deviceUrl, Map<String, Object> params) {
        try {
            log.info("从设备删除人员: {}", deviceUrl);
            
            // 构建表单数据
            MultiValueMap<String, Object> formData = new LinkedMultiValueMap<>();
            for (Map.Entry<String, Object> entry : params.entrySet()) {
                if (entry.getValue() != null) {
                    formData.add(entry.getKey(), entry.getValue().toString());
                }
            }
            
            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            
            HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(formData, headers);
            
            // 发送POST请求
            ResponseEntity<Object> response = restTemplate.postForEntity(deviceUrl, request, Object.class);
            
            if (response.getStatusCode() == HttpStatus.OK) {
                log.info("设备删除成功");
                return response.getBody();
            } else {
                log.error("设备删除失败: {}", response.getStatusCode());
                throw new RuntimeException("设备删除失败");
            }
        } catch (Exception e) {
            log.error("设备删除异常: {}", e.getMessage(), e);
            throw new RuntimeException("设备删除异常: " + e.getMessage());
        }
    }

    @Override
    public Object updatePersonToDevice(String deviceUrl, Map<String, Object> params) {
        try {
            log.info("向设备更新人员: {}", deviceUrl);
            
            // 构建表单数据
            MultiValueMap<String, Object> formData = new LinkedMultiValueMap<>();
            for (Map.Entry<String, Object> entry : params.entrySet()) {
                if (entry.getValue() != null) {
                    if (entry.getValue() instanceof Map || entry.getValue() instanceof List) {
                        // 将复杂对象转换为JSON字符串
                        formData.add(entry.getKey(), objectMapper.writeValueAsString(entry.getValue()));
                    } else {
                        formData.add(entry.getKey(), entry.getValue().toString());
                    }
                }
            }
            
            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            
            HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(formData, headers);
            
            // 发送POST请求
            ResponseEntity<Object> response = restTemplate.postForEntity(deviceUrl, request, Object.class);
            
            if (response.getStatusCode() == HttpStatus.OK) {
                log.info("设备更新成功");
                return response.getBody();
            } else {
                log.error("设备更新失败: {}", response.getStatusCode());
                throw new RuntimeException("设备更新失败");
            }
        } catch (Exception e) {
            log.error("设备更新异常: {}", e.getMessage(), e);
            throw new RuntimeException("设备更新异常: " + e.getMessage());
        }
    }

    // ==================== 新增：状态修复相关方法 ====================

    @Override
    public Map<String, Object> batchFixMemberDeviceStatus(Long deviceId) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 获取所有已绑定人脸的会员
            QueryWrapper<Member> memberQuery = new QueryWrapper<>();
            memberQuery.eq("face_binding_status", 1); // 数据库中显示已绑定
            List<Member> boundMembers = memberMapper.selectList(memberQuery);
            
            int totalChecked = 0;
            int fixedCount = 0;
            List<String> fixedMembers = new ArrayList<>();
            List<String> errorMembers = new ArrayList<>();
            
            log.info("开始批量检查会员设备状态，设备ID: {}, 需检查会员数: {}", deviceId, boundMembers.size());
            
            for (Member member : boundMembers) {
                totalChecked++;
                try {
                    Map<String, Object> fixResult = fixMemberDeviceStatus(member.getId(), deviceId);
                    boolean needsFix = (Boolean) fixResult.get("wasFixed");
                    
                    if (needsFix) {
                        fixedCount++;
                        fixedMembers.add(member.getName() + "(" + member.getMemberNumber() + ")");
                    }
                    
                } catch (Exception e) {
                    log.error("修复会员{}状态时发生错误: {}", member.getName(), e.getMessage());
                    errorMembers.add(member.getName() + ": " + e.getMessage());
                }
            }
            
            result.put("totalChecked", totalChecked);
            result.put("fixedCount", fixedCount);
            result.put("errorCount", errorMembers.size());
            result.put("fixedMembers", fixedMembers);
            result.put("errorMembers", errorMembers);
            result.put("success", true);
            
            log.info("批量状态修复完成，检查了{}个会员，修复了{}个不一致状态", totalChecked, fixedCount);
            
            return result;
            
        } catch (Exception e) {
            log.error("批量修复会员设备状态失败", e);
            result.put("success", false);
            result.put("error", e.getMessage());
            return result;
        }
    }

    @Override
    public Map<String, Object> fixMemberDeviceStatus(Long memberId, Long deviceId) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 获取会员信息
            Member member = memberMapper.selectById(memberId);
            if (member == null) {
                result.put("success", false);
                result.put("error", "会员不存在");
                result.put("wasFixed", false);
                return result;
            }
            
            // 获取设备信息
            AccessControlDevice device = accessControlDeviceMapper.selectById(deviceId);
            if (device == null) {
                result.put("success", false);
                result.put("error", "设备不存在");
                result.put("wasFixed", false);
                return result;
            }
            
            // 查询设备中是否存在该会员
            String devicePersonId = member.getMemberNumber();
            Map<String, Object> deviceResult = queryPersonFromDevice(deviceId, devicePersonId);
            
            boolean actuallyRegistered = false;
            String deviceError = null;
            
            if (deviceResult.get("success") != null && (Boolean) deviceResult.get("success")) {
                Object deviceData = deviceResult.get("data");
                if (deviceData instanceof Map) {
                    Map<String, Object> deviceResponse = (Map<String, Object>) deviceData;
                    String code = (String) deviceResponse.get("code");
                    Boolean success = (Boolean) deviceResponse.get("success");
                    
                    if ("LAN_EXP-3009".equals(code) || (success != null && !success)) {
                        actuallyRegistered = false;
                        deviceError = (String) deviceResponse.get("msg");
                    } else if (success != null && success) {
                        actuallyRegistered = true;
                    }
                } else if (deviceData != null) {
                    actuallyRegistered = true;
                }
            } else {
                deviceError = (String) deviceResult.get("message");
            }
            
            // 比较数据库状态和设备实际状态
            Integer dbStatus = member.getFaceBindingStatus();
            boolean dbRegistered = dbStatus != null && dbStatus == 1;
            
            boolean needFix = false;
            String fixAction = null;
            
            if (dbRegistered && !actuallyRegistered) {
                // 数据库显示已绑定，但设备中不存在
                needFix = true;
                fixAction = "重置数据库状态为未绑定";
                member.setFaceBindingStatus(0);
                memberMapper.updateById(member);
                log.info("修复会员{}状态：数据库显示已绑定但设备中不存在，已重置为未绑定", member.getName());
            } else if (!dbRegistered && actuallyRegistered) {
                // 数据库显示未绑定，但设备中存在
                needFix = true;
                fixAction = "更新数据库状态为已绑定";
                member.setFaceBindingStatus(1);
                memberMapper.updateById(member);
                log.info("修复会员{}状态：设备中存在但数据库显示未绑定，已更新为已绑定", member.getName());
            }
            
            result.put("success", true);
            result.put("wasFixed", needFix);
            result.put("memberName", member.getName());
            result.put("memberNumber", member.getMemberNumber());
            result.put("dbStatus", dbRegistered ? "已绑定" : "未绑定");
            result.put("deviceStatus", actuallyRegistered ? "已注册" : "未注册");
            result.put("fixAction", fixAction);
            
            if (deviceError != null) {
                result.put("deviceError", deviceError);
            }
            
            return result;
            
        } catch (Exception e) {
            log.error("修复会员{}设备状态失败", memberId, e);
            result.put("success", false);
            result.put("error", e.getMessage());
            result.put("wasFixed", false);
            return result;
        }
    }

    @Override
    public IPage<Map<String, Object>> getDevicePrimaryPersonList(int page, int size, Long deviceId, 
                                                                String personName, String personId) {
        try {
            // 获取设备信息
            AccessControlDevice device = accessControlDeviceMapper.selectById(deviceId);
            if (device == null) {
                throw new RuntimeException("设备不存在");
            }
            
            // 从设备获取所有人员信息
            List<Map<String, Object>> devicePersons = getDevicePersonListFromDevice(deviceId);
            
            // 过滤条件
            if (StringUtils.hasText(personName)) {
                devicePersons = devicePersons.stream()
                    .filter(person -> {
                        String name = (String) person.get("name");
                        return name != null && name.contains(personName);
                    })
                    .collect(Collectors.toList());
            }
            
            if (StringUtils.hasText(personId)) {
                devicePersons = devicePersons.stream()
                    .filter(person -> {
                        String id = (String) person.get("id");
                        return id != null && id.contains(personId);
                    })
                    .collect(Collectors.toList());
            }
            
            // 为每个设备人员关联会员信息
            List<Map<String, Object>> enrichedPersons = new ArrayList<>();
            for (Map<String, Object> devicePerson : devicePersons) {
                Map<String, Object> personInfo = new HashMap<>(devicePerson);
                
                String personIdFromDevice = (String) devicePerson.get("id");
                
                // 尝试根据设备人员ID（通常是member_no）查找会员
                Member member = null;
                try {
                    member = memberMapper.selectByMemberNumber(personIdFromDevice);
                } catch (Exception e) {
                    log.warn("根据会员编号{}查找会员失败: {}", personIdFromDevice, e.getMessage());
                }
                
                // 如果根据member_no没找到，尝试根据其他字段查找
                if (member == null) {
                    String phoneFromDevice = (String) devicePerson.get("phone");
                    String idCardFromDevice = (String) devicePerson.get("iDNumber");
                    
                    if (StringUtils.hasText(phoneFromDevice)) {
                        try {
                            member = memberMapper.selectByPhone(phoneFromDevice);
                        } catch (Exception e) {
                            log.warn("根据手机号{}查找会员失败: {}", phoneFromDevice, e.getMessage());
                        }
                    }
                    
                    if (member == null && StringUtils.hasText(idCardFromDevice)) {
                        try {
                            // 使用QueryWrapper查询身份证
                            QueryWrapper<Member> wrapper = new QueryWrapper<>();
                            wrapper.eq("id_card", idCardFromDevice);
                            wrapper.eq("deleted", 0);
                            List<Member> members = memberMapper.selectList(wrapper);
                            if (!members.isEmpty()) {
                                member = members.get(0);
                            }
                        } catch (Exception e) {
                            log.warn("根据身份证号{}查找会员失败: {}", idCardFromDevice, e.getMessage());
                        }
                    }
                }
                
                // 添加会员信息（如果找到）
                if (member != null) {
                    personInfo.put("memberId", member.getId());
                    personInfo.put("memberName", member.getName());
                    personInfo.put("memberNumber", member.getMemberNumber() != null ? member.getMemberNumber() : personIdFromDevice);
                    personInfo.put("memberPhone", member.getPhone());
                    personInfo.put("memberIdCard", member.getIdCard());
                    personInfo.put("memberStatus", member.getStatus());
                    personInfo.put("faceBindingStatus", member.getFaceBindingStatus());
                    personInfo.put("priorityCardType", member.getPriorityCardType());
                    personInfo.put("isLinkedToMember", true);
                    
                    // 获取人脸缩略图（如果有）
                    try {
                        personInfo.put("faceThumbnailUrl", "/api/member/" + member.getId() + "/face-thumbnail");
                    } catch (Exception e) {
                        log.warn("获取会员{}人脸缩略图失败: {}", member.getId(), e.getMessage());
                    }
                } else {
                    personInfo.put("memberId", null);
                    personInfo.put("memberName", devicePerson.get("name"));
                    personInfo.put("memberNumber", personIdFromDevice); // 使用设备中的ID作为备选
                    personInfo.put("memberPhone", devicePerson.get("phone"));
                    personInfo.put("memberIdCard", devicePerson.get("iDNumber"));
                    personInfo.put("memberStatus", null);
                    personInfo.put("faceBindingStatus", 0);
                    personInfo.put("priorityCardType", null);
                    personInfo.put("isLinkedToMember", false);
                    personInfo.put("faceThumbnailUrl", null);
                }
                
                // 添加设备相关信息
                personInfo.put("deviceId", deviceId);
                personInfo.put("deviceName", device.getDeviceName());
                personInfo.put("isRegisteredInDevice", true); // 从设备查询出来的都是已注册的
                personInfo.put("syncStatus", 1); // 已同步
                personInfo.put("dataSource", "device"); // 标记数据来源为设备
                
                // 添加设备返回的Base64照片数据
                String devicePhotoBase64 = (String) devicePerson.get("photo");
                if (StringUtils.hasText(devicePhotoBase64)) {
                    // 清理Base64数据，确保格式正确
                    String cleanedBase64 = cleanBase64Data(devicePhotoBase64);
                    personInfo.put("devicePhotoBase64", cleanedBase64);
                    personInfo.put("hasDevicePhoto", true);
                } else {
                    personInfo.put("devicePhotoBase64", null);
                    personInfo.put("hasDevicePhoto", false);
                }
                
                enrichedPersons.add(personInfo);
            }
            
            // 实现分页
            int totalElements = enrichedPersons.size();
            int startIndex = (page - 1) * size;
            int endIndex = Math.min(startIndex + size, totalElements);
            
            List<Map<String, Object>> pageContent = new ArrayList<>();
            if (startIndex < totalElements) {
                pageContent = enrichedPersons.subList(startIndex, endIndex);
            }
            
            // 创建分页对象
            Page<Map<String, Object>> pageResult = new Page<>(page, size, totalElements);
            pageResult.setRecords(pageContent);
            
            return pageResult;
            
        } catch (Exception e) {
            log.error("获取设备为主的人员列表失败", e);
            throw new RuntimeException("获取设备人员列表失败: " + e.getMessage());
        }
    }

    /**
     * 映射前端权限参数到设备API权限参数
     */
    private Map<String, Object> mapFrontendPermissions(Map<String, Object> frontendPermissions) {
        Map<String, Object> devicePermissions = new HashMap<>();
        
        if (frontendPermissions == null) {
            return devicePermissions;
        }
        
        // 前端权限参数映射
        // 前端: password -> 后端: passwordPermission
        // 前端: card -> 后端: idCardPermission  
        // 前端: face -> 后端: facePermission
        // 前端: finger -> 后端: fingerPermission
        
        // 前端传递的是字符串"1"/"0"或布尔值，需要转换为整数1/2
        if (frontendPermissions.containsKey("password")) {
            Object value = frontendPermissions.get("password");
            devicePermissions.put("passwordPermission", convertPermissionValue(value));
        }
        
        if (frontendPermissions.containsKey("card")) {
            Object value = frontendPermissions.get("card");
            devicePermissions.put("idCardPermission", convertPermissionValue(value));
        }
        
        if (frontendPermissions.containsKey("face")) {
            Object value = frontendPermissions.get("face");
            devicePermissions.put("facePermission", convertPermissionValue(value));
        }
        
        if (frontendPermissions.containsKey("finger")) {
            Object value = frontendPermissions.get("finger");
            devicePermissions.put("fingerPermission", convertPermissionValue(value));
        }
        
        // 支持直接传递设备API格式的权限参数
        if (frontendPermissions.containsKey("facePermission")) {
            devicePermissions.put("facePermission", frontendPermissions.get("facePermission"));
        }
        if (frontendPermissions.containsKey("idCardPermission")) {
            devicePermissions.put("idCardPermission", frontendPermissions.get("idCardPermission"));
        }
        if (frontendPermissions.containsKey("passwordPermission")) {
            devicePermissions.put("passwordPermission", frontendPermissions.get("passwordPermission"));
        }
        if (frontendPermissions.containsKey("fingerPermission")) {
            devicePermissions.put("fingerPermission", frontendPermissions.get("fingerPermission"));
        }
        
        return devicePermissions;
    }
    
    /**
     * 转换权限值：前端的true/"1"转换为设备API的2(开启)，false/"0"转换为1(关闭)
     */
    private Integer convertPermissionValue(Object value) {
        if (value == null) {
            return 1; // 默认关闭
        }
        
        if (value instanceof Boolean) {
            return (Boolean) value ? 2 : 1;
        }
        
        if (value instanceof String) {
            String strValue = (String) value;
            if ("1".equals(strValue) || "true".equalsIgnoreCase(strValue)) {
                return 2; // 开启
            } else {
                return 1; // 关闭
            }
        }
        
        if (value instanceof Number) {
            int intValue = ((Number) value).intValue();
            return intValue > 0 ? 2 : 1;
        }
        
        return 1; // 默认关闭
    }


} 