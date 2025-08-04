package com.blackpink.gym.dto;

import lombok.Data;

/**
 * 设备上线请求DTO
 */
@Data
public class DeviceOnlineRequest {
    
    /**
     * 设备序列号
     */
    private String deviceNo;
    
    /**
     * 固件版本号
     */
    private String productVersion;
    
    /**
     * 协议版本
     */
    private String protocolVersion;
    
    /**
     * 设备本地IP
     */
    private String deviceIP;
    
    /**
     * 算法特征版本
     */
    private FeatVersion featVersion;
    
    /**
     * 算法SDK版本
     */
    private AlgSDKVersion algSDKVersion;
    
    /**
     * 设备型号
     */
    private String deviceModel;
    
    /**
     * 设备名称
     */
    private String deviceName;
    
    /**
     * 内核版本
     */
    private String kernelVersion;
    
    /**
     * 系统版本
     */
    private String systemVersion;
    
    /**
     * 是否支持修改topic订阅等级
     */
    private Boolean updateQos;
    
    /**
     * 设备回复topic
     */
    private String replyTopic;
    
    /**
     * 是否支持mqtt负载数据压缩
     */
    private Boolean enableCompress;
    
    /**
     * SIM卡信息
     */
    private SimCard simCard;
    
    /**
     * 算法特征版本
     */
    @Data
    public static class FeatVersion {
        /**
         * 人脸特征版本
         */
        private String face;
        
        /**
         * 指纹特征版本
         */
        private String finger;
    }
    
    /**
     * 算法SDK版本
     */
    @Data
    public static class AlgSDKVersion {
        /**
         * 人脸SDK版本
         */
        private String face;
        
        /**
         * 指纹SDK版本
         */
        private String finger;
    }
    
    /**
     * SIM卡信息
     */
    @Data
    public static class SimCard {
        /**
         * 运营商名称
         */
        private String name;
        
        /**
         * SIM卡ID
         */
        private String iccid;
    }
} 