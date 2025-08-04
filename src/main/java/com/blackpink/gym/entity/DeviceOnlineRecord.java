package com.blackpink.gym.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 设备上线记录实体类
 */
@Data
@TableName("device_online_record")
public class DeviceOnlineRecord {
    
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 设备序列号
     */
    private String deviceNo;
    
    /**
     * 设备名称
     */
    private String deviceName;
    
    /**
     * 设备IP地址
     */
    private String deviceIp;
    
    /**
     * 设备型号
     */
    private String deviceModel;
    
    /**
     * 固件版本号
     */
    private String productVersion;
    
    /**
     * 协议版本
     */
    private String protocolVersion;
    
    /**
     * 内核版本
     */
    private String kernelVersion;
    
    /**
     * 系统版本
     */
    private String systemVersion;
    
    /**
     * 人脸特征版本
     */
    private String faceVersion;
    
    /**
     * 指纹特征版本
     */
    private String fingerVersion;
    
    /**
     * 人脸SDK版本
     */
    private String faceSdkVersion;
    
    /**
     * 指纹SDK版本
     */
    private String fingerSdkVersion;
    
    /**
     * 设备回复topic
     */
    private String replyTopic;
    
    /**
     * 是否支持QoS更新
     */
    private Boolean updateQos;
    
    /**
     * 是否支持数据压缩
     */
    private Boolean enableCompress;
    
    /**
     * SIM卡运营商名称
     */
    private String simCardName;
    
    /**
     * SIM卡ICCID
     */
    private String simCardIccid;
    
    /**
     * 上线时间
     */
    private LocalDateTime onlineTime;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
    
    /**
     * 是否删除 (0:未删除, 1:已删除)
     */
    private Integer deleted;
} 