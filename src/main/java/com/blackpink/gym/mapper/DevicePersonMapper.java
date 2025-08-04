package com.blackpink.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.blackpink.gym.entity.DevicePerson;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 设备人员Mapper接口
 */
@Mapper
public interface DevicePersonMapper extends BaseMapper<DevicePerson> {

    /**
     * 根据设备人员ID查找
     */
    @Select("SELECT * FROM device_person WHERE device_person_id = #{devicePersonId} AND deleted = 0")
    DevicePerson findByDevicePersonId(@Param("devicePersonId") String devicePersonId);

    /**
     * 根据会员ID查找设备人员
     */
    @Select("SELECT * FROM device_person WHERE member_id = #{memberId} AND deleted = 0")
    List<DevicePerson> findByMemberId(@Param("memberId") Long memberId);

    /**
     * 根据设备ID查找设备人员
     */
    @Select("SELECT * FROM device_person WHERE device_id = #{deviceId} AND deleted = 0")
    List<DevicePerson> findByDeviceId(@Param("deviceId") Long deviceId);

    /**
     * 根据手机号查找设备人员
     */
    @Select("SELECT * FROM device_person WHERE phone = #{phone} AND deleted = 0")
    DevicePerson findByPhone(@Param("phone") String phone);

    /**
     * 根据卡号查找设备人员
     */
    @Select("SELECT * FROM device_person WHERE idcard_num = #{idcardNum} AND deleted = 0")
    DevicePerson findByIdcardNum(@Param("idcardNum") String idcardNum);

    /**
     * 分页查询设备人员列表（带条件查询）
     */
    @Select("SELECT * FROM device_person WHERE deleted = 0 " +
            "AND (#{name} IS NULL OR name LIKE CONCAT('%', #{name}, '%')) " +
            "AND (#{phone} IS NULL OR phone LIKE CONCAT('%', #{phone}, '%')) " +
            "AND (#{deviceId} IS NULL OR device_id = #{deviceId}) " +
            "AND (#{memberId} IS NULL OR member_id = #{memberId}) " +
            "AND (#{syncStatus} IS NULL OR sync_status = #{syncStatus}) " +
            "AND (#{status} IS NULL OR status = #{status}) " +
            "ORDER BY create_time DESC")
    IPage<DevicePerson> selectPageWithCondition(IPage<DevicePerson> page,
                                               @Param("name") String name,
                                               @Param("phone") String phone,
                                               @Param("deviceId") Long deviceId,
                                               @Param("memberId") Long memberId,
                                               @Param("syncStatus") Integer syncStatus,
                                               @Param("status") Integer status);

    /**
     * 根据同步状态查询设备人员
     */
    @Select("SELECT * FROM device_person WHERE sync_status = #{syncStatus} AND deleted = 0")
    List<DevicePerson> findBySyncStatus(@Param("syncStatus") Integer syncStatus);

    /**
     * 更新同步状态
     */
    @Update("UPDATE device_person SET sync_status = #{syncStatus}, sync_time = #{syncTime}, " +
            "sync_error = #{syncError} WHERE id = #{id}")
    int updateSyncStatus(@Param("id") Long id, 
                        @Param("syncStatus") Integer syncStatus,
                        @Param("syncTime") String syncTime,
                        @Param("syncError") String syncError);

    /**
     * 统计设备人员数量
     */
    @Select("SELECT COUNT(*) FROM device_person WHERE deleted = 0")
    Long countTotal();

    /**
     * 统计各同步状态的设备人员数量
     */
    @Select("SELECT sync_status, COUNT(*) as count FROM device_person WHERE deleted = 0 GROUP BY sync_status")
    List<java.util.Map<String, Object>> countBySyncStatus();

    /**
     * 统计各设备的人员数量
     */
    @Select("SELECT device_id, COUNT(*) as count FROM device_person WHERE deleted = 0 GROUP BY device_id")
    List<java.util.Map<String, Object>> countByDevice();

    /**
     * 查询需要同步的设备人员
     */
    @Select("SELECT * FROM device_person WHERE (sync_status = 0 OR sync_status = 2) AND deleted = 0 " +
            "ORDER BY create_time ASC LIMIT #{limit}")
    List<DevicePerson> findPendingSyncPersons(@Param("limit") Integer limit);

    /**
     * 查询即将过期的设备人员
     */
    @Select("SELECT * FROM device_person WHERE end_time IS NOT NULL AND end_time BETWEEN NOW() AND " +
            "DATE_ADD(NOW(), INTERVAL #{days} DAY) AND deleted = 0")
    List<DevicePerson> findExpiringPersons(@Param("days") Integer days);

    /**
     * 批量更新设备人员的设备ID
     */
    @Update("UPDATE device_person SET device_id = #{deviceId} WHERE id IN " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>")
    int batchUpdateDeviceId(@Param("ids") List<Long> ids, @Param("deviceId") Long deviceId);
} 