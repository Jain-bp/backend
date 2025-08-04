package com.blackpink.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blackpink.gym.entity.MemberAccessDetail;
import org.apache.ibatis.annotations.Mapper;

/**
 * 会员进出场详细记录Mapper接口
 */
@Mapper
public interface MemberAccessDetailMapper extends BaseMapper<MemberAccessDetail> {
} 