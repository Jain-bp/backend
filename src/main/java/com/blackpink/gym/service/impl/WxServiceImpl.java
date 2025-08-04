package com.blackpink.gym.service.impl;

import com.blackpink.gym.dto.WxLoginRequest;
import com.blackpink.gym.dto.WxBindPhoneRequest;
import com.blackpink.gym.dto.WxBindMemberRequest;
import com.blackpink.gym.entity.Member;
import com.blackpink.gym.mapper.MemberMapper;
import com.blackpink.gym.service.WxService;
import com.blackpink.gym.utils.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 微信服务实现类
 * 
 * @author BlackPink
 * @date 2024-06-24
 */
@Slf4j
@Service
public class WxServiceImpl implements WxService {

    @Autowired
    private MemberMapper memberMapper;

    @Autowired
    private JwtUtils jwtUtils;

    @Override
    public Map<String, Object> wxLogin(WxLoginRequest request) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 这里应该调用微信API验证code，获取openId和sessionKey
            // 为了演示，我们模拟生成一个openId
            String openId = "mock_openid_" + System.currentTimeMillis();
            
            // 检查是否已经绑定手机号
            // 检查是否已经绑定会员
            Member member = memberMapper.selectByOpenId(openId);
            
            if (member != null) {
                // 已绑定会员，直接登录成功
                String token = jwtUtils.generateToken(member.getId().toString(), "MEMBER");
                
                result.put("success", true);
                result.put("token", token);
                result.put("memberInfo", member);
                result.put("needBindPhone", false);
                result.put("needBindMember", false);
            } else {
                // 未绑定会员，需要绑定流程
                // 临时token，用于绑定流程
                String tempToken = jwtUtils.generateToken(openId, "TEMP");
                
                result.put("success", true);
                result.put("tempToken", tempToken);
                result.put("needBindPhone", true);
                result.put("needBindMember", true);
                result.put("openId", openId);
            }
            
        } catch (Exception e) {
            log.error("微信登录失败", e);
            result.put("success", false);
            result.put("message", "登录失败: " + e.getMessage());
        }
        
        return result;
    }

    @Override
    public Map<String, Object> bindPhone(WxBindPhoneRequest request) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 从token中获取openId（这里简化处理）
            String openId = request.getOpenId();
            
            // 检查手机号是否已被其他用户绑定
            Member existingMember = memberMapper.selectByPhone(request.getPhone());
            if (existingMember != null && !openId.equals(existingMember.getOpenId())) {
                result.put("success", false);
                result.put("message", "该手机号已被其他用户绑定");
                return result;
            }
            
            // 绑定手机号成功
            result.put("success", true);
            result.put("needBindMember", true);
            result.put("message", "手机号绑定成功");
            
        } catch (Exception e) {
            log.error("绑定手机号失败", e);
            result.put("success", false);
            result.put("message", "绑定失败: " + e.getMessage());
        }
        
        return result;
    }

    @Override
    public Map<String, Object> bindMember(WxBindMemberRequest request) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            String openId = request.getOpenId();
            
            // 查找会员信息
            Member member = memberMapper.selectByMemberNo(request.getMemberNo());
            if (member == null) {
                result.put("success", false);
                result.put("message", "会员编号不存在");
                return result;
            }
            
            // 检查会员是否已被其他微信号绑定
            if (member.getOpenId() != null && !member.getOpenId().equals(openId)) {
                result.put("success", false);
                result.put("message", "该会员已被其他微信号绑定");
                return result;
            }
            
            // 绑定微信openId到会员
            member.setOpenId(openId);
            memberMapper.updateById(member);
            
            // 生成正式token
            String token = jwtUtils.generateToken(member.getId().toString(), "MEMBER");
            
            result.put("success", true);
            result.put("token", token);
            result.put("memberInfo", member);
            result.put("message", "会员绑定成功");
            
        } catch (Exception e) {
            log.error("绑定会员失败", e);
            result.put("success", false);
            result.put("message", "绑定失败: " + e.getMessage());
        }
        
        return result;
    }

    @Override
    public Map<String, Object> getUserInfo(String token) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 从token中解析用户信息
            String memberId = jwtUtils.getUserIdFromToken(token.replace("Bearer ", ""));
            
            Member member = memberMapper.selectById(Long.valueOf(memberId));
            if (member == null) {
                result.put("success", false);
                result.put("message", "用户不存在");
                return result;
            }
            
            result.put("success", true);
            result.put("memberInfo", member);
            
        } catch (Exception e) {
            log.error("获取用户信息失败", e);
            result.put("success", false);
            result.put("message", "获取失败: " + e.getMessage());
        }
        
        return result;
    }

    @Override
    public Map<String, Object> refreshToken(String token) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 验证旧token并生成新token
            String memberId = jwtUtils.getUserIdFromToken(token.replace("Bearer ", ""));
            String newToken = jwtUtils.generateToken(memberId, "MEMBER");
            
            result.put("success", true);
            result.put("token", newToken);
            
        } catch (Exception e) {
            log.error("刷新token失败", e);
            result.put("success", false);
            result.put("message", "刷新失败: " + e.getMessage());
        }
        
        return result;
    }
} 