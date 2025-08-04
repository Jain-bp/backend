package com.blackpink.gym.service;

import com.blackpink.gym.dto.WxLoginRequest;
import com.blackpink.gym.dto.WxBindPhoneRequest;
import com.blackpink.gym.dto.WxBindMemberRequest;

import java.util.Map;

/**
 * 微信服务接口
 * 
 * @author BlackPink
 * @date 2024-06-24
 */
public interface WxService {
    
    /**
     * 微信登录
     * 
     * @param request 登录请求
     * @return 登录结果
     */
    Map<String, Object> wxLogin(WxLoginRequest request);
    
    /**
     * 绑定手机号
     * 
     * @param request 绑定请求
     * @return 绑定结果
     */
    Map<String, Object> bindPhone(WxBindPhoneRequest request);
    
    /**
     * 绑定会员
     * 
     * @param request 绑定请求
     * @return 绑定结果
     */
    Map<String, Object> bindMember(WxBindMemberRequest request);
    
    /**
     * 获取用户信息
     * 
     * @param token JWT token
     * @return 用户信息
     */
    Map<String, Object> getUserInfo(String token);
    
    /**
     * 刷新token
     * 
     * @param token 旧token
     * @return 新token
     */
    Map<String, Object> refreshToken(String token);
} 