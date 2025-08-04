package com.blackpink.gym.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.blackpink.gym.entity.Member;

import java.util.List;
import java.util.Map;

/**
 * 会员服务接口
 */
public interface MemberService {

    /**
     * 分页查询会员列表
     */
    IPage<Member> getMemberPage(Integer current, Integer size, String memberNo, String name, String phone, String membershipType, Integer status);

    /**
     * 根据手机号查找会员
     */
    Member findByPhone(String phone);

    /**
     * 创建会员
     */
    boolean createMember(Member member);

    /**
     * 更新会员信息
     */
    boolean updateMember(Member member);

    /**
     * 删除会员
     */
    boolean deleteMember(Long id);

    /**
     * 会员充值
     */
    boolean recharge(Long memberId, String rechargeType, Integer rechargeTime, String paymentMethod, Long operatorId);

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