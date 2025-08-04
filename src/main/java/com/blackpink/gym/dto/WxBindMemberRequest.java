package com.blackpink.gym.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;

/**
 * 绑定会员请求DTO
 * 
 * @author BlackPink
 * @date 2024-06-24
 */
@Data
public class WxBindMemberRequest {
    
    /**
     * 会员编号
     */
    @NotBlank(message = "会员编号不能为空")
    private String memberNo;
    
    /**
     * 微信openId（从token中获取）
     */
    private String openId;
} 