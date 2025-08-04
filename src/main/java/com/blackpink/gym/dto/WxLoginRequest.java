package com.blackpink.gym.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * 微信登录请求DTO
 * 
 * @author BlackPink
 * @date 2024-06-24
 */
@Data
public class WxLoginRequest {
    
    /**
     * 微信登录code
     */
    @NotBlank(message = "登录code不能为空")
    private String code;
    
    /**
     * 用户信息
     */
    private WxUserInfo userInfo;
    
    @Data
    public static class WxUserInfo {
        /**
         * 微信昵称
         */
        private String nickName;
        
        /**
         * 头像URL
         */
        private String avatarUrl;
        
        /**
         * 性别
         */
        private Integer gender;
        
        /**
         * 国家
         */
        private String country;
        
        /**
         * 省份
         */
        private String province;
        
        /**
         * 城市
         */
        private String city;
        
        /**
         * 语言
         */
        private String language;
    }
} 