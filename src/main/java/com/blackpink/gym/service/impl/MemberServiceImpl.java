package com.blackpink.gym.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blackpink.gym.entity.Member;
import com.blackpink.gym.entity.MemberType;
import com.blackpink.gym.entity.RechargeRecord;
import com.blackpink.gym.mapper.MemberMapper;
import com.blackpink.gym.mapper.RechargeRecordMapper;
import com.blackpink.gym.service.MemberService;
import com.blackpink.gym.service.PackageService;
import com.blackpink.gym.service.AccessControlDeviceService;
import com.blackpink.gym.service.FaceRecognitionService;
import com.blackpink.gym.service.MqttPersonManagementService;
import com.blackpink.gym.entity.AccessControlDevice;
import com.blackpink.gym.dto.DeviceApiResponse;
import com.blackpink.gym.dto.MqttPersonRequest;
import com.blackpink.gym.dto.MqttMessage;
import com.blackpink.gym.utils.DeviceApiUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Base64;
import java.util.HashMap;
import java.util.concurrent.CompletableFuture;

/**
 * 会员服务实现类
 */
@Slf4j
@Service
public class MemberServiceImpl implements MemberService {

    @Autowired
    private MemberMapper memberMapper;

    @Autowired
    private RechargeRecordMapper rechargeRecordMapper;
    
    @Autowired
    private PackageService packageService;

    @Autowired
    private AccessControlDeviceService accessControlDeviceService;

    @Autowired
    private FaceRecognitionService faceRecognitionService;

    @Autowired
    @Lazy
    private MqttPersonManagementService mqttPersonManagementService;

    @Override
    public IPage<Member> getMemberPage(Integer current, Integer size, String memberNumber, String name, String phone, String membershipType, Integer status) {
        Page<Member> page = new Page<>(current, size);
        IPage<Member> result = memberMapper.selectPageWithCondition(page, memberNumber, name, phone, membershipType, status);
        
        // 手动设置总数，如果分页插件没有正确计算
        if (result.getTotal() == 0 && !result.getRecords().isEmpty()) {
            long total = memberMapper.countTotal();
            result.setTotal(total);
        }
        
        return result;
    }

    @Override
    public IPage<Member> getMemberPage(int page, int size, String memberName, String memberNumber) {
        return getMemberPage(page, size, memberNumber, memberName, null, null, null);
    }

    @Override
    public Member getMemberById(Long id) {
        return memberMapper.selectById(id);
    }

    @Override
    public Member findByMemberNumber(String memberNumber) {
        return memberMapper.findByMemberNumber(memberNumber);
    }

    @Override
    public Member findByPhone(String phone) {
        return memberMapper.findByPhone(phone);
    }

    @Override
    public Member getById(Long id) {
        return getMemberById(id);
    }

    @Override
    @Transactional
    public boolean createMember(Member member) {
        // 检查手机号是否已存在
        if (memberMapper.findByPhone(member.getPhone()) != null) {
            throw new RuntimeException("手机号已存在");
        }

        // 生成会员编号
        member.setMemberNumber(generateMemberNo());
        member.setStatus(1); // 默认正常状态
        member.setTotalRecharge(BigDecimal.ZERO);
        member.setFaceBindingStatus(0); // 初始未绑定人脸

        // 保存会员到数据库
        boolean result = memberMapper.insert(member) > 0;
        
        if (result) {
            // 创建成功后，自动同步到所有启用的设备
            try {
                log.info("开始将新创建的会员同步到设备: {}", member.getName());
                boolean syncResult = accessControlDeviceService.syncMemberToAllDevices(member.getId(), null);
                if (syncResult) {
                    log.info("会员同步到设备成功: {}", member.getName());
                } else {
                    log.warn("会员同步到设备失败，但会员创建成功: {}", member.getName());
                }
            } catch (Exception e) {
                log.error("会员同步到设备异常，但会员创建成功: {}", member.getName(), e);
            }
        }

        return result;
    }

    @Override
    @Transactional
    public boolean updateMember(Member member) {
        Member existingMember = memberMapper.selectById(member.getId());
        if (existingMember == null) {
            throw new RuntimeException("会员不存在");
        }

        // 如果修改了手机号，检查是否重复
        if (!existingMember.getPhone().equals(member.getPhone())) {
            if (memberMapper.findByPhone(member.getPhone()) != null) {
                throw new RuntimeException("手机号已存在");
            }
        }

        // 更新数据库
        boolean updateResult = memberMapper.updateById(member) > 0;
        
        if (updateResult) {
            try {
                // 同步更新到设备（与updatePerson一致，使用MQTT updatePerson）
                syncMemberToAllDevicesViaMqtt(member, null, false); // false表示updatePerson
                log.info("会员信息已通过MQTT更新到设备: {}", member.getName());
            } catch (Exception e) {
                log.error("会员更新到设备异常，但数据库更新成功: {}", member.getName(), e);
            }
        }

        return updateResult;
    }

    @Override
    @Transactional
    public boolean updateById(Member member) {
        return updateMember(member);
    }

    @Override
    public boolean deleteMember(Long id) {
        Member member = memberMapper.selectById(id);
        if (member == null) {
            throw new RuntimeException("会员不存在");
        }

        return memberMapper.deleteById(id) > 0;
    }

    @Override
    @Transactional
    public boolean deleteMemberWithDeviceCleanup(Long id) {
        Member member = memberMapper.selectById(id);
        if (member == null) {
            throw new RuntimeException("会员不存在");
        }

        try {
            // 1. 先从所有设备注销该会员（与deletePerson一致，使用MQTT deletePerson）
            deleteMemberFromAllDevicesViaMqtt(member);

            // 2. 删除会员的人脸信息
            try {
                faceRecognitionService.deleteMemberFace(id);
            } catch (Exception e) {
                log.warn("删除会员{}人脸信息失败: {}", id, e.getMessage());
            }

            // 3. 删除会员信息
            boolean deleteSuccess = memberMapper.deleteById(id) > 0;
            
            if (deleteSuccess) {
                log.info("会员{}删除成功，已通过MQTT从所有设备注销", id);
            }
            
            return deleteSuccess;
            
        } catch (Exception e) {
            log.error("删除会员{}失败: {}", id, e.getMessage(), e);
            throw new RuntimeException("删除会员失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public boolean recharge(Long memberId, String rechargeType, Integer rechargeTime, String paymentMethod, Long operatorId) {
        Member member = memberMapper.selectById(memberId);
        if (member == null) {
            throw new RuntimeException("会员不存在");
        }

        // 计算充值金额（固定金额）
        BigDecimal amount = calculateRechargeAmount(rechargeType);

        // 创建充值记录
        RechargeRecord record = new RechargeRecord();
        record.setMemberId(memberId);
        record.setRechargeType(rechargeType);
        record.setAmount(amount);
        
        record.setPaymentMethod(paymentMethod);
        record.setPaymentStatus(1); // 已支付
        record.setAdminId(operatorId);
        record.setAdminName("系统操作员"); // 暂时硬编码
        record.setOrderNo(generateOrderNo());
        record.setDescription("会员充值 - " + rechargeType);

        rechargeRecordMapper.insert(record);

        // 更新会员信息
        updateMemberAfterRecharge(member, rechargeType, amount);
        memberMapper.updateById(member);

        return true;
    }

    @Override
    public Long countTotal() {
        return memberMapper.countTotal();
    }

    @Override
    public List<Map<String, Object>> countByStatus() {
        return memberMapper.countByStatus();
    }

    @Override
    public List<Map<String, Object>> countByMembershipType(Integer status) {
        return memberMapper.countByMembershipType(status);
    }

    @Override
    public List<Member> getExpiringMembers(Integer days) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime future = now.plusDays(days);
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String startTime = now.format(formatter);
        String endTime = future.format(formatter);
        
        return memberMapper.selectExpiringMembers(startTime, endTime);
    }

    @Override
    public String generateMemberNo() {
        // 生成格式：BP + 年月日 + 3位流水号
        String prefix = "BP" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        // 这里简单处理，实际应该查询数据库获取当日最大流水号
        String suffix = String.format("%03d", (int)(Math.random() * 999) + 1);
        
        return prefix + suffix;
    }

    /**
     * 计算充值金额（从系统配置获取）
     */
    private BigDecimal calculateRechargeAmount(String rechargeType) {
        // 对于余额充值，使用固定金额
        if ("TIMING".equals(rechargeType)) {
            return new BigDecimal("100"); // 余额充值固定100元
        }
        
        // 对于限时卡类型，从Package配置中获取价格
        try {
            return packageService.getPriceByMemberCardType(rechargeType);
        } catch (Exception e) {
            log.warn("获取会员卡类型 {} 的价格失败，使用默认价格: {}", rechargeType, e.getMessage());
            
            // 如果获取配置失败，使用默认价格
            switch (rechargeType) {
                case "TIMES":
                    return new BigDecimal("50");
                case "MONTHLY":
                    return new BigDecimal("299");
                case "QUARTERLY":
                    return new BigDecimal("799");
                case "YEARLY":
                    return new BigDecimal("2999");
                case "GROUP_PACKAGE":
                    return new BigDecimal("9999");
                case "TRAINER":
                    return new BigDecimal("19999");
                default:
                    throw new RuntimeException("未知的充值类型: " + rechargeType);
            }
        }
    }

    /**
     * 充值后更新会员信息（去除时间逻辑）
     */
    private void updateMemberAfterRecharge(Member member, String rechargeType, BigDecimal amount) {
        member.setMembershipType(rechargeType);
        member.setTotalRecharge(member.getTotalRecharge().add(amount));
        
        // 更新当前优先卡类型
        MemberType currentType = member.getCurrentMemberType();
        member.setPriorityCardType(currentType.getCode());
        member.setMemberTypePriority(currentType.getPriority());
    }

    @Override
    public boolean checkin(Long memberId) {
        Member member = memberMapper.selectById(memberId);
        if (member == null) {
            throw new RuntimeException("会员不存在");
        }
        
        if (member.getStatus() != 1) {
            throw new RuntimeException("会员状态异常，无法签到");
        }
        
        // 签到成功，这里可以添加签到记录到单独的签到表
        
        return memberMapper.updateById(member) > 0;
    }

    @Override
    @Transactional
    public boolean deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return true;
        }

        boolean allSuccess = true;
        for (Long id : ids) {
            try {
                boolean success = deleteMemberWithDeviceCleanup(id);
                if (!success) {
                    allSuccess = false;
                    log.error("批量删除中会员{}删除失败", id);
                }
            } catch (Exception e) {
                allSuccess = false;
                log.error("批量删除中会员{}删除异常: {}", id, e.getMessage(), e);
            }
        }
        
        return allSuccess;
    }

    @Override
    public boolean updateStatus(Long id, Integer status) {
        Member member = new Member();
        member.setId(id);
        member.setStatus(status);
        return memberMapper.updateById(member) > 0;
    }

    /**
     * 生成订单号
     */
    private String generateOrderNo() {
        return "BP" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + 
               String.format("%03d", (int)(Math.random() * 999) + 1);
    }

    /**
     * 创建会员并同步到设备
     */
    @Override
    @Transactional
    public boolean createMemberWithDeviceSync(Member member) {
        // 检查手机号是否已存在
        Member existingMember = memberMapper.findByPhone(member.getPhone());
        if (existingMember != null) {
            throw new RuntimeException("手机号已存在");
        }

        // 生成会员编号
        String memberNumber = generateMemberNo();
        member.setMemberNumber(memberNumber);
        member.setStatus(1); // 默认正常状态
        member.setTotalRecharge(BigDecimal.ZERO);
        member.setFaceBindingStatus(0); // 初始未绑定人脸

        // 保存会员到数据库
        boolean result = memberMapper.insert(member) > 0;
        
        if (result) {
            // 创建成功后，自动同步到所有启用的设备
            try {
                log.info("开始将新创建的会员同步到设备: {}", member.getName());
                boolean syncResult = accessControlDeviceService.syncMemberToAllDevices(member.getId(), null);
                if (syncResult) {
                    log.info("会员同步到设备成功: {}", member.getName());
                } else {
                    log.warn("会员同步到设备失败，但会员创建成功: {}", member.getName());
                }
            } catch (Exception e) {
                log.error("会员同步到设备异常，但会员创建成功: {}", member.getName(), e);
            }
        }

        return result;
    }

    @Override
    @Transactional
    public boolean createMemberWithDeviceSyncAndFace(Member member, MultipartFile faceImage) {
        // 检查手机号是否已存在
        Member existingMember = memberMapper.findByPhone(member.getPhone());
        if (existingMember != null) {
            throw new RuntimeException("手机号已存在");
        }

        // 生成会员编号
        String memberNumber = generateMemberNo();
        member.setMemberNumber(memberNumber);
        member.setStatus(1); // 默认正常状态
        member.setTotalRecharge(BigDecimal.ZERO);
        member.setFaceBindingStatus(faceImage != null ? 1 : 0); // 根据是否有人脸设置状态

        // 保存会员到数据库
        boolean result = memberMapper.insert(member) > 0;
        
        if (result) {
            try {
                log.info("开始将新创建的会员同步到设备: {}", member.getName());
                String faceBase64;
                if (faceImage != null) {
                    // 有人脸图片，保存数据库
                    faceBase64 = bindMemberFaceUnified(member.getId(), faceImage);
                    if (faceBase64 != null && !faceBase64.isEmpty())  {
                        log.info("会员人脸绑定成功: {}", member.getName());
                    } else {
                        log.warn("会员人脸绑定失败，但会员创建成功: {}", member.getName());
                    }
                } else {
                    faceBase64 = null;
                }
                // 3. 统一使用MQTT人员注册或更新到所有启用的设备
                    try {
                        syncMemberToAllDevicesViaMqtt(member, faceBase64,true);
                    } catch (Exception e) {
                        log.error("MQTT同步会员到设备失败: {}", e.getMessage(), e);
                    }
                log.info("会员{}人脸{}成功，已开始MQTT同步到设备", member.getName(), true);

            } catch (Exception e) {
                log.error("会员同步到设备异常，但会员创建成功: {}", member.getName(), e);
            }
        }

        return result;
    }

    /**
     * 绑定会员人脸信息（统一逻辑版本）
     */
    @Transactional
    public String bindMemberFaceUnified(Long memberId, MultipartFile imageFile) {
        try {
            // 获取会员信息
            Member member = getMemberById(memberId);
            if (member == null) {
                throw new RuntimeException("会员不存在");
            }
            
            // 验证图片文件
            if (imageFile.isEmpty()) {
                throw new RuntimeException("请选择图片文件");
            }
            
            String contentType = imageFile.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                throw new RuntimeException("只能上传图片文件");
            }
            
            if (imageFile.getSize() > 5 * 1024 * 1024) { // 5MB
                throw new RuntimeException("图片文件过大，请选择小于5MB的文件");
            }
            
            // 将图片转换为Base64
            byte[] imageBytes = imageFile.getBytes();
            String faceBase64 = Base64.getEncoder().encodeToString(imageBytes);
            
            // 1. 存储到数据库（使用FaceRecognitionService）
            boolean dbResult;
            boolean isUpdate = member.getFaceBindingStatus() != null && member.getFaceBindingStatus() == 1;
            
            if (isUpdate) {
                // 更新现有人脸信息
                dbResult = faceRecognitionService.updateMemberFace(memberId, imageFile);
            } else {
                // 绑定新的人脸信息
                dbResult = faceRecognitionService.bindMemberFace(memberId, imageFile);
            }
            
            if (!dbResult) {
                throw new RuntimeException("人脸信息保存到数据库失败");
            }
            
            // 2. 更新会员的人脸绑定状态
            member.setFaceBindingStatus(1);
            updateMember(member);
            

            return faceBase64;
            
        } catch (Exception e) {
            log.error("处理人脸信息失败", e);
            throw new RuntimeException("处理人脸信息失败: " + e.getMessage());
        }
    }
    

    
    /**
     * 使用MQTT同步会员到所有启用的设备
     * @param member 会员信息
     * @param faceBase64 人脸图片Base64
     * @param isAddPerson true=人员注册，false=人员更新
     *                    todo检查创建的规则
     */
    private void syncMemberToAllDevicesViaMqtt(Member member, String faceBase64, boolean isAddPerson) {
        try {
            if (member == null) {
                log.error("会员信息为空");
                return;
            }
            
            // 获取所有启用的设备
            List<AccessControlDevice> devices = accessControlDeviceService.list(
                new LambdaQueryWrapper<AccessControlDevice>()
                    .eq(AccessControlDevice::getEnabled, 1)
                    .eq(AccessControlDevice::getDeleted, 0)
            );
            
            if (devices.isEmpty()) {
                log.warn("没有找到启用的设备");
                return;
            }
            
            // 添加详细日志追踪设备信息
            log.info("MQTT同步会员到设备开始: 会员={}, 设备数量={}, 操作类型={}", 
                member.getName(), devices.size(), isAddPerson ? "注册" : "更新");
            for (AccessControlDevice device : devices) {
                log.info("设备信息: ID={}, 名称={}, 序列号={}", 
                    device.getId(), device.getDeviceName(), device.getSerialNumber());
            }
            
            int successCount = 0;
            int failCount = 0;
            
            for (AccessControlDevice device : devices) {
                try {
                    if (isAddPerson) {
                        // 使用MQTT人员注册
                        log.info("开始为设备{}生成人员注册请求: 会员ID={}", device.getSerialNumber(), member.getId());
                        MqttPersonRequest.AddPersonRequest request = mqttPersonManagementService.convertMemberToMqttPerson(member.getId(), true);
                        log.info("人员注册请求已生成，开始发送到设备: {}", device.getSerialNumber());
                        CompletableFuture<MqttMessage> future = mqttPersonManagementService.addPerson(device, request);
                        
                        // 异步处理结果
                        future.whenComplete((response, throwable) -> {
                            if (throwable != null) {
                                log.error("MQTT人员注册到设备{}失败: {}", device.getDeviceName(), throwable.getMessage());
                            } else if (response.getCode() == 0) {
                                log.info("MQTT人员注册到设备{}成功: {}", device.getDeviceName(), member.getName());
                            } else {
                                log.warn("MQTT人员注册到设备{}失败: {}", device.getDeviceName(), response.getMessage());
                            }
                        });
                        
                        successCount++; // 发送成功计数
                        
                    } else {
                        // 使用MQTT人员更新
                        MqttPersonRequest.UpdatePersonRequest request = new MqttPersonRequest.UpdatePersonRequest();
                        MqttPersonRequest.PersonInfo person = new MqttPersonRequest.PersonInfo();
                        person.setPersonId(String.valueOf(member.getId()));
                        person.setName(member.getName());
                        person.setCardNo(member.getMemberNumber());
                        request.setPerson(person);
                        
                        // 设置人脸信息
                        if (faceBase64 != null && !faceBase64.isEmpty()) {
                            MqttPersonRequest.FaceInfo faceInfo = new MqttPersonRequest.FaceInfo();
                            faceInfo.setRegisterId("face_" + member.getId());
                            faceInfo.setImage(faceBase64);
                            request.setFace(List.of(faceInfo));
                        }

                        CompletableFuture<MqttMessage> future = mqttPersonManagementService.updatePerson(device, request);
                        
                        // 异步处理结果
                        future.whenComplete((response, throwable) -> {
                            if (throwable != null) {
                                log.error("MQTT人员更新到设备{}失败: {}", device.getDeviceName(), throwable.getMessage());
                            } else if (response.getCode() == 0) {
                                log.info("MQTT人员更新到设备{}成功: {}", device.getDeviceName(), member.getName());
                            } else {
                                log.warn("MQTT人员更新到设备{}失败: {}", device.getDeviceName(), response.getMessage());
                            }
                        });
                        
                        successCount++; // 发送成功计数
                    }
                    
                } catch (Exception e) {
                    failCount++;
                    log.error("MQTT同步会员{}到设备{}异常: {}", member.getName(), device.getDeviceName(), e.getMessage(), e);
                }
            }
            
            String operation = isAddPerson ? "注册" : "更新";
            log.info("MQTT{}会员{}完成: 发送{}台，失败{}台", operation, member.getName(), successCount, failCount);
            
        } catch (Exception e) {
            log.error("MQTT同步会员到设备失败", e);
        }
    }
    
    /**
     * 通过MQTT从所有设备删除会员（与deletePerson一致）
     * @param member 会员信息
     */
    private void deleteMemberFromAllDevicesViaMqtt(Member member) {
        try {
            // 获取所有启用的设备
            List<AccessControlDevice> devices = accessControlDeviceService.getEnabledDevices();
            if (devices.isEmpty()) {
                log.warn("没有可用的设备进行删除同步");
                return;
            }
            
            int successCount = 0;
            int failCount = 0;
            
            for (AccessControlDevice device : devices) {
                try {
                    // 使用MQTT人员删除
                    MqttPersonRequest.DeletePersonRequest request = new MqttPersonRequest.DeletePersonRequest();
                    request.setPersonId(List.of(String.valueOf(member.getId())));
                    
                    CompletableFuture<MqttMessage> future = mqttPersonManagementService.deletePerson(device, request);
                    
                    // 异步处理结果
                    future.whenComplete((response, throwable) -> {
                        if (throwable != null) {
                            log.error("MQTT人员删除从设备{}失败: {}", device.getDeviceName(), throwable.getMessage());
                        } else if (response.getCode() == 0) {
                            log.info("MQTT人员删除从设备{}成功: {}", device.getDeviceName(), member.getName());
                        } else {
                            log.warn("MQTT人员删除从设备{}失败: {}", device.getDeviceName(), response.getMessage());
                        }
                    });
                    
                    successCount++; // 发送成功计数
                    
                } catch (Exception e) {
                    log.error("删除会员{}从设备{}失败", member.getName(), device.getDeviceName(), e);
                    failCount++;
                }
            }
            
            log.info("MQTT删除会员{}完成: 发送{}台，失败{}台", member.getName(), successCount, failCount);
            
        } catch (Exception e) {
            log.error("MQTT删除会员从所有设备失败", e);
        }
    }

} 