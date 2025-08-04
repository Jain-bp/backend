package com.blackpink.gym.controller;

import com.blackpink.gym.common.Result;
import com.blackpink.gym.entity.GroupPackageMember;
import com.blackpink.gym.entity.MemberGroupPackage;
import com.blackpink.gym.service.MemberGroupPackageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 用户团包管理Controller
 */
@RestController
@RequestMapping("/member-group-package")
public class MemberGroupPackageController {

    @Autowired
    private MemberGroupPackageService memberGroupPackageService;

    /**
     * 购买团包
     */
    @PostMapping("/purchase")
    public Result<Map<String, Object>> purchaseGroupPackage(
            @RequestParam Long memberId,
            @RequestParam Long groupPackageId) {
        Map<String, Object> result = memberGroupPackageService.purchaseGroupPackage(memberId, groupPackageId);
        if ((Boolean) result.get("success")) {
            return Result.success(result);
        } else {
            return Result.error((String) result.get("message"));
        }
    }

    /**
     * 获取用户的团包列表
     */
    @GetMapping("/member/{memberId}")
    public Result<List<MemberGroupPackage>> getMemberGroupPackages(@PathVariable Long memberId) {
        List<MemberGroupPackage> packages = memberGroupPackageService.getMemberGroupPackages(memberId);
        return Result.success(packages);
    }

    /**
     * 生成分享链接
     */
    @PostMapping("/share")
    public Result<String> generateShareUrl(
            @RequestParam Long memberGroupPackageId,
            @RequestParam Long memberId) {
        String shareUrl = memberGroupPackageService.generateShareUrl(memberGroupPackageId, memberId);
        if (shareUrl != null) {
            return Result.success(shareUrl);
        } else {
            return Result.error("生成分享链接失败");
        }
    }

    /**
     * 通过分享链接绑定团包
     */
    @PostMapping("/bind")
    public Result<Map<String, Object>> bindGroupPackageByShare(
            @RequestParam String shareToken,
            @RequestParam Long memberId,
            HttpServletRequest request) {
        
        String userIp = getClientIpAddress(request);
        String userAgent = request.getHeader("User-Agent");
        
        Map<String, Object> result = memberGroupPackageService.bindGroupPackageByShare(
                shareToken, memberId, userIp, userAgent);
        
        if ((Boolean) result.get("success")) {
            return Result.success(result);
        } else {
            return Result.error((String) result.get("message"));
        }
    }

    /**
     * 获取团包详情
     */
    @GetMapping("/detail/{memberGroupPackageId}")
    public Result<Map<String, Object>> getGroupPackageDetail(
            @PathVariable Long memberGroupPackageId,
            @RequestParam Long memberId) {
        Map<String, Object> result = memberGroupPackageService.getGroupPackageDetail(memberGroupPackageId, memberId);
        if ((Boolean) result.get("success")) {
            return Result.success(result);
        } else {
            return Result.error((String) result.get("message"));
        }
    }

    /**
     * 获取团包成员列表
     */
    @GetMapping("/members/{memberGroupPackageId}")
    public Result<List<GroupPackageMember>> getGroupPackageMembers(@PathVariable Long memberGroupPackageId) {
        List<GroupPackageMember> members = memberGroupPackageService.getGroupPackageMembers(memberGroupPackageId);
        return Result.success(members);
    }

    /**
     * 使用团包
     */
    @PostMapping("/use")
    public Result<String> useGroupPackage(
            @RequestParam Long memberGroupPackageId,
            @RequestParam Long memberId,
            @RequestParam String usageType,
            @RequestParam Integer usageValue,
            @RequestParam(required = false) String description) {
        
        boolean success = memberGroupPackageService.useGroupPackage(
                memberGroupPackageId, memberId, usageType, usageValue, description);
        
        if (success) {
            return Result.success("使用成功");
        } else {
            return Result.error("使用失败，请检查团包状态或余量");
        }
    }

    /**
     * 检查团包是否有效
     */
    @GetMapping("/valid/{memberGroupPackageId}")
    public Result<Boolean> isGroupPackageValid(@PathVariable Long memberGroupPackageId) {
        boolean valid = memberGroupPackageService.isGroupPackageValid(memberGroupPackageId);
        return Result.success(valid);
    }

    /**
     * 更新团包状态（定时任务调用）
     */
    @PostMapping("/update-status")
    public Result<String> updateGroupPackageStatus() {
        memberGroupPackageService.updateGroupPackageStatus();
        return Result.success("状态更新完成");
    }

    /**
     * 获取客户端IP地址
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty() && !"unknown".equalsIgnoreCase(xForwardedFor)) {
            return xForwardedFor.split(",")[0];
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty() && !"unknown".equalsIgnoreCase(xRealIp)) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }
} 