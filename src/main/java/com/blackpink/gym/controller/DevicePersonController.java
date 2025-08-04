package com.blackpink.gym.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.blackpink.gym.common.Result;
import com.blackpink.gym.entity.DevicePerson;
import com.blackpink.gym.entity.Member;
import com.blackpink.gym.entity.AccessControlDevice;
import com.blackpink.gym.service.DevicePersonService;
import com.blackpink.gym.service.MemberService;
import com.blackpink.gym.service.AccessControlDeviceService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * 设备人员管理控制器
 * 基于会员-设备关联的人员管理，使用member_no关联会员和设备人员
 */
@RestController
@RequestMapping("/device-person")
public class DevicePersonController {

    private final DevicePersonService devicePersonService;
    private final MemberService memberService;
    private final AccessControlDeviceService accessControlDeviceService;
    
    public DevicePersonController(DevicePersonService devicePersonService,
                                 MemberService memberService,
                                 AccessControlDeviceService accessControlDeviceService) {
        this.devicePersonService = devicePersonService;
        this.memberService = memberService;
        this.accessControlDeviceService = accessControlDeviceService;
    }

    /**
     * 获取会员设备关联列表（整合数据）
     * 显示所有会员及其在各设备中的注册状态
     */
    @GetMapping("/member-device-list")
    public Result<IPage<Map<String, Object>>> getMemberDeviceList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long deviceId,
            @RequestParam(required = false) String memberName,
            @RequestParam(required = false) String memberNumber,
            @RequestParam(required = false) Integer faceBindingStatus) {
        
        try {
            IPage<Map<String, Object>> result = devicePersonService.getMemberDeviceIntegratedList(
                page, size, deviceId, memberName, memberNumber, faceBindingStatus);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("获取会员设备关联列表失败: " + e.getMessage());
        }
    }

    /**
     * 为会员绑定人脸并注册到设备
     * 绑定人脸意味着在设备中进行注册，使用member_no作为设备人员ID
     */
    @PostMapping("/bind-face-and-register")
    public Result<String> bindFaceAndRegisterToDevice(@RequestBody Map<String, Object> request) {
        try {
            Long memberId = Long.valueOf(request.get("memberId").toString());
            Long deviceId = Long.valueOf(request.get("deviceId").toString());
            String faceImageData = (String) request.get("faceImageData");
            Map<String, Object> permissions = (Map<String, Object>) request.get("permissions");
            
            String result = devicePersonService.bindFaceAndRegisterToDevice(memberId, deviceId, faceImageData, permissions);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("人脸绑定并注册到设备失败: " + e.getMessage());
        }
    }



    /**
     * 从设备注销会员
     * 解除人脸绑定并从设备中删除
     */
    @PostMapping("/unregister-from-device")
    public Result<String> unregisterFromDevice(@RequestBody Map<String, Object> request) {
        try {
            Long memberId = Long.valueOf(request.get("memberId").toString());
            Long deviceId = Long.valueOf(request.get("deviceId").toString());
            
            String result = devicePersonService.unregisterMemberFromDevice(memberId, deviceId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("从设备注销会员失败: " + e.getMessage());
        }
    }

    /**
     * 批量注册会员到设备
     */
    @PostMapping("/batch-register-to-device")
    public Result<Map<String, Object>> batchRegisterToDevice(@RequestBody Map<String, Object> request) {
        try {
            List<Long> memberIds = (List<Long>) request.get("memberIds");
            Long deviceId = Long.valueOf(request.get("deviceId").toString());
            Map<String, Object> defaultPermissions = (Map<String, Object>) request.get("defaultPermissions");
            
            Map<String, Object> result = devicePersonService.batchRegisterMembersToDevice(memberIds, deviceId, defaultPermissions);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("批量注册会员到设备失败: " + e.getMessage());
        }
    }

    /**
     * 同步会员状态到设备
     * 根据会员的最新信息更新设备中的人员信息
     */
    @PostMapping("/sync-member-to-device")
    public Result<String> syncMemberToDevice(@RequestBody Map<String, Object> request) {
        try {
            Long memberId = Long.valueOf(request.get("memberId").toString());
            Long deviceId = Long.valueOf(request.get("deviceId").toString());
            
            String result = devicePersonService.syncMemberInfoToDevice(memberId, deviceId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("同步会员信息到设备失败: " + e.getMessage());
        }
    }

    /**
     * 获取会员在指定设备中的注册状态
     */
    @GetMapping("/member-device-status")
    public Result<Map<String, Object>> getMemberDeviceStatus(
            @RequestParam Long memberId,
            @RequestParam Long deviceId) {
        try {
            Map<String, Object> status = devicePersonService.getMemberDeviceRegistrationStatus(memberId, deviceId);
            return Result.success(status);
        } catch (Exception e) {
            return Result.error("获取会员设备状态失败: " + e.getMessage());
        }
    }

    /**
     * 获取设备中所有已注册的会员信息
     */
    @GetMapping("/device-registered-members")
    public Result<List<Map<String, Object>>> getDeviceRegisteredMembers(@RequestParam Long deviceId) {
        try {
            List<Map<String, Object>> members = devicePersonService.getRegisteredMembersInDevice(deviceId);
            return Result.success(members);
        } catch (Exception e) {
            return Result.error("获取设备已注册会员失败: " + e.getMessage());
        }
    }

    /**
     * 检查会员是否需要同步到设备
     * 比较数据库和设备中的信息差异
     */
    @GetMapping("/check-member-sync-status")
    public Result<Map<String, Object>> checkMemberSyncStatus(
            @RequestParam Long memberId,
            @RequestParam Long deviceId) {
        try {
            Map<String, Object> syncStatus = devicePersonService.checkMemberSyncStatus(memberId, deviceId);
            return Result.success(syncStatus);
        } catch (Exception e) {
            return Result.error("检查会员同步状态失败: " + e.getMessage());
        }
    }

    /**
     * 获取会员人脸绑定历史
     */
    @GetMapping("/member-face-binding-history")
    public Result<List<Map<String, Object>>> getMemberFaceBindingHistory(@RequestParam Long memberId) {
        try {
            List<Map<String, Object>> history = devicePersonService.getMemberFaceBindingHistory(memberId);
            return Result.success(history);
        } catch (Exception e) {
            return Result.error("获取会员人脸绑定历史失败: " + e.getMessage());
        }
    }

    /**
     * 更新会员在设备中的权限配置
     */
    @PutMapping("/update-member-device-permissions")
    public Result<String> updateMemberDevicePermissions(@RequestBody Map<String, Object> request) {
        try {
            Long memberId = Long.valueOf(request.get("memberId").toString());
            Long deviceId = Long.valueOf(request.get("deviceId").toString());
            Map<String, Object> permissions = (Map<String, Object>) request.get("permissions");
            
            String result = devicePersonService.updateMemberDevicePermissions(memberId, deviceId, permissions);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("更新会员设备权限失败: " + e.getMessage());
        }
    }

    /**
     * 从设备查询人员信息（兼容旧接口）
     */
    @GetMapping("/query-from-device")
    public Result<Map<String, Object>> queryPersonFromDevice(
            @RequestParam Long deviceId,
            @RequestParam(required = false) String personId) {
        
        try {
            Map<String, Object> result = devicePersonService.queryPersonFromDevice(deviceId, personId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("从设备查询人员失败: " + e.getMessage());
        }
    }

    /**
     * 获取设备人员列表（从设备查询）
     */
    @GetMapping("/list-from-device")
    public Result<List<Map<String, Object>>> getDevicePersonListFromDevice(@RequestParam Long deviceId) {
        try {
            List<Map<String, Object>> persons = devicePersonService.getDevicePersonListFromDevice(deviceId);
            return Result.success(persons);
        } catch (Exception e) {
            return Result.error("获取设备人员列表失败: " + e.getMessage());
        }
    }

    /**
     * 获取统计信息
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics(@RequestParam(required = false) Long deviceId) {
        try {
            Map<String, Object> statistics = devicePersonService.getMemberDeviceStatistics(deviceId);
            return Result.success(statistics);
        } catch (Exception e) {
            return Result.error("获取统计信息失败: " + e.getMessage());
        }
    }

    /**
     * 获取设备列表
     */
    @GetMapping("/devices")
    public Result<List<AccessControlDevice>> getDeviceList() {
        try {
            List<AccessControlDevice> devices = accessControlDeviceService.list();
            return Result.success(devices);
        } catch (Exception e) {
            return Result.error("获取设备列表失败: " + e.getMessage());
        }
    }

    /**
     * 获取会员列表
     */
    @GetMapping("/members")
    public Result<IPage<Member>> getMemberList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String memberName,
            @RequestParam(required = false) String memberNumber) {
        try {
            IPage<Member> members = memberService.getMemberPage(page, size, memberName, memberNumber);
            return Result.success(members);
        } catch (Exception e) {
            return Result.error("获取会员列表失败: " + e.getMessage());
        }
    }

    /**
     * 获取设备人员列表（数据库）
     */
    @GetMapping("/list")
    public Result<IPage<DevicePerson>> getDevicePersonList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long deviceId,
            @RequestParam(required = false) String personName,
            @RequestParam(required = false) String personPhone,
            @RequestParam(required = false) Integer syncStatus) {
        
        try {
            IPage<DevicePerson> result = devicePersonService.getDevicePersonPage(
                page, size, deviceId, personName, personPhone, syncStatus);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("获取设备人员列表失败: " + e.getMessage());
        }
    }

    /**
     * 新增设备人员
     */
    @PostMapping
    public Result<String> createDevicePerson(@RequestBody DevicePerson devicePerson) {
        try {
            boolean result = devicePersonService.save(devicePerson);
            return result ? Result.success("新增成功") : Result.error("新增失败");
        } catch (Exception e) {
            return Result.error("新增设备人员失败: " + e.getMessage());
        }
    }

    /**
     * 更新设备人员
     */
    @PutMapping("/{id}")
    public Result<String> updateDevicePerson(@PathVariable Long id, @RequestBody DevicePerson devicePerson) {
        try {
            devicePerson.setId(id);
            boolean result = devicePersonService.updateById(devicePerson);
            return result ? Result.success("更新成功") : Result.error("更新失败");
        } catch (Exception e) {
            return Result.error("更新设备人员失败: " + e.getMessage());
        }
    }

    /**
     * 删除设备人员
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteDevicePerson(@PathVariable Long id) {
        try {
            boolean result = devicePersonService.removeById(id);
            return result ? Result.success("删除成功") : Result.error("删除失败");
        } catch (Exception e) {
            return Result.error("删除设备人员失败: " + e.getMessage());
        }
    }

    /**
     * 批量删除设备人员
     */
    @DeleteMapping("/batch")
    public Result<String> batchDeleteDevicePerson(@RequestBody List<Long> ids) {
        try {
            boolean result = devicePersonService.removeByIds(ids);
            return result ? Result.success("批量删除成功") : Result.error("批量删除失败");
        } catch (Exception e) {
            return Result.error("批量删除设备人员失败: " + e.getMessage());
        }
    }

    /**
     * 批量同步设备人员到设备
     */
    @PostMapping("/batch-sync")
    public Result<String> batchSyncDevicePerson(@RequestBody List<Long> ids) {
        try {
            Map<String, Object> result = devicePersonService.batchSyncToDevice(ids);
            return Result.success("批量同步完成，成功: " + result.get("success") + "，失败: " + result.get("failed"));
        } catch (Exception e) {
            return Result.error("批量同步失败: " + e.getMessage());
        }
    }

    /**
     * 批量修复会员设备状态不一致问题
     * 检查数据库状态与设备实际状态，修复不一致的数据
     */
    @PostMapping("/batch-fix-member-device-status")
    public Result<Map<String, Object>> batchFixMemberDeviceStatus(@RequestBody Map<String, Object> request) {
        try {
            Long deviceId = Long.valueOf(request.get("deviceId").toString());
            Map<String, Object> result = devicePersonService.batchFixMemberDeviceStatus(deviceId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("批量修复会员设备状态失败: " + e.getMessage());
        }
    }

    /**
     * 检查并修复单个会员的设备状态
     */
    @PostMapping("/fix-member-device-status")
    public Result<Map<String, Object>> fixMemberDeviceStatus(@RequestBody Map<String, Object> request) {
        try {
            Long memberId = Long.valueOf(request.get("memberId").toString());
            Long deviceId = Long.valueOf(request.get("deviceId").toString());
            Map<String, Object> result = devicePersonService.fixMemberDeviceStatus(memberId, deviceId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("修复会员设备状态失败: " + e.getMessage());
        }
    }

    /**
     * 获取设备为主的人员列表（优先从设备获取数据）
     * 先从设备查询人员，再关联会员信息
     */
    @GetMapping("/device-primary-list")
    public Result<IPage<Map<String, Object>>> getDevicePrimaryPersonList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam Long deviceId,
            @RequestParam(required = false) String personName,
            @RequestParam(required = false) String personId) {
        
        try {
            IPage<Map<String, Object>> result = devicePersonService.getDevicePrimaryPersonList(
                page, size, deviceId, personName, personId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("获取设备人员列表失败: " + e.getMessage());
        }
    }

    /**
     * 获取设备人员详情（移到最后避免路径冲突）
     */
    @GetMapping("/{id}")
    public Result<DevicePerson> getDevicePersonById(@PathVariable Long id) {
        try {
            DevicePerson devicePerson = devicePersonService.getById(id);
            return devicePerson != null ? Result.success(devicePerson) : Result.error("设备人员不存在");
        } catch (Exception e) {
            return Result.error("获取设备人员详情失败: " + e.getMessage());
        }
    }
} 