package com.blackpink.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blackpink.gym.entity.MemberCard;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 会员卡Mapper接口
 */
@Mapper
public interface MemberCardMapper extends BaseMapper<MemberCard> {
    
    /**
     * 根据会员ID获取有效的会员卡
     */
    @Select("SELECT * FROM member_cards WHERE member_id = #{memberId} AND status = 'ACTIVE' ORDER BY expire_date ASC")
    List<MemberCard> selectActivCardsByMemberId(Long memberId);
    
    /**
     * 根据卡号获取会员卡
     */
    @Select("SELECT * FROM member_cards WHERE card_number = #{cardNumber}")
    MemberCard selectByCardNumber(String cardNumber);
    
    /**
     * 使用一次会员卡（次卡专用）
     */
    @Update("UPDATE member_cards SET used_count = used_count + 1, remaining_count = remaining_count - 1, update_time = NOW() WHERE id = #{id} AND remaining_count > 0")
    int useOnceCard(Long id);
    
    /**
     * 检查并更新过期卡状态
     */
    @Update("UPDATE member_cards SET status = 'EXPIRED', update_time = NOW() WHERE expire_date < CURDATE() AND status = 'ACTIVE'")
    int updateExpiredCards();
} 