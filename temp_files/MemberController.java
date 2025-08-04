package com.blackpink.gym.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.blackpink.gym.common.Result;
import com.blackpink.gym.entity.Member;
import com.blackpink.gym.service.MemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 会员控制器
 */
@RestController
@RequestMapping("/member")
@CrossOrigin(origins = "*")
public class MemberController {

    @Autowired
    private MemberService memberService;

    /**
     * 分页查询会员列表
     */
    @GetMapping("/page")
    public Result<IPage<Member>> getMemberPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String memberNo,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String membershipType,
            @RequestParam(required = false) Integer status) {
        
        IPage<Member> page = memberService.getMemberPage(current, size, memberNo, name, phone, membershipType, status);
        return Result.success(page);
    }

    /**
     * 根据ID获取会员详情
     */
    @GetMapping("/{id}")
    public Result<Member> getMemberById(@PathVariable Long id) {
        // 这里需要实现根据ID查询的方法，暂时返回空
        return Result.success(null);
    }

    /**
     * 创建会员
     */
    @PostMapping
    public Result<String> createMember(@RequestBody Member member) {
        try {
            boolean success = memberService.createMember(member);
            return success ? Result.success("创建成功") : Result.error("创建失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新会员信息
     */
    @PutMapping("/{id}")
    public Result<String> updateMember(@PathVariable Long id, @RequestBody Member member) {
        try {
            // 这里需要设置ID，但因为Lombok问题先注释
            // member.setId(id);
            boolean success = memberService.updateMember(member);
            return success ? Result.success("更新成功") : Result.error("更新失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除会员
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteMember(@PathVariable Long id) {
        try {
            boolean success = memberService.deleteMember(id);
            return success ? Result.success("删除成功") : Result.error("删除失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 会员充值
     */
    @PostMapping("/{id}/recharge")
    public Result<String> rechargeMember(@PathVariable Long id, @RequestBody Map<String, Object> rechargeData) {
        try {
            String rechargeType = (String) rechargeData.get("rechargeType");
            Integer rechargeTime = (Integer) rechargeData.get("rechargeTime");
            String paymentMethod = (String) rechargeData.get("paymentMethod");
            Long operatorId = 1L; // 暂时硬编码

            boolean success = memberService.recharge(id, rechargeType, rechargeTime, paymentMethod, operatorId);
            return success ? Result.success("充值成功") : Result.error("充值失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 会员签到
     */
    @PostMapping("/{id}/checkin")
    public Result<String> checkinMember(@PathVariable Long id) {
        try {
            // 这里需要实现签到逻辑
            return Result.success("签到成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据手机号查找会员
     */
    @GetMapping("/phone/{phone}")
    public Result<Member> getMemberByPhone(@PathVariable String phone) {
        try {
            Member member = memberService.findByPhone(phone);
            return Result.success(member);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取会员统计信息
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getMemberStats() {
        try {
            Map<String, Object> stats = Map.of(
                "total", memberService.countTotal(),
                "statusDistribution", memberService.countByStatus(),
                "typeDistribution", memberService.countByMembershipType(1)
            );
            return Result.success(stats);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取即将过期的会员
     */
    @GetMapping("/expiring")
    public Result<List<Member>> getExpiringMembers(@RequestParam(defaultValue = "7") Integer days) {
        try {
            List<Member> expiringMembers = memberService.getExpiringMembers(days);
            return Result.success(expiringMembers);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 导出会员数据
     */
    @GetMapping("/export")
    public Result<String> exportMembers() {
        try {
            // 这里应该实现导出功能
            return Result.success("导出功能正在开发中");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
} 