package com.blackpink.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blackpink.gym.entity.MemberPresenceStatus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 会员当前状态Mapper接口
 */
@Mapper
public interface MemberPresenceStatusMapper extends BaseMapper<MemberPresenceStatus> {

    /**
     * 根据会员编号查询状态
     */
    @Select("SELECT * FROM t_member_presence_status WHERE member_no = #{memberNo}")
    MemberPresenceStatus selectByMemberNo(String memberNo);

    /**
     * 查询在场人数
     */
    @Select("SELECT COUNT(*) FROM t_member_presence_status WHERE is_present = 1")
    Integer selectPresentCount();

    /**
     * 查询在场会员列表
     */
    @Select("SELECT * FROM t_member_presence_status WHERE is_present = 1 ORDER BY entry_time DESC")
    List<MemberPresenceStatus> selectPresentMembers();
} 