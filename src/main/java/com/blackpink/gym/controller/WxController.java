package com.blackpink.gym.controller;

import com.blackpink.gym.annotation.OperationLog;
import com.blackpink.gym.common.Result;
import com.blackpink.gym.dto.WxLoginRequest;
import com.blackpink.gym.dto.WxBindPhoneRequest;
import com.blackpink.gym.dto.WxBindMemberRequest;
import com.blackpink.gym.service.WxService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * 微信小程序相关接口
 * 
 * @author BlackPink
 * @date 2024-06-24
 */
@Slf4j
@RestController
@RequestMapping("/wx")
@CrossOrigin(origins = "*")
public class WxController {

    @Autowired
    private WxService wxService;

    /**
     * 微信登录
     */
    @PostMapping("/login")
    @OperationLog(description = "微信登录", type = "登录")
    public Result<?> wxLogin(@Valid @RequestBody WxLoginRequest request) {
        try {
            log.info("微信登录请求: code={}", request.getCode());
            
            // 调用微信登录服务
            return Result.success(wxService.wxLogin(request));
            
        } catch (Exception e) {
            log.error("微信登录失败", e);
            return Result.error("登录失败: " + e.getMessage());
        }
    }

    /**
     * 绑定手机号
     */
    @PostMapping("/bind-phone")
    @OperationLog(description = "绑定手机号", type = "绑定")
    public Result<?> bindPhone(@Valid @RequestBody WxBindPhoneRequest request) {
        try {
            log.info("绑定手机号请求: phone={}", request.getPhone());
            
            return Result.success(wxService.bindPhone(request));
            
        } catch (Exception e) {
            log.error("绑定手机号失败", e);
            return Result.error("绑定失败: " + e.getMessage());
        }
    }

    /**
     * 绑定会员
     */
    @PostMapping("/bind-member")
    @OperationLog(description = "绑定会员", type = "绑定")
    public Result<?> bindMember(@Valid @RequestBody WxBindMemberRequest request) {
        try {
            log.info("绑定会员请求: memberNo={}", request.getMemberNo());
            
            return Result.success(wxService.bindMember(request));
            
        } catch (Exception e) {
            log.error("绑定会员失败", e);
            return Result.error("绑定失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户信息
     */
    @GetMapping("/user-info")
    @OperationLog(description = "获取用户信息", type = "查询")
    public Result<?> getUserInfo(@RequestHeader("Authorization") String token) {
        try {
            log.info("获取用户信息请求");
            
            return Result.success(wxService.getUserInfo(token));
            
        } catch (Exception e) {
            log.error("获取用户信息失败", e);
            return Result.error("获取失败: " + e.getMessage());
        }
    }

    /**
     * 刷新token
     */
    @PostMapping("/refresh-token")
    @OperationLog(description = "刷新token", type = "刷新")
    public Result<?> refreshToken(@RequestHeader("Authorization") String token) {
        try {
            log.info("刷新token请求");
            
            return Result.success(wxService.refreshToken(token));
            
        } catch (Exception e) {
            log.error("刷新token失败", e);
            return Result.error("刷新失败: " + e.getMessage());
        }
    }
} 