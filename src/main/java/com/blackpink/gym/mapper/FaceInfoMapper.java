package com.blackpink.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blackpink.gym.entity.FaceInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 人脸信息Mapper接口
 */
@Mapper
public interface FaceInfoMapper extends BaseMapper<FaceInfo> {
    
    /**
     * 根据会员ID查询人脸信息
     */
    @Select("SELECT * FROM face_info WHERE member_id = #{memberId} AND deleted = 0")
    FaceInfo selectByMemberId(@Param("memberId") Long memberId);
    
    /**
     * 查询所有启用的人脸信息（用于人脸识别匹配）
     */
    @Select("SELECT * FROM face_info WHERE status = 1 AND deleted = 0")
    List<FaceInfo> selectAllEnabled();
    
    /**
     * 更新识别次数和最后识别时间
     */
    @Update("UPDATE face_info SET recognition_count = recognition_count + 1, " +
            "last_recognition_time = NOW() WHERE id = #{id}")
    int updateRecognitionInfo(@Param("id") Long id);
} 