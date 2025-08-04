package com.blackpink.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blackpink.gym.entity.MemberAccessRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 会员进出记录Mapper接口
 */
@Mapper
public interface MemberAccessRecordMapper extends BaseMapper<MemberAccessRecord> {
} 