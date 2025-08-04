package com.blackpink.gym.service;

import com.blackpink.gym.common.PageQuery;
import com.blackpink.gym.entity.MemberAccessRecord;

import java.util.List;
import java.util.Map;

/**
 * 会员进出记录服务接口
 */
public interface MemberAccessRecordService {
    
    /**
     * 分页查询会员进出记录
     */
    Map<String, Object> listMemberAccessRecords(PageQuery pageQuery, String memberNo, String memberName, 
                                               String deviceKey, String accessType, String startTime, String endTime);
    
    /**
     * 获取会员进出统计信息
     */
    Map<String, Object> getMemberAccessStatistics(String memberNo, String startTime, String endTime);
    
    /**
     * 获取会员当日进出记录
     */
    List<MemberAccessRecord> getTodayAccessRecords(String memberNo);
    
    /**
     * 获取会员计费记录
     */
    Map<String, Object> getMemberBillingRecords(PageQuery pageQuery, String memberNo, String billingStatus, 
                                               String startTime, String endTime);
} 