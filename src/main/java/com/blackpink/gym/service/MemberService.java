package com.blackpink.gym.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.blackpink.gym.entity.Member;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 会员服务接口
 */
public interface MemberService {

    /**
     * 分页查询会员列表
     */
    IPage<Member> getMemberPage(Integer current, Integer size, String memberNumber, String name, String phone, String membershipType, Integer status);

    /**
     * 分页查询会员列表（简化版）
     */
    IPage<Member> getMemberPage(int page, int size, String memberName, String memberNumber);

    /**
     * 根据ID查询会员
     */
    Member getMemberById(Long id);

    /**
     * 根据ID查询会员（兼容方法）
     */
    Member getById(Long id);

    /**
     * 根据会员编号查找会员
     */
    Member findByMemberNumber(String memberNumber);

    /**
     * 根据手机号查找会员
     */
    Member findByPhone(String phone);

    /**
     * 创建会员
     */
    boolean createMember(Member member);

    /**
     * 创建会员并同步到设备
     */
    boolean createMemberWithDeviceSync(Member member);
    
    /**
     * 创建会员并同步到设备（支持人脸照片）
     */
    boolean createMemberWithDeviceSyncAndFace(Member member, MultipartFile faceImage);
    
    /**
     * 绑定会员人脸信息（统一逻辑版本）
     */
    String bindMemberFaceUnified(Long memberId, MultipartFile imageFile);
    


    /**
     * 更新会员信息
     */
    boolean updateMember(Member member);

    /**
     * 根据ID更新会员信息（兼容方法）
     */
    boolean updateById(Member member);

    /**
     * 删除会员
     */
    boolean deleteMember(Long id);

    /**
     * 删除会员并从所有设备注销
     */
    boolean deleteMemberWithDeviceCleanup(Long id);

    /**
     * 会员充值
     */
    boolean recharge(Long memberId, String rechargeType, Integer rechargeTime, String paymentMethod, Long operatorId);

    /**
     * 会员签到
     */
    boolean checkin(Long memberId);

    /**
     * 批量删除会员
     */
    boolean deleteBatch(List<Long> ids);

    /**
     * 更新会员状态
     */
    boolean updateStatus(Long id, Integer status);

    /**
     * 统计会员总数
     */
    Long countTotal();

    /**
     * 统计各状态会员数量
     */
    List<Map<String, Object>> countByStatus();

    /**
     * 统计会员类型分布
     */
    List<Map<String, Object>> countByMembershipType(Integer status);

    /**
     * 获取即将过期的会员列表
     */
    List<Member> getExpiringMembers(Integer days);

    /**
     * 生成会员编号
     */
    String generateMemberNo();
} 