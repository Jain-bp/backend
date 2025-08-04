package com.blackpink.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blackpink.gym.entity.MemberTrainerCourse;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 会员私教课程Mapper接口
 */
@Mapper
public interface MemberTrainerCourseMapper extends BaseMapper<MemberTrainerCourse> {
    
    /**
     * 根据会员ID获取有效的私教课程
     */
    @Select("SELECT * FROM member_trainer_courses WHERE member_id = #{memberId} AND status = 1 AND remaining_courses > 0 ORDER BY expire_time ASC")
    List<MemberTrainerCourse> selectValidCoursesByMemberId(Long memberId);
    
    /**
     * 根据会员ID和私教ID获取有效课程
     */
    @Select("SELECT * FROM member_trainer_courses WHERE member_id = #{memberId} AND trainer_id = #{trainerId} AND status = 1 AND remaining_courses > 0 ORDER BY expire_time ASC LIMIT 1")
    MemberTrainerCourse selectValidCourseByMemberAndTrainer(Long memberId, Long trainerId);
    
    /**
     * 消费一节课程
     */
    @Update("UPDATE member_trainer_courses SET used_courses = used_courses + 1, remaining_courses = remaining_courses - 1, update_time = NOW() WHERE id = #{id} AND remaining_courses > 0")
    int consumeOneCourse(Long id);
} 