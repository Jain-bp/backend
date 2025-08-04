package com.blackpink.gym.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blackpink.gym.common.PageQuery;
import com.blackpink.gym.common.Result;
import com.blackpink.gym.entity.MemberEntryExitRecord;
import com.blackpink.gym.service.MemberEntryExitService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 用户进出场记录控制器
 */
@Slf4j
@RestController
@RequestMapping("/member-entry-exit")
public class MemberEntryExitController {

    @Autowired
    private MemberEntryExitService entryExitService;

    /**
     * 分页查询进出场记录
     */
    @GetMapping("/records")
    public Result<?> getRecords(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String memberNo,
            @RequestParam(required = false) String memberName,
            @RequestParam(required = false) Long deviceId,
            @RequestParam(required = false) String recordType,
            @RequestParam(required = false) String identifyResult,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime
    ) {
        try {
            Page<MemberEntryExitRecord> page = new Page<>(current, size);
            return Result.success(entryExitService.getRecordsPage(
                    page, memberNo, memberName, deviceId, recordType, identifyResult, startTime, endTime));
        } catch (Exception e) {
            log.error("查询进出场记录失败", e);
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 获取进出场统计
     */
    @GetMapping("/statistics")
    public Result<?> getStatistics(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime
    ) {
        try {
            // 如果没有指定时间范围，默认查询今天
            if (startTime == null) {
                startTime = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
            }
            if (endTime == null) {
                endTime = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);
            }

            Map<String, Object> statistics = entryExitService.getEntryExitStatistics(startTime, endTime);
            Integer currentPresentCount = entryExitService.getCurrentPresentCount();
            
            statistics.put("currentPresentCount", currentPresentCount);
            
            return Result.success(statistics);
        } catch (Exception e) {
            log.error("查询进出场统计失败", e);
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 获取会员统计
     */
    @GetMapping("/member-statistics")
    public Result<?> getMemberStatistics(
            @RequestParam(required = false) String memberNo,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime
    ) {
        try {
            // 如果没有指定时间范围，默认查询本月
            if (startTime == null) {
                startTime = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
            }
            if (endTime == null) {
                endTime = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);
            }

            List<Map<String, Object>> statistics = entryExitService.getMemberStatistics(memberNo, startTime, endTime);
            return Result.success(statistics);
        } catch (Exception e) {
            log.error("查询会员统计失败", e);
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 获取当前在场会员列表
     */
    @GetMapping("/present-members")
    public Result<?> getPresentMembers() {
        try {
            List<Map<String, Object>> presentMembers = entryExitService.getCurrentPresentMembers();
            return Result.success(presentMembers);
        } catch (Exception e) {
            log.error("查询在场会员失败", e);
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 手动记录进出场
     */
    @PostMapping("/manual-record")
    public Result<?> recordManualEntryExit(
            @RequestParam String memberNo,
            @RequestParam String recordType,
            @RequestParam Long deviceId,
            @RequestParam(required = false) String remark
    ) {
        try {
            entryExitService.recordManualEntryExit(memberNo, recordType, deviceId, remark);
            return Result.success("记录成功");
        } catch (Exception e) {
            log.error("手动记录进出场失败", e);
            return Result.error("记录失败: " + e.getMessage());
        }
    }

    /**
     * 处理计费
     */
    @PostMapping("/process-billing/{recordId}")
    public Result<?> processBilling(@PathVariable Long recordId) {
        try {
            entryExitService.processBilling(recordId);
            return Result.success("处理成功");
        } catch (Exception e) {
            log.error("处理计费失败", e);
            return Result.error("处理失败: " + e.getMessage());
        }
    }

    /**
     * 设备识别回调接口
     * 这个接口接收设备的识别回调数据，自动记录进出场
     */
    @PostMapping("/device-identify/callback")
    public Result<?> handleDeviceIdentifyCallback(@RequestBody Map<String, Object> callbackData) {
        try {
            log.info("收到设备识别回调: {}", callbackData);
            
            entryExitService.handleIdentifyCallback(callbackData);
            
            // 返回设备期望的响应格式
            return Result.success("回调处理成功");
        } catch (Exception e) {
            log.error("处理设备识别回调失败", e);
            return Result.error("回调处理失败: " + e.getMessage());
        }
    }
} 