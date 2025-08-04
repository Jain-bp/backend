package com.blackpink.gym.dto;

import lombok.Data;

/**
 * 设备上线回复DTO
 */
@Data
public class DeviceOnlineResponse {
    
    /**
     * 是否开启绑定模式
     */
    private Boolean bind;
    
    /**
     * 平台是否订阅了replyTopic
     */
    private Boolean subscribedReply;
    
    /**
     * 平台要求设备订阅topic的等级
     */
    private Integer requireQos;
    
    /**
     * 平台Key
     */
    private String platformKey;
    
    /**
     * 平台下发的设备显示名字
     */
    private String platformName;
    
    /**
     * 平台下发的偏移量IV
     */
    private String platformIV;
    
    /**
     * 平台是否支持数据压缩
     */
    private Boolean compress;
    
    /**
     * 创建默认的设备上线回复
     */
    public static DeviceOnlineResponse createDefault() {
        DeviceOnlineResponse response = new DeviceOnlineResponse();
        response.setBind(false);
        response.setSubscribedReply(true);
        response.setRequireQos(0);
        response.setPlatformKey("123456789012345678901234");
        response.setPlatformName("BlackPink健身房管理系统");
        response.setPlatformIV("1234567890123456");
        response.setCompress(false);
        return response;
    }
} 