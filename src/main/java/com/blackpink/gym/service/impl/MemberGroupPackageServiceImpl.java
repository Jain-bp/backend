package com.blackpink.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.blackpink.gym.entity.*;
import com.blackpink.gym.mapper.GroupPackageMemberMapper;
import com.blackpink.gym.mapper.MemberGroupPackageMapper;
import com.blackpink.gym.service.GroupPackageService;
import com.blackpink.gym.service.MemberGroupPackageService;
import com.blackpink.gym.service.MemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 用户团包购买记录Service实现类
 */
@Service
public class MemberGroupPackageServiceImpl extends ServiceImpl<MemberGroupPackageMapper, MemberGroupPackage> implements MemberGroupPackageService {

    @Autowired
    private GroupPackageService groupPackageService;

    @Autowired
    private MemberService memberService;

    @Autowired
    private GroupPackageMemberMapper groupPackageMemberMapper;

    @Override
    @Transactional
    public Map<String, Object> purchaseGroupPackage(Long memberId, Long groupPackageId) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 获取团包信息
            GroupPackage groupPackage = groupPackageService.getById(groupPackageId);
            if (groupPackage == null || groupPackage.getStatus() != 1) {
                result.put("success", false);
                result.put("message", "团包不存在或已下架");
                return result;
            }

            // 获取用户信息
            Member member = memberService.getById(memberId);
            if (member == null) {
                result.put("success", false);
                result.put("message", "用户不存在");
                return result;
            }

            // 创建用户团包记录
            MemberGroupPackage memberGroupPackage = new MemberGroupPackage();
            memberGroupPackage.setMemberId(memberId);
            memberGroupPackage.setGroupPackageId(groupPackageId);
            memberGroupPackage.setPackageName(groupPackage.getPackageName());
            memberGroupPackage.setPackageType(groupPackage.getPackageType());
            memberGroupPackage.setTotalAmount(groupPackage.getTotalAmount());
            memberGroupPackage.setTotalCount(groupPackage.getTotalCount());
            memberGroupPackage.setUsedCount(0);
            memberGroupPackage.setTotalMinutes(groupPackage.getTotalMinutes());
            memberGroupPackage.setUsedMinutes(0);
            memberGroupPackage.setMaxMembers(groupPackage.getMaxMembers());
            memberGroupPackage.setCurrentMembers(1);
            memberGroupPackage.setExpireDate(LocalDateTime.now().plusDays(groupPackage.getValidDays()));
            memberGroupPackage.setShareToken(generateShareToken());
            memberGroupPackage.setIsShared(0);
            memberGroupPackage.setStatus(1);
            memberGroupPackage.setPurchaseTime(LocalDateTime.now());

            save(memberGroupPackage);

            // 添加购买者为团包成员
            GroupPackageMember packageMember = new GroupPackageMember();
            packageMember.setMemberGroupPackageId(memberGroupPackage.getId());
            packageMember.setMemberId(memberId);
            packageMember.setMemberName(member.getName());
            packageMember.setMemberPhone(member.getPhone());
            packageMember.setMemberAvatar(member.getAvatar());
            packageMember.setUsedCount(0);
            packageMember.setUsedMinutes(0);
            packageMember.setJoinTime(LocalDateTime.now());
            packageMember.setIsOwner(1);
            packageMember.setStatus(1);

            groupPackageMemberMapper.insert(packageMember);

            result.put("success", true);
            result.put("message", "购买成功");
            result.put("memberGroupPackageId", memberGroupPackage.getId());
            result.put("shareToken", memberGroupPackage.getShareToken());
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "购买失败：" + e.getMessage());
        }
        
        return result;
    }

    @Override
    public List<MemberGroupPackage> getMemberGroupPackages(Long memberId) {
        return baseMapper.selectValidPackagesByMemberId(memberId);
    }

    @Override
    public String generateShareUrl(Long memberGroupPackageId, Long memberId) {
        MemberGroupPackage memberGroupPackage = getById(memberGroupPackageId);
        if (memberGroupPackage == null || !memberGroupPackage.getMemberId().equals(memberId)) {
            return null;
        }

        // 生成分享链接
        String baseUrl = "https://your-miniprogram-domain.com/pages/group-package-bind/group-package-bind";
        String shareUrl = baseUrl + "?token=" + memberGroupPackage.getShareToken();
        
        // 更新分享状态
        memberGroupPackage.setShareUrl(shareUrl);
        memberGroupPackage.setIsShared(1);
        updateById(memberGroupPackage);

        return shareUrl;
    }

    @Override
    @Transactional
    public Map<String, Object> bindGroupPackageByShare(String shareToken, Long memberId, String userIp, String userAgent) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 查找团包
            MemberGroupPackage memberGroupPackage = baseMapper.selectByShareToken(shareToken);
            if (memberGroupPackage == null) {
                result.put("success", false);
                result.put("message", "分享链接无效");
                return result;
            }

            // 检查团包是否有效
            if (memberGroupPackage.getStatus() != 1 || memberGroupPackage.getExpireDate().isBefore(LocalDateTime.now())) {
                result.put("success", false);
                result.put("message", "团包已过期或无效");
                return result;
            }

            // 检查是否已达到最大成员数
            if (memberGroupPackage.getCurrentMembers() >= memberGroupPackage.getMaxMembers()) {
                result.put("success", false);
                result.put("message", "团包成员已满");
                return result;
            }

            // 检查用户是否已加入
            int existsCount = groupPackageMemberMapper.checkMemberExists(memberGroupPackage.getId(), memberId);
            if (existsCount > 0) {
                result.put("success", false);
                result.put("message", "您已经是该团包的成员");
                return result;
            }

            // 获取用户信息
            Member member = memberService.getById(memberId);
            if (member == null) {
                result.put("success", false);
                result.put("message", "用户不存在");
                return result;
            }

            // 添加成员
            GroupPackageMember packageMember = new GroupPackageMember();
            packageMember.setMemberGroupPackageId(memberGroupPackage.getId());
            packageMember.setMemberId(memberId);
            packageMember.setMemberName(member.getName());
            packageMember.setMemberPhone(member.getPhone());
            packageMember.setMemberAvatar(member.getAvatar());
            packageMember.setUsedCount(0);
            packageMember.setUsedMinutes(0);
            packageMember.setJoinTime(LocalDateTime.now());
            packageMember.setBindIp(userIp);
            packageMember.setBindUserAgent(userAgent);
            packageMember.setIsOwner(0);
            packageMember.setStatus(1);

            groupPackageMemberMapper.insert(packageMember);

            // 更新团包当前成员数
            memberGroupPackage.setCurrentMembers(memberGroupPackage.getCurrentMembers() + 1);
            updateById(memberGroupPackage);

            result.put("success", true);
            result.put("message", "加入团包成功");
            result.put("packageName", memberGroupPackage.getPackageName());
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "加入失败：" + e.getMessage());
        }
        
        return result;
    }

    @Override
    public Map<String, Object> getGroupPackageDetail(Long memberGroupPackageId, Long memberId) {
        Map<String, Object> result = new HashMap<>();
        
        // 获取团包信息
        MemberGroupPackage memberGroupPackage = getById(memberGroupPackageId);
        if (memberGroupPackage == null) {
            result.put("success", false);
            result.put("message", "团包不存在");
            return result;
        }

        // 检查用户是否有权限查看
        int memberExists = groupPackageMemberMapper.checkMemberExists(memberGroupPackageId, memberId);
        if (memberExists == 0) {
            result.put("success", false);
            result.put("message", "无权限查看该团包");
            return result;
        }

        // 获取成员列表
        List<GroupPackageMember> members = groupPackageMemberMapper.selectMembersByPackageId(memberGroupPackageId);

        result.put("success", true);
        result.put("packageInfo", memberGroupPackage);
        result.put("members", members);
        
        return result;
    }

    @Override
    public List<GroupPackageMember> getGroupPackageMembers(Long memberGroupPackageId) {
        return groupPackageMemberMapper.selectMembersByPackageId(memberGroupPackageId);
    }

    @Override
    @Transactional
    public boolean useGroupPackage(Long memberGroupPackageId, Long memberId, String usageType, Integer usageValue, String description) {
        try {
            // 检查团包是否有效
            MemberGroupPackage memberGroupPackage = getById(memberGroupPackageId);
            if (memberGroupPackage == null || memberGroupPackage.getStatus() != 1 || 
                memberGroupPackage.getExpireDate().isBefore(LocalDateTime.now())) {
                return false;
            }

            // 检查用户是否是成员
            int memberExists = groupPackageMemberMapper.checkMemberExists(memberGroupPackageId, memberId);
            if (memberExists == 0) {
                return false;
            }

            // 根据使用类型更新相应的使用量
            if ("COUNT".equals(usageType)) {
                if (memberGroupPackage.getTotalCount() == null || 
                    memberGroupPackage.getUsedCount() + usageValue > memberGroupPackage.getTotalCount()) {
                    return false; // 次数不足
                }
                memberGroupPackage.setUsedCount(memberGroupPackage.getUsedCount() + usageValue);
            } else if ("MINUTES".equals(usageType)) {
                if (memberGroupPackage.getTotalMinutes() == null || 
                    memberGroupPackage.getUsedMinutes() + usageValue > memberGroupPackage.getTotalMinutes()) {
                    return false; // 时间不足
                }
                memberGroupPackage.setUsedMinutes(memberGroupPackage.getUsedMinutes() + usageValue);
            }

            // 检查是否用完，更新状态
            if ((memberGroupPackage.getTotalCount() != null && memberGroupPackage.getUsedCount().equals(memberGroupPackage.getTotalCount())) ||
                (memberGroupPackage.getTotalMinutes() != null && memberGroupPackage.getUsedMinutes().equals(memberGroupPackage.getTotalMinutes()))) {
                memberGroupPackage.setStatus(2); // 已用完
            }

            updateById(memberGroupPackage);

            // 更新成员使用记录
            QueryWrapper<GroupPackageMember> memberQuery = new QueryWrapper<>();
            memberQuery.eq("member_group_package_id", memberGroupPackageId)
                      .eq("member_id", memberId)
                      .eq("status", 1);
            GroupPackageMember packageMember = groupPackageMemberMapper.selectOne(memberQuery);
            
            if (packageMember != null) {
                if ("COUNT".equals(usageType)) {
                    packageMember.setUsedCount(packageMember.getUsedCount() + usageValue);
                } else if ("MINUTES".equals(usageType)) {
                    packageMember.setUsedMinutes(packageMember.getUsedMinutes() + usageValue);
                }
                groupPackageMemberMapper.updateById(packageMember);
            }

            return true;
            
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public boolean isGroupPackageValid(Long memberGroupPackageId) {
        MemberGroupPackage memberGroupPackage = getById(memberGroupPackageId);
        if (memberGroupPackage == null) {
            return false;
        }
        
        return memberGroupPackage.getStatus() == 1 && 
               memberGroupPackage.getExpireDate().isAfter(LocalDateTime.now());
    }

    @Override
    public void updateGroupPackageStatus() {
        // 更新过期的团包状态
        QueryWrapper<MemberGroupPackage> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1)
                   .lt("expire_date", LocalDateTime.now());
        
        List<MemberGroupPackage> expiredPackages = list(queryWrapper);
        for (MemberGroupPackage pkg : expiredPackages) {
            pkg.setStatus(0); // 已过期
            updateById(pkg);
        }
    }

    /**
     * 生成分享令牌
     */
    private String generateShareToken() {
        return UUID.randomUUID().toString().replace("-", "") + System.currentTimeMillis();
    }
} 