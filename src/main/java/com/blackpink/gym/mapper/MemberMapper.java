package com.blackpink.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.blackpink.gym.entity.Member;
import org.apache.ibatis.annotations.*;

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
    @Select("SELECT * FROM member WHERE phone = #{phone} AND deleted = 0")
    Member findByPhone(@Param("phone") String phone);

    /**
     * 根据手机号查找会员（用于微信绑定）
     */
    @Select("SELECT * FROM member WHERE phone = #{phone} AND deleted = 0")
    Member selectByPhone(@Param("phone") String phone);

    /**
     * 根据微信openId查找会员
     */
    @Select("SELECT * FROM member WHERE open_id = #{openId} AND deleted = 0")
    Member selectByOpenId(@Param("openId") String openId);

    /**
     * 根据会员编号查找会员（用于微信绑定）
     */
    @Select("SELECT * FROM member WHERE member_no = #{memberNo} AND deleted = 0")
    Member selectByMemberNo(@Param("memberNo") String memberNo);

    /**
     * 根据会员编号查找会员（用于设备人员关联）
     */
    @Select("SELECT * FROM member WHERE member_no = #{memberNumber} AND deleted = 0")
    Member selectByMemberNumber(@Param("memberNumber") String memberNumber);

    /**
     * 分页查询会员列表（带条件查询）
     */
    @Select("SELECT id, member_no, name, phone, open_id, gender, id_card, emergency_contact, emergency_phone, " +
            "membership_type, remaining_minutes, times_card_remaining, month_card_expire_time, " +
            "year_card_expire_time, priority_card_type, total_recharge, status, membership_expire_time, " +
            "face_binding_status, create_time, update_time, deleted " +
            "FROM member WHERE deleted = 0 " +
            "AND (#{memberNumber} IS NULL OR member_no LIKE CONCAT('%', #{memberNumber}, '%')) " +
            "AND (#{name} IS NULL OR name LIKE CONCAT('%', #{name}, '%')) " +
            "AND (#{phone} IS NULL OR phone LIKE CONCAT('%', #{phone}, '%')) " +
            "AND (#{membershipType} IS NULL OR membership_type = #{membershipType}) " +
            "AND (#{status} IS NULL OR status = #{status}) " +
            "ORDER BY create_time DESC")
    @Results({
        @Result(column = "id", property = "id"),
        @Result(column = "member_no", property = "memberNumber"),
        @Result(column = "name", property = "name"),
        @Result(column = "phone", property = "phone"),
        @Result(column = "open_id", property = "openId"),
        @Result(column = "gender", property = "gender"),
        @Result(column = "id_card", property = "idCard"),
        @Result(column = "emergency_contact", property = "emergencyContact"),
        @Result(column = "emergency_phone", property = "emergencyPhone"),
        @Result(column = "membership_type", property = "membershipType"),
        @Result(column = "remaining_minutes", property = "remainingMinutes"),
        @Result(column = "times_card_remaining", property = "timesCardRemaining"),
        @Result(column = "month_card_expire_time", property = "monthCardExpireTime"),
        @Result(column = "year_card_expire_time", property = "yearCardExpireTime"),
        @Result(column = "priority_card_type", property = "priorityCardType"),
        @Result(column = "total_recharge", property = "totalRecharge"),
        @Result(column = "status", property = "status"),
        @Result(column = "membership_expire_time", property = "expiryDate"),
        @Result(column = "face_binding_status", property = "faceBindingStatus"),
        @Result(column = "create_time", property = "createTime"),
        @Result(column = "update_time", property = "updateTime"),
        @Result(column = "deleted", property = "deleted")
    })
    IPage<Member> selectPageWithCondition(IPage<Member> page,
                                        @Param("memberNumber") String memberNumber,
                                        @Param("name") String name,
                                        @Param("phone") String phone,
                                        @Param("membershipType") String membershipType,
                                        @Param("status") Integer status);

    /**
     * 根据会员编号查找会员
     */
    @Select("SELECT * FROM member WHERE member_no = #{memberNumber} AND deleted = 0")
    Member findByMemberNumber(@Param("memberNumber") String memberNumber);

    /**
     * 统计会员数量
     */
    @Select("SELECT COUNT(*) FROM member WHERE deleted = 0")
    Long countTotal();

    /**
     * 根据人脸绑定状态统计会员数量
     */
    @Select("SELECT COUNT(*) FROM member WHERE deleted = 0 AND face_binding_status = #{faceBindingStatus}")
    int selectCountByFaceBindingStatus(@Param("faceBindingStatus") Integer faceBindingStatus);

    /**
     * 统计各状态会员数量
     */
    @Select("SELECT status, COUNT(*) as count FROM member WHERE deleted = 0 GROUP BY status")
    List<Map<String, Object>> countByStatus();

    /**
     * 统计会员类型分布
     */
    @Select("SELECT membership_type, COUNT(*) as count FROM member WHERE deleted = 0 AND status = #{status} GROUP BY membership_type")
    List<Map<String, Object>> countByMembershipType(@Param("status") Integer status);

    /**
     * 获取即将过期的会员列表
     */
    @Select("SELECT * FROM member WHERE deleted = 0 AND status = 1 AND expiry_date BETWEEN #{startTime} AND #{endTime} ORDER BY expiry_date ASC")
    List<Member> selectExpiringMembers(@Param("startTime") String startTime, @Param("endTime") String endTime);
} 