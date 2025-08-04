package com.blackpink.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blackpink.gym.entity.MemberBillingRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 会员计费记录Mapper接口
 */
@Mapper
public interface MemberBillingRecordMapper extends BaseMapper<MemberBillingRecord> {
} 