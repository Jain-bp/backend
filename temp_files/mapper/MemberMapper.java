package com.blackpink.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.blackpink.gym.entity.Member;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 会员Mapper接口
 */
@Mapper
public interface MemberMapper extends BaseMapper<Member> {

    /**
     * 根据手机号查找会员
     */
    @Select("SELECT * FROM gym_member WHERE phone = #{phone} AND deleted = 0")
    Member findByPhone(@Param("phone") String phone);

    /**
     * 分页查询会员列表
     */
    @Select("<script>" +
            "SELECT * FROM gym_member WHERE deleted = 0 " +
            "<if test='memberNo != null and memberNo != \"\"'>" +
            "AND member_no LIKE CONCAT('%', #{memberNo}, '%') " +
            "</if>" +
            "<if test='name != null and name != \"\"'>" +
            "AND name LIKE CONCAT('%', #{name}, '%') " +
            "</if>" +
            "<if test='phone != null and phone != \"\"'>" +
            "AND phone LIKE CONCAT('%', #{phone}, '%') " +
            "</if>" +
            "<if test='membershipType != null and membershipType != \"\"'>" +
            "AND membership_type = #{membershipType} " +
            "</if>" +
            "<if test='status != null'>" +
            "AND status = #{status} " +
            "</if>" +
            "ORDER BY create_time DESC" +
            "</script>")
    IPage<Member> selectPageWithCondition(IPage<Member> page,
                                        @Param("memberNo") String memberNo,
                                        @Param("name") String name,
                                        @Param("phone") String phone,
                                        @Param("membershipType") String membershipType,
                                        @Param("status") Integer status);

    /**
     * 统计会员数量
     */
    @Select("SELECT COUNT(*) FROM gym_member WHERE deleted = 0")
    Long countTotal();

    /**
     * 统计各状态会员数量
     */
    @Select("SELECT status, COUNT(*) as count FROM gym_member WHERE deleted = 0 GROUP BY status")
    List<Map<String, Object>> countByStatus();

    /**
     * 统计会员类型分布
     */
    @Select("SELECT membership_type, COUNT(*) as count FROM gym_member WHERE deleted = 0 AND status = #{status} GROUP BY membership_type")
    List<Map<String, Object>> countByMembershipType(@Param("status") Integer status);

    /**
     * 获取即将过期的会员列表
     */
    @Select("SELECT * FROM gym_member WHERE deleted = 0 AND status = 1 AND expire_time BETWEEN #{startTime} AND #{endTime} ORDER BY expire_time ASC")
    List<Member> selectExpiringMembers(@Param("startTime") String startTime, @Param("endTime") String endTime);
} 