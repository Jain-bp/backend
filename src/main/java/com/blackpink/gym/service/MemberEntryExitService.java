package com.blackpink.gym.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blackpink.gym.entity.MemberEntryExitRecord;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 用户进出场服务接口
 */
public interface MemberEntryExitService {

    /**
     * 处理设备识别回调，记录进出场
     */
    void handleIdentifyCallback(Map<String, Object> callbackData);

    /**
     * 分页查询进出场记录
     */
    IPage<MemberEntryExitRecord> getRecordsPage(Page<MemberEntryExitRecord> page,
                                                String memberNo,
                                                String memberName,
                                                Long deviceId,
                                                String recordType,
                                                String identifyResult,
                                                LocalDateTime startTime,
                                                LocalDateTime endTime);

    /**
     * 获取会员最后一次进场记录（未出场）
     */
    MemberEntryExitRecord getLastEntryRecord(String memberNo);

    /**
     * 统计指定时间段内的进出场次数
     */
    Map<String, Object> getEntryExitStatistics(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 获取当前在场人数
     */
    Integer getCurrentPresentCount();

    /**
     * 获取会员的进出场统计
     */
    List<Map<String, Object>> getMemberStatistics(String memberNo, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 手动记录进出场
     */
    void recordManualEntryExit(String memberNo, String recordType, Long deviceId, String remark);

    /**
     * 处理计费逻辑
     */
    void processBilling(Long recordId);

    /**
     * 获取实时在场会员列表
     */
    List<Map<String, Object>> getCurrentPresentMembers();
} 