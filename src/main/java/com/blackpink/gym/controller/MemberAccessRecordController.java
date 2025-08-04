package com.blackpink.gym.controller;

import com.blackpink.gym.annotation.RequirePermission;
import com.blackpink.gym.common.PageQuery;
import com.blackpink.gym.common.Result;
import com.blackpink.gym.entity.MemberAccessRecord;
import com.blackpink.gym.service.MemberAccessRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 会员进出记录控制器
 */
@RestController
@RequestMapping("/member-access-record")
public class MemberAccessRecordController {
    
    @Autowired
    private MemberAccessRecordService memberAccessRecordService;
    
    /**
     * 分页查询会员进出记录
     * 
     * @param page 页码
     * @param size 每页大小
     * @param memberNo 会员编号
     * @param memberName 会员姓名
     * @param deviceKey 设备标识
     * @param accessType 进出类型
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 分页结果
     */
    @GetMapping("/list")
    @RequirePermission("member_access_record:list")
    public Result<Map<String, Object>> listMemberAccessRecords(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String memberNo,
            @RequestParam(required = false) String memberName,
            @RequestParam(required = false) String deviceKey,
            @RequestParam(required = false) String accessType,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        
        PageQuery pageQuery = new PageQuery();
        pageQuery.setCurrent(page);
        pageQuery.setSize(size);
        Map<String, Object> result = memberAccessRecordService.listMemberAccessRecords(
            pageQuery, memberNo, memberName, deviceKey, accessType, startTime, endTime);
        
        return Result.success(result);
    }
    
    /**
     * 获取会员进出统计信息
     * 
     * @param memberNo 会员编号
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计结果
     */
    @GetMapping("/stats")
    @RequirePermission("member_access_record:stats")
    public Result<Map<String, Object>> getMemberAccessStats(
            @RequestParam(required = false) String memberNo,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        
        Map<String, Object> result = memberAccessRecordService.getMemberAccessStatistics(
            memberNo, startTime, endTime);
        
        return Result.success(result);
    }
    
    /**
     * 获取会员最近进出记录
     * 
     * @param memberNo 会员编号
     * @param limit 记录数量限制
     * @return 最近记录
     */
    @GetMapping("/recent")
    @RequirePermission("member_access_record:recent")
    public Result<List<MemberAccessRecord>> getRecentMemberAccessRecords(
            @RequestParam(required = false) String memberNo,
            @RequestParam(defaultValue = "10") Integer limit) {
        
        List<MemberAccessRecord> result = memberAccessRecordService.getTodayAccessRecords(memberNo);
        
        return Result.success(result);
    }
    
    /**
     * 获取会员进出记录详情
     * 
     * @param id 记录ID
     * @return 记录详情
     */
    @GetMapping("/{id}")
    @RequirePermission("member_access_record:detail")
    public Result<MemberAccessRecord> getMemberAccessRecordById(@PathVariable Long id) {
        // 简化实现，返回空对象
        return Result.success(new MemberAccessRecord());
    }
} 