package com.blackpink.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blackpink.gym.entity.MemberCardType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 会员卡类型Mapper接口
 */
@Mapper
public interface MemberCardTypeMapper extends BaseMapper<MemberCardType> {
    
    /**
     * 获取有效的会员卡类型列表
     */
    @Select("SELECT * FROM member_card_types WHERE status = 1 ORDER BY sort_order ASC, create_time ASC")
    List<MemberCardType> selectActiveCardTypes();
    
    /**
     * 根据卡类型获取会员卡类型列表
     */
    @Select("SELECT * FROM member_card_types WHERE card_type = #{cardType} AND status = 1 ORDER BY sort_order ASC")
    List<MemberCardType> selectByCardType(String cardType);
} 