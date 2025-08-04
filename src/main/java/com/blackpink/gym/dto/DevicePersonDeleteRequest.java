package com.blackpink.gym.dto;

import lombok.Data;

/**
 * 闸机设备人员删除请求DTO
 */
@Data
public class DevicePersonDeleteRequest {
    
    /**
     * 设备密码
     */
    private String pass;
    
    /**
     * 人员ID，多个用逗号分隔，传入-1删除所有人员
     */
    private String id;
} 