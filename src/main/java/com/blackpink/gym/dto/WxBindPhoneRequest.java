package com.blackpink.gym.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * 绑定手机号请求DTO
 * 
 * @author BlackPink
 * @date 2024-06-24
 */
@Data
public class WxBindPhoneRequest {
    
    /**
     * 手机号
     */
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;
    
    /**
     * 微信openId（从token中获取）
     */
    private String openId;
} 