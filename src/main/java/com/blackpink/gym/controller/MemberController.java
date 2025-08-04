package com.blackpink.gym.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.blackpink.gym.common.Result;
import com.blackpink.gym.entity.Member;
import com.blackpink.gym.service.MemberService;
import com.blackpink.gym.service.FaceRecognitionService;
import com.blackpink.gym.mapper.CheckinRecordMapper;
import com.blackpink.gym.entity.CheckinRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import jakarta.servlet.http.HttpServletRequest;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;

/**
 * 会员控制器
 */
@RestController
@RequestMapping("/member")
@CrossOrigin(origins = "*")
public class MemberController {

    @Autowired
    private MemberService memberService;

    @Autowired
    private FaceRecognitionService faceRecognitionService;

    @Autowired
    private CheckinRecordMapper checkinRecordMapper;

    /**
     * 分页查询会员列表
     */
    @GetMapping("/page")
    public Result<IPage<Member>> getMemberPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String memberNumber,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String membershipType,
            @RequestParam(required = false) Integer status) {
        
        try {
            IPage<Member> page = memberService.getMemberPage(current, size, memberNumber, name, phone, membershipType, status);
            return Result.success("查询成功", page);
        } catch (Exception e) {
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 根据ID获取会员详情
     */
    @GetMapping("/{id}")
    public Result<Member> getMemberById(@PathVariable Long id) {
        try {
            Member member = memberService.getMemberById(id);
            if (member != null) {
                return Result.success("查询成功", member);
            } else {
                return Result.error("会员不存在");
            }
        } catch (Exception e) {
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 记录会员扫码进出
     */
    @PostMapping("/record-access")
    public Result<Map<String, Object>> recordAccess(@RequestBody Map<String, Object> request) {
        try {
            String deviceKey = (String) request.get("deviceKey");
            String memberNo = (String) request.get("memberNo");
            
            if (deviceKey == null || memberNo == null) {
                return Result.error("参数不完整");
            }
            
            // 查找会员信息
            Member member = memberService.findByMemberNumber(memberNo);
            if (member == null) {
                return Result.error("会员不存在");
            }
            
            // 检查会员类型是否为计时收费
            if (!"MINUTE".equals(member.getMembershipType())) {
                return Result.error("只有计时收费会员可以使用扫码功能");
            }
            
            // 检查会员状态
            if (member.getStatus() != 1) {
                return Result.error("会员状态异常");
            }
            
            // 检查剩余时间
            if (member.getRemainingMinutes() == null || member.getRemainingMinutes() <= 0) {
                return Result.error("剩余时间不足，请先充值");
            }
            
            // 记录进出场（这里简化处理，实际应该判断是进场还是出场）
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("memberNo", memberNo);
            result.put("memberName", member.getName());
            result.put("deviceKey", deviceKey);
            result.put("accessType", "IN"); // 简化处理，实际应该根据最后一次记录判断
            result.put("accessTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            result.put("remainingMinutes", member.getRemainingMinutes());
            
            return Result.success("记录成功", result);
        } catch (Exception e) {
            return Result.error("记录失败: " + e.getMessage());
        }
    }

    /**
     * 获取会员统计信息（小程序端）
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getMemberStatistics() {
        try {
            // 获取今日签到统计
            int todayCheckinCount = checkinRecordMapper.countTodayCheckinTotal();
            
            Map<String, Object> stats = Map.of(
                "todayCheckinCount", todayCheckinCount,
                "todayWorkoutTime", 0, // 暂时设为0，后续可以添加实际计算逻辑
                "todayCalories", 0     // 暂时设为0，后续可以添加实际计算逻辑
            );
            return Result.success(stats);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }



    /**
     * 获取会员统计信息
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getMemberStats() {
        try {
            Map<String, Object> stats = Map.of(
                "total", memberService.countTotal(),
                "statusDistribution", memberService.countByStatus(),
                "typeDistribution", memberService.countByMembershipType(1)
            );
            return Result.success(stats);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据会员编号查找会员
     */
    @GetMapping("/member-number/{memberNumber}")
    public Result<Member> getMemberByNumber(@PathVariable String memberNumber) {
        try {
            Member member = memberService.findByMemberNumber(memberNumber);
            return Result.success("查询成功", member);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据手机号查找会员
     */
    @GetMapping("/phone/{phone}")
    public Result<Member> getMemberByPhone(@PathVariable String phone) {
        try {
            Member member = memberService.findByPhone(phone);
            return Result.success(member);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取即将过期的会员
     */
    @GetMapping("/expiring")
    public Result<List<Member>> getExpiringMembers(@RequestParam(defaultValue = "7") Integer days) {
        try {
            List<Member> expiringMembers = memberService.getExpiringMembers(days);
            return Result.success(expiringMembers);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 导出会员数据
     */
    @GetMapping("/export")
    public Result<String> exportMembers() {
        try {
            // 这里应该实现导出功能
            return Result.success("导出功能正在开发中");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }



    /**
     * 创建会员（支持人脸照片上传）
     */
    @PostMapping("/with-face")
    public Result<Map<String, Object>> createMemberWithFace(
            @RequestParam("name") String name,
            @RequestParam("phone") String phone,
            @RequestParam("gender") Integer gender,
            @RequestParam(value = "idCard", required = false) String idCard,
            @RequestParam(value = "emergencyContact", required = false) String emergencyContact,
            @RequestParam(value = "emergencyPhone", required = false) String emergencyPhone,
            @RequestParam(value = "faceImage", required = false) MultipartFile faceImage) {
        try {
            // 构建会员对象
            Member member = new Member();
            member.setName(name);
            member.setPhone(phone);
            member.setGender(gender);
            member.setIdCard(idCard);
            member.setEmergencyContact(emergencyContact);
            member.setEmergencyPhone(emergencyPhone);

            boolean success = memberService.createMemberWithDeviceSyncAndFace(member, faceImage);
            if (success) {
                Map<String, Object> result = new HashMap<>();
                result.put("id", member.getId());
                result.put("memberNumber", member.getMemberNumber());
                if (faceImage != null) {
                    result.put("message", "创建成功，人脸照片已同步到设备");
                } else {
                    result.put("message", "创建成功，已同步到设备");
                }
                return Result.success(result);
            } else {
                return Result.error("创建失败");
            }
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新会员信息
     */
    @PutMapping("/{id}")
    public Result<String> updateMember(@PathVariable Long id, @RequestBody Member member) {
        try {
            member.setId(id);
            boolean success = memberService.updateMember(member);
            return success ? Result.success("更新成功") : Result.error("更新失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除会员（同时从所有设备注销）
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteMember(@PathVariable Long id) {
        try {
            boolean success = memberService.deleteMemberWithDeviceCleanup(id);
            return success ? Result.success("删除成功，已从所有设备注销") : Result.error("删除失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 会员充值
     */
    @PostMapping("/{id}/recharge")
    public Result<String> rechargeMember(@PathVariable Long id, @RequestBody Map<String, Object> rechargeData) {
        try {
            String rechargeType = (String) rechargeData.get("rechargeType");
            Integer rechargeTime = (Integer) rechargeData.get("rechargeTime");
            String paymentMethod = (String) rechargeData.get("paymentMethod");
            Long operatorId = 1L; // 暂时硬编码

            boolean success = memberService.recharge(id, rechargeType, rechargeTime, paymentMethod, operatorId);
            return success ? Result.success("充值成功") : Result.error("充值失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取支持的充值类型列表（会员管理专用）
     */
    @GetMapping("/recharge-types")
    public Result<List<Map<String, Object>>> getMemberRechargeTypes() {
        List<Map<String, Object>> types = List.of(
            Map.of("code", "TIMING", "name", "计时充值", "unit", "分钟", "description", "按分钟计费，适合短时间使用", "price", "0.5元/分钟"),
            Map.of("code", "TIMES", "name", "次卡充值", "unit", "次", "description", "按次数计费，单次使用", "price", "5元/次"),
            Map.of("code", "MONTHLY", "name", "月卡充值", "unit", "月", "description", "包月服务，适合经常使用", "price", "299元/月"),
            Map.of("code", "QUARTERLY", "name", "季卡充值", "unit", "季", "description", "包季服务，3个月有效期", "price", "799元/季"),
            Map.of("code", "YEARLY", "name", "年卡充值", "unit", "年", "description", "包年服务，最优惠价格", "price", "2999元/年"),
            Map.of("code", "GROUP_PACKAGE", "name", "大客户充值", "unit", "等级", "description", "团包服务，企业客户专享", "price", "9999元/年"),
            Map.of("code", "TRAINER", "name", "私教充值", "unit", "等级", "description", "私教服务，独立私域服务", "price", "19999元/年")
        );
        return Result.success(types);
    }

    /**
     * 会员签到
     */
    @PostMapping("/{id}/checkin")
    public Result<String> checkinMember(@PathVariable Long id) {
        try {
            boolean success = memberService.checkin(id);
            return success ? Result.success("签到成功") : Result.error("签到失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 批量删除会员（同时从所有设备注销）
     */
    @DeleteMapping("/batch")
    public Result<String> deleteBatch(@RequestBody List<Long> ids) {
        try {
            boolean success = memberService.deleteBatch(ids);
            return success ? Result.success("批量删除成功，已从所有设备注销") : Result.error("批量删除失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新会员状态
     */
    @PutMapping("/{id}/status")
    public Result<String> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        try {
            boolean success = memberService.updateStatus(id, status);
            return success ? Result.success("状态更新成功") : Result.error("状态更新失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 人脸识别
     */
    @PostMapping("/face-recognition")
    public Result<Map<String, Object>> faceRecognition(@RequestParam("image") MultipartFile imageFile) {
        try {
            Map<String, Object> result = faceRecognitionService.recognizeFace(imageFile);
            if ((Boolean) result.get("success")) {
                return Result.success("人脸识别成功", result);
            } else {
                return Result.error((String) result.get("message"));
            }
        } catch (Exception e) {
            return Result.error("人脸识别失败: " + e.getMessage());
        }
    }

    /**
     * 刷脸签到
     */
    @PostMapping("/face-checkin")
    public Result<String> faceCheckin(@RequestBody Map<String, Object> request, HttpServletRequest httpRequest) {
        try {
            // 从请求中获取人脸识别数据
            @SuppressWarnings("unchecked")
            Map<String, Object> faceData = (Map<String, Object>) request.get("faceData");
            if (faceData == null || !((Boolean) faceData.get("success"))) {
                return Result.error("人脸识别失败，无法签到");
            }

            // 获取识别到的会员信息
            @SuppressWarnings("unchecked")
            Map<String, Object> memberData = (Map<String, Object>) faceData.get("member");
            Long memberId = Long.valueOf(memberData.get("id").toString());
            Double confidence = (Double) faceData.get("confidence");

            // 检查今日是否已签到
            int todayCheckinCount = checkinRecordMapper.countTodayCheckin(memberId);
            if (todayCheckinCount > 0) {
                return Result.error("今日已签到，请勿重复签到");
            }

            // 创建签到记录
            CheckinRecord checkinRecord = new CheckinRecord();
            checkinRecord.setMemberId(memberId);
            checkinRecord.setMemberNo((String) memberData.get("memberNo"));
            checkinRecord.setMemberName((String) memberData.get("name"));
            checkinRecord.setCheckinType("FACE");
            checkinRecord.setCheckinTime(LocalDateTime.now());
            checkinRecord.setStatus(1);
            checkinRecord.setFaceConfidence(confidence);
            checkinRecord.setDeviceInfo("小程序");
            checkinRecord.setIpAddress(getClientIpAddress(httpRequest));
            checkinRecord.setLocation("健身房");

            // 保存签到记录
            int result = checkinRecordMapper.insert(checkinRecord);
            if (result > 0) {
                return Result.success("刷脸签到成功！");
            } else {
                return Result.error("签到记录保存失败");
            }

        } catch (Exception e) {
            return Result.error("刷脸签到失败: " + e.getMessage());
        }
    }

    /**
     * 普通签到
     */
    @PostMapping("/normal-checkin")
    public Result<String> normalCheckin(@RequestBody Map<String, Object> request, HttpServletRequest httpRequest) {
        try {
            String memberNo = (String) request.get("memberNo");
            if (memberNo == null || memberNo.trim().isEmpty()) {
                return Result.error("会员号不能为空");
            }

            // 根据会员号查找会员
            Member member = memberService.findByMemberNumber(memberNo.trim());
            if (member == null) {
                return Result.error("会员不存在");
            }

            if (member.getStatus() != 1) {
                return Result.error("会员状态异常，无法签到");
            }

            // 检查今日是否已签到
            int todayCheckinCount = checkinRecordMapper.countTodayCheckin(member.getId());
            if (todayCheckinCount > 0) {
                return Result.error("今日已签到，请勿重复签到");
            }

            // 创建签到记录
            CheckinRecord checkinRecord = new CheckinRecord();
            checkinRecord.setMemberId(member.getId());
            checkinRecord.setMemberNo(memberNo.trim()); // 直接使用请求参数中的会员号
            checkinRecord.setMemberName(member.getName());
            checkinRecord.setCheckinType("NORMAL");
            checkinRecord.setCheckinTime(LocalDateTime.now());
            checkinRecord.setStatus(1);
            checkinRecord.setDeviceInfo("小程序");
            checkinRecord.setIpAddress(getClientIpAddress(httpRequest));
            checkinRecord.setLocation("健身房");

            // 保存签到记录
            int result = checkinRecordMapper.insert(checkinRecord);
            if (result > 0) {
                return Result.success("签到成功！");
            } else {
                return Result.error("签到记录保存失败");
            }

        } catch (Exception e) {
            return Result.error("签到失败: " + e.getMessage());
        }
    }







    /**
     * 删除人脸信息
     */
    @DeleteMapping("/{memberId}/face")
    public Result<String> deleteFaceInfo(@PathVariable Long memberId) {
        try {
            // 获取会员信息
            Member member = memberService.getMemberById(memberId);
            if (member == null) {
                return Result.error("会员不存在");
            }
            
            // 使用FaceRecognitionService处理人脸删除
            boolean success = faceRecognitionService.deleteMemberFace(memberId);
            if (success) {
                // 清空会员的人脸绑定状态
                member.setFaceBindingStatus(0);
                memberService.updateMember(member);
                return Result.success("人脸信息删除成功");
            } else {
                return Result.error("人脸信息删除失败");
            }
            
        } catch (Exception e) {
            return Result.error("删除失败: " + e.getMessage());
        }
    }

    /**
     * 检查是否已绑定人脸信息
     */
    @GetMapping("/{memberId}/has-face")
    public Result<Boolean> hasFaceInfo(@PathVariable Long memberId) {
        try {
            boolean hasFace = faceRecognitionService.hasFaceInfo(memberId);
            return Result.success(hasFace);
        } catch (Exception e) {
            return Result.error("检查失败: " + e.getMessage());
        }
    }

    /**
     * 获取会员人脸Base64数据
     */
    @GetMapping("/{memberId}/face-base64")
    public Result<String> getMemberFaceBase64(@PathVariable Long memberId) {
        try {
            String faceBase64 = faceRecognitionService.getMemberFaceBase64(memberId);
            if (faceBase64 != null && !faceBase64.isEmpty()) {
                return Result.success("获取人脸数据成功", faceBase64);
            } else {
                return Result.error("该会员未绑定人脸信息");
            }
        } catch (Exception e) {
            return Result.error("获取失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取会员人脸缩略图
     */
    @GetMapping("/{id}/face-thumbnail")
    public Result<String> getMemberFaceThumbnail(@PathVariable Long id) {
        try {
            String thumbnailBase64 = faceRecognitionService.getMemberFaceThumbnail(id);
            if (thumbnailBase64 != null && !thumbnailBase64.isEmpty()) {
                return Result.success("获取人脸缩略图成功", thumbnailBase64);
            } else {
                return Result.error("该会员暂无人脸信息");
            }
        } catch (Exception e) {
            return Result.error("获取人脸缩略图失败: " + e.getMessage());
        }
    }

    /**
     * 同步会员人脸信息到所有设备
     */
    @PostMapping("/{memberId}/sync-face-to-devices")
    public Result<String> syncFaceToDevices(@PathVariable Long memberId) {
        try {
            boolean success = faceRecognitionService.syncMemberFaceToAllDevices(memberId);
            return success ? Result.success("人脸信息同步到设备成功") : Result.error("人脸信息同步到设备失败");
        } catch (Exception e) {
            return Result.error("同步失败: " + e.getMessage());
        }
    }

    /**
     * 从所有设备删除会员人脸信息
     */
    @DeleteMapping("/{memberId}/face-from-devices")
    public Result<String> deleteFaceFromDevices(@PathVariable Long memberId) {
        try {
            boolean success = faceRecognitionService.deleteMemberFaceFromAllDevices(memberId);
            return success ? Result.success("从设备删除人脸信息成功") : Result.error("从设备删除人脸信息失败");
        } catch (Exception e) {
            return Result.error("删除失败: " + e.getMessage());
        }
    }

    /**
     * 批量同步会员人脸信息到设备
     */
    @PostMapping("/batch-sync-face-to-devices")
    public Result<Map<String, Object>> batchSyncFaceToDevices(@RequestBody List<Long> memberIds) {
        try {
            Map<String, Object> result = new HashMap<>();
            List<Long> successIds = new ArrayList<>();
            List<Long> failIds = new ArrayList<>();
            
            for (Long memberId : memberIds) {
                try {
                    boolean success = faceRecognitionService.syncMemberFaceToAllDevices(memberId);
                    if (success) {
                        successIds.add(memberId);
                    } else {
                        failIds.add(memberId);
                    }
                } catch (Exception e) {
                    failIds.add(memberId);
                }
            }
            
            result.put("successIds", successIds);
            result.put("failIds", failIds);
            result.put("successCount", successIds.size());
            result.put("failCount", failIds.size());
            result.put("total", memberIds.size());
            
            return Result.success("批量同步完成", result);
        } catch (Exception e) {
            return Result.error("批量同步失败: " + e.getMessage());
        }
    }

    /**
     * 获取会员进出场记录（小程序端）
     */
    @GetMapping("/entry-exit-records")
    public Result<Map<String, Object>> getEntryExitRecords(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            HttpServletRequest request) {
        try {
            // 从token中获取当前用户的会员编号
            String token = request.getHeader("Authorization");
            if (token == null || !token.startsWith("Bearer ")) {
                return Result.error("未授权访问");
            }
            
            // 这里应该从token中解析出会员编号，暂时使用固定值
            // 实际应该通过JWT解析或者从session中获取
            String memberNo = "默认会员编号"; // TODO: 从token中获取真实会员编号
            
            // 调用进出场记录服务
            // 由于MemberEntryExitService的方法被注释了，这里先返回模拟数据
            Map<String, Object> result = Map.of(
                "records", List.of(
                    Map.of(
                        "id", 1L,
                        "recordType", "ENTRY",
                        "recordTime", "2025-01-23 08:30:00",
                        "deviceName", "主门闸机",
                        "identifyType", "face",
                        "identifyResult", "SUCCESS",
                        "durationMinutes", 0,
                        "billingAmount", 0.0
                    ),
                    Map.of(
                        "id", 2L,
                        "recordType", "EXIT", 
                        "recordTime", "2025-01-23 10:15:00",
                        "deviceName", "主门闸机",
                        "identifyType", "face",
                        "identifyResult", "SUCCESS",
                        "durationMinutes", 105,
                        "billingAmount", 42.0
                    )
                ),
                "total", 2,
                "current", current,
                "size", size
            );
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("获取进出场记录失败: " + e.getMessage());
        }
    }

    /**
     * 获取会员信息（小程序端）
     */
    @GetMapping("/info")
    public Result<Map<String, Object>> getMemberInfo(HttpServletRequest request) {
        try {
            // 这里应该从token中获取当前用户的会员编号
            // 暂时返回模拟数据
            Map<String, Object> memberInfo = new HashMap<>();
            memberInfo.put("memberName", "张三");
            memberInfo.put("memberNo", "M001");
            memberInfo.put("memberType", "timing"); // timing: 计时卡, limited: 限时卡
            memberInfo.put("balance", 156.80);
            memberInfo.put("validUntil", "2024-12-31");
            memberInfo.put("avatar", "/images/default-avatar.png");
            memberInfo.put("hasFaceRegistered", false);
            memberInfo.put("totalSpent", 1280.50);
            
            return Result.success(memberInfo);
        } catch (Exception e) {
            return Result.error("获取会员信息失败");
        }
    }

    /**
     * 获取今日统计数据（小程序端）
     */
    @GetMapping("/today-stats")
    public Result<Map<String, Object>> getTodayStats() {
        try {
            Map<String, Object> stats = new HashMap<>();
            stats.put("todayDuration", 0); // 今日训练时长（分钟）
            stats.put("todayCalories", 0); // 今日消耗卡路里
            stats.put("currentInGym", false); // 是否在场
            stats.put("todayEntryTime", null); // 今日进场时间
            
            return Result.success(stats);
        } catch (Exception e) {
            return Result.error("获取今日统计失败");
        }
    }

    /**
     * 获取训练统计数据（小程序端）
     */
    @GetMapping("/training-stats")
    public Result<Map<String, Object>> getTrainingStats() {
        try {
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalHours", 45); // 总训练时长
            stats.put("totalDays", 12); // 总训练天数
            stats.put("achievements", 8); // 训练成就
            stats.put("avgDuration", 225); // 平均训练时长（分钟）
            stats.put("thisWeekHours", 8); // 本周训练时长
            stats.put("thisMonthHours", 32); // 本月训练时长
            
            return Result.success(stats);
        } catch (Exception e) {
            return Result.error("获取训练统计失败");
        }
    }

    /**
     * 获取充值记录（小程序端）
     */
    @GetMapping("/recharge-history")
    public Result<List<Map<String, Object>>> getRechargeHistory(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        try {
            List<Map<String, Object>> records = new ArrayList<>();
            
            // 模拟充值记录数据
            Map<String, Object> record1 = new HashMap<>();
            record1.put("id", 1);
            record1.put("amount", 300.00);
            record1.put("bonus", 30.00);
            record1.put("totalAmount", 330.00);
            record1.put("rechargeTime", "2024-01-15 14:30:00");
            record1.put("status", "SUCCESS");
            records.add(record1);
            
            Map<String, Object> record2 = new HashMap<>();
            record2.put("id", 2);
            record2.put("amount", 999.00);
            record2.put("bonus", 201.00);
            record2.put("totalAmount", 1200.00);
            record2.put("rechargeTime", "2024-01-01 10:15:00");
            record2.put("status", "SUCCESS");
            records.add(record2);
            
            return Result.success(records);
        } catch (Exception e) {
            return Result.error("获取充值记录失败");
        }
    }

    /**
     * 获取训练记录（小程序端）
     */
    @GetMapping("/training-records")
    public Result<List<Map<String, Object>>> getTrainingRecords(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        try {
            List<Map<String, Object>> records = new ArrayList<>();
            
            // 模拟训练记录数据
            Map<String, Object> record1 = new HashMap<>();
            record1.put("id", 1);
            record1.put("date", "2024-01-20");
            record1.put("entryTime", "18:30:00");
            record1.put("exitTime", "20:15:00");
            record1.put("duration", 105); // 分钟
            record1.put("calories", 450);
            record1.put("cost", 42.00);
            records.add(record1);
            
            Map<String, Object> record2 = new HashMap<>();
            record2.put("id", 2);
            record2.put("date", "2024-01-18");
            record2.put("entryTime", "19:00:00");
            record2.put("exitTime", "21:30:00");
            record2.put("duration", 150); // 分钟
            record2.put("calories", 680);
            record2.put("cost", 60.00);
            records.add(record2);
            
            return Result.success(records);
        } catch (Exception e) {
            return Result.error("获取训练记录失败");
        }
    }

    /**
     * 会员签到（小程序端）
     */
    @PostMapping("/checkin")
    public Result<Map<String, Object>> memberCheckin() {
        try {
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("checkinTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            result.put("location", "BlackPink铁馆");
            result.put("message", "签到成功");
            
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("签到失败");
        }
    }

    /**
     * 获取签到记录（小程序端）
     */
    @GetMapping("/checkin-records")
    public Result<List<Map<String, Object>>> getCheckinRecords(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        try {
            List<Map<String, Object>> records = new ArrayList<>();
            
            // 模拟签到记录数据
            Map<String, Object> record1 = new HashMap<>();
            record1.put("id", 1);
            record1.put("checkinTime", "2024-01-20 18:30:00");
            record1.put("location", "BlackPink铁馆");
            record1.put("type", "ENTRY");
            records.add(record1);
            
            Map<String, Object> record2 = new HashMap<>();
            record2.put("id", 2);
            record2.put("checkinTime", "2024-01-20 20:15:00");
            record2.put("location", "BlackPink铁馆");
            record2.put("type", "EXIT");
            records.add(record2);
            
            return Result.success(records);
        } catch (Exception e) {
            return Result.error("获取签到记录失败");
        }
    }

    /**
     * 获取最近记录（小程序端）
     */
    @GetMapping("/recent-records")
    public Result<Map<String, Object>> getRecentRecords() {
        try {
            Map<String, Object> records = new HashMap<>();
            
            // 最近训练记录
            List<Map<String, Object>> recentTraining = new ArrayList<>();
            Map<String, Object> training = new HashMap<>();
            training.put("date", "2024-01-20");
            training.put("duration", 105);
            training.put("calories", 450);
            recentTraining.add(training);
            
            // 最近充值记录
            List<Map<String, Object>> recentRecharge = new ArrayList<>();
            Map<String, Object> recharge = new HashMap<>();
            recharge.put("amount", 300.00);
            recharge.put("time", "2024-01-15 14:30:00");
            recentRecharge.add(recharge);
            
            records.put("recentTraining", recentTraining);
            records.put("recentRecharge", recentRecharge);
            
            return Result.success(records);
        } catch (Exception e) {
            return Result.error("获取最近记录失败");
        }
    }

    /**
     * 获取客户端IP地址
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String ipAddress = request.getHeader("X-Forwarded-For");
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getHeader("Proxy-Client-IP");
        }
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getRemoteAddr();
        }
        return ipAddress;
    }

} 