package com.blackpink.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blackpink.gym.entity.MemberPersonRelation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 会员与设备人员关联数据访问层接口
 */
@Mapper
public interface MemberPersonRelationMapper extends BaseMapper<MemberPersonRelation> {

    /**
     * 分页查询关联记录（带关联信息）
     */
    IPage<MemberPersonRelation> selectPageWithRelations(Page<MemberPersonRelation> page,
                                                       @Param("memberId") Long memberId,
                                                       @Param("devicePersonId") Long devicePersonId,
                                                       @Param("deviceId") Long deviceId,
                                                       @Param("relationType") Integer relationType,
                                                       @Param("status") Integer status,
                                                       @Param("syncStatus") Integer syncStatus,
                                                       @Param("memberName") String memberName,
                                                       @Param("personName") String personName,
                                                       @Param("phone") String phone);

    /**
     * 根据会员ID查询关联记录
     */
    List<MemberPersonRelation> selectByMemberId(@Param("memberId") Long memberId);

    /**
     * 根据设备人员ID查询关联记录
     */
    List<MemberPersonRelation> selectByDevicePersonId(@Param("devicePersonId") Long devicePersonId);

    /**
     * 根据设备ID查询关联记录
     */
    List<MemberPersonRelation> selectByDeviceId(@Param("deviceId") Long deviceId);

    /**
     * 查询会员在指定设备上的关联记录
     */
    MemberPersonRelation selectByMemberIdAndDeviceId(@Param("memberId") Long memberId, 
                                                     @Param("deviceId") Long deviceId);

    /**
     * 查询会员和设备人员的关联记录
     */
    MemberPersonRelation selectByMemberIdAndDevicePersonId(@Param("memberId") Long memberId,
                                                           @Param("devicePersonId") Long devicePersonId);

    /**
     * 根据手机号查询关联记录
     */
    List<MemberPersonRelation> selectByPhone(@Param("phone") String phone);

    /**
     * 根据会员号查询关联记录
     */
    List<MemberPersonRelation> selectByMemberNumber(@Param("memberNumber") String memberNumber);

    /**
     * 查询待同步的关联记录
     */
    List<MemberPersonRelation> selectPendingSyncRelations(@Param("limit") Integer limit);

    /**
     * 查询同步失败的关联记录
     */
    List<MemberPersonRelation> selectSyncFailedRelations(@Param("limit") Integer limit);

    /**
     * 查询有效的关联记录
     */
    List<MemberPersonRelation> selectActiveRelations(@Param("memberId") Long memberId,
                                                     @Param("deviceId") Long deviceId);

    /**
     * 统计会员的关联记录数
     */
    Integer countByMemberId(@Param("memberId") Long memberId);

    /**
     * 统计设备人员的关联记录数
     */
    Integer countByDevicePersonId(@Param("devicePersonId") Long devicePersonId);

    /**
     * 统计设备的关联记录数
     */
    Integer countByDeviceId(@Param("deviceId") Long deviceId);

    /**
     * 获取关联统计信息
     */
    Map<String, Object> getRelationStats();

    /**
     * 获取会员关联统计信息
     */
    List<Map<String, Object>> getMemberRelationStats(@Param("memberId") Long memberId);

    /**
     * 获取设备关联统计信息
     */
    List<Map<String, Object>> getDeviceRelationStats(@Param("deviceId") Long deviceId);

    /**
     * 批量更新同步状态
     */
    Integer batchUpdateSyncStatus(@Param("ids") List<Long> ids, 
                                  @Param("syncStatus") Integer syncStatus);

    /**
     * 批量更新状态
     */
    Integer batchUpdateStatus(@Param("ids") List<Long> ids, 
                              @Param("status") Integer status);

    /**
     * 删除会员的所有关联记录
     */
    Integer deleteByMemberId(@Param("memberId") Long memberId);

    /**
     * 删除设备人员的所有关联记录
     */
    Integer deleteByDevicePersonId(@Param("devicePersonId") Long devicePersonId);

    /**
     * 删除设备的所有关联记录
     */
    Integer deleteByDeviceId(@Param("deviceId") Long deviceId);

    /**
     * 检查是否存在关联记录
     */
    Boolean existsRelation(@Param("memberId") Long memberId,
                          @Param("devicePersonId") Long devicePersonId);

    /**
     * 查询未关联会员的设备人员
     */
    List<Map<String, Object>> selectUnlinkedDevicePersons(@Param("deviceId") Long deviceId,
                                                          @Param("limit") Integer limit);

    /**
     * 查询未关联设备人员的会员
     */
    List<Map<String, Object>> selectUnlinkedMembers(@Param("deviceId") Long deviceId,
                                                    @Param("limit") Integer limit);

    /**
     * 自动关联匹配记录
     */
    List<Map<String, Object>> selectAutoMatchRelations(@Param("limit") Integer limit);
} 