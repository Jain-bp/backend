package com.blackpink.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blackpink.gym.entity.MemberGroupPackage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 用户团包购买记录Mapper接口
 */
@Mapper
public interface MemberGroupPackageMapper extends BaseMapper<MemberGroupPackage> {

    /**
     * 根据会员ID查询有效的团包
     */
    @Select("SELECT * FROM t_member_group_package WHERE member_id = #{memberId} AND status = 1 AND expire_date > NOW() ORDER BY purchase_time DESC")
    List<MemberGroupPackage> selectValidPackagesByMemberId(@Param("memberId") Long memberId);

    /**
     * 根据分享令牌查询团包
     */
    @Select("SELECT * FROM t_member_group_package WHERE share_token = #{shareToken} AND status = 1")
    MemberGroupPackage selectByShareToken(@Param("shareToken") String shareToken);
} 