package com.blackpink.gym.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.blackpink.gym.entity.GroupPackageMember;
import com.blackpink.gym.entity.MemberGroupPackage;

import java.util.List;
import java.util.Map;

/**
 * 用户团包购买记录Service接口
 */
public interface MemberGroupPackageService extends IService<MemberGroupPackage> {

    /**
     * 购买团包
     */
    Map<String, Object> purchaseGroupPackage(Long memberId, Long groupPackageId);

    /**
     * 获取用户的团包列表
     */
    List<MemberGroupPackage> getMemberGroupPackages(Long memberId);

    /**
     * 生成分享链接
     */
    String generateShareUrl(Long memberGroupPackageId, Long memberId);

    /**
     * 通过分享链接绑定团包
     */
    Map<String, Object> bindGroupPackageByShare(String shareToken, Long memberId, String userIp, String userAgent);

    /**
     * 获取团包详情（包含成员信息）
     */
    Map<String, Object> getGroupPackageDetail(Long memberGroupPackageId, Long memberId);

    /**
     * 获取团包成员列表
     */
    List<GroupPackageMember> getGroupPackageMembers(Long memberGroupPackageId);

    /**
     * 使用团包（扣减次数或时间）
     */
    boolean useGroupPackage(Long memberGroupPackageId, Long memberId, String usageType, Integer usageValue, String description);

    /**
     * 检查团包是否有效
     */
    boolean isGroupPackageValid(Long memberGroupPackageId);

    /**
     * 更新团包状态
     */
    void updateGroupPackageStatus();
} 