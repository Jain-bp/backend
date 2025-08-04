package com.blackpink.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blackpink.gym.entity.GroupPackageMember;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 团包成员Mapper接口
 */
@Mapper
public interface GroupPackageMemberMapper extends BaseMapper<GroupPackageMember> {

    /**
     * 根据团包ID查询成员列表
     */
    @Select("SELECT * FROM t_group_package_member WHERE member_group_package_id = #{packageId} AND status = 1 ORDER BY is_owner DESC, join_time ASC")
    List<GroupPackageMember> selectMembersByPackageId(@Param("packageId") Long packageId);

    /**
     * 检查成员是否已加入团包
     */
    @Select("SELECT COUNT(*) FROM t_group_package_member WHERE member_group_package_id = #{packageId} AND member_id = #{memberId} AND status = 1")
    int checkMemberExists(@Param("packageId") Long packageId, @Param("memberId") Long memberId);
} 