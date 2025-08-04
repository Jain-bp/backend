package com.blackpink.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blackpink.gym.common.PageQuery;
import com.blackpink.gym.entity.Member;
import com.blackpink.gym.entity.MemberAccessRecord;
import com.blackpink.gym.mapper.MemberAccessRecordMapper;
import com.blackpink.gym.mapper.MemberMapper;
import com.blackpink.gym.service.MemberAccessRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 会员进出记录服务实现类
 */
@Service
@RequiredArgsConstructor
public class MemberAccessRecordServiceImpl implements MemberAccessRecordService {
    
    private final MemberAccessRecordMapper memberAccessRecordMapper;
    private final MemberMapper memberMapper;
    
    @Override
    public Map<String, Object> listMemberAccessRecords(PageQuery pageQuery, String memberNo, String memberName, 
                                                      String deviceKey, String accessType, String startTime, String endTime) {
        
        Page<MemberAccessRecord> page = new Page<>(pageQuery.getCurrent(), pageQuery.getSize());
        QueryWrapper<MemberAccessRecord> queryWrapper = new QueryWrapper<>();
        
        if (StringUtils.hasText(memberNo)) {
            queryWrapper.eq("member_no", memberNo);
        }
        if (StringUtils.hasText(memberName)) {
            queryWrapper.like("member_name", memberName);
        }
        if (StringUtils.hasText(deviceKey)) {
            queryWrapper.eq("device_key", deviceKey);
        }
        if (StringUtils.hasText(accessType)) {
            queryWrapper.eq("access_type", accessType);
        }
        if (StringUtils.hasText(startTime)) {
            queryWrapper.ge("access_time", startTime);
        }
        if (StringUtils.hasText(endTime)) {
            queryWrapper.le("access_time", endTime);
        }
        
        queryWrapper.orderByDesc("access_time");
        
        IPage<MemberAccessRecord> result = memberAccessRecordMapper.selectPage(page, queryWrapper);
        
        // 为每个记录添加人脸图片信息
        List<MemberAccessRecord> records = result.getRecords();
        for (MemberAccessRecord record : records) {
            Member member = memberMapper.selectOne(new QueryWrapper<Member>()
                .eq("member_no", record.getMemberNo()));
            if (member != null) {
                // 这里需要添加人脸图片路径字段到MemberAccessRecord中
                // 暂时使用member的基本信息
                record.setMemberName(member.getName());
            }
        }
        
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("records", records);
        resultMap.put("total", result.getTotal());
        resultMap.put("page", result.getCurrent());
        resultMap.put("size", result.getSize());
        resultMap.put("pages", result.getPages());
        
        return resultMap;
    }
    
    @Override
    public Map<String, Object> getMemberAccessStatistics(String memberNo, String startTime, String endTime) {
        QueryWrapper<MemberAccessRecord> queryWrapper = new QueryWrapper<>();
        
        if (StringUtils.hasText(memberNo)) {
            queryWrapper.eq("member_no", memberNo);
        }
        if (StringUtils.hasText(startTime)) {
            queryWrapper.ge("access_time", startTime);
        }
        if (StringUtils.hasText(endTime)) {
            queryWrapper.le("access_time", endTime);
        }
        
        List<MemberAccessRecord> records = memberAccessRecordMapper.selectList(queryWrapper);
        
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalRecords", records.size());
        
        long inCount = records.stream()
            .filter(r -> MemberAccessRecord.ACCESS_TYPE_IN.equals(r.getAccessType()))
            .count();
        statistics.put("inCount", inCount);
        
        long outCount = records.stream()
            .filter(r -> MemberAccessRecord.ACCESS_TYPE_OUT.equals(r.getAccessType()))
            .count();
        statistics.put("outCount", outCount);
        
        BigDecimal totalAmount = records.stream()
            .filter(r -> r.getBillingAmount() != null)
            .map(MemberAccessRecord::getBillingAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        statistics.put("totalAmount", totalAmount);
        
        return statistics;
    }
    
    @Override
    public List<MemberAccessRecord> getTodayAccessRecords(String memberNo) {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.atTime(LocalTime.MAX);
        
        QueryWrapper<MemberAccessRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.between("access_time", startOfDay, endOfDay);
        
        if (StringUtils.hasText(memberNo)) {
            queryWrapper.eq("member_no", memberNo);
        }
        
        queryWrapper.orderByDesc("access_time");
        
        return memberAccessRecordMapper.selectList(queryWrapper);
    }
    
    @Override
    public Map<String, Object> getMemberBillingRecords(PageQuery pageQuery, String memberNo, String billingStatus, 
                                                      String startTime, String endTime) {
        
        Page<MemberAccessRecord> page = new Page<>(pageQuery.getCurrent(), pageQuery.getSize());
        QueryWrapper<MemberAccessRecord> queryWrapper = new QueryWrapper<>();
        
        // 只查询有计费信息的记录
        queryWrapper.isNotNull("billing_amount");
        
        if (StringUtils.hasText(memberNo)) {
            queryWrapper.eq("member_no", memberNo);
        }
        if (StringUtils.hasText(billingStatus)) {
            queryWrapper.eq("billing_status", billingStatus);
        }
        if (StringUtils.hasText(startTime)) {
            queryWrapper.ge("access_time", startTime);
        }
        if (StringUtils.hasText(endTime)) {
            queryWrapper.le("access_time", endTime);
        }
        
        queryWrapper.orderByDesc("access_time");
        
        IPage<MemberAccessRecord> result = memberAccessRecordMapper.selectPage(page, queryWrapper);
        
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("records", result.getRecords());
        resultMap.put("total", result.getTotal());
        resultMap.put("page", result.getCurrent());
        resultMap.put("size", result.getSize());
        resultMap.put("pages", result.getPages());
        
        return resultMap;
    }
} 