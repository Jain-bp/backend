package com.blackpink.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blackpink.gym.entity.MemberCardUsage;
import org.apache.ibatis.annotations.Mapper;

/**
 * 会员卡使用记录Mapper接口
 */
@Mapper
public interface MemberCardUsageMapper extends BaseMapper<MemberCardUsage> {
} 