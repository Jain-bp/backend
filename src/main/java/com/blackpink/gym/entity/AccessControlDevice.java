package com.blackpink.gym.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 闸机设备实体类
 */
@Data
@TableName("access_control_device")
public class AccessControlDevice {
    
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 设备名称
     */
    @TableField("device_name")
    private String deviceName;
    
    /**
     * 设备IP地址
     */
    @TableField("device_ip")
    private String deviceIp;
    
    /**
     * 设备端口
     */
    @TableField("device_port")
    private Integer devicePort;
    
    /**
     * 设备密码
     */
    @TableField("device_password")
    private String devicePassword;
    
    /**
     * 设备类型
     */
    @TableField("device_type")
    private String deviceType;
    
    /**
     * 设备序列号
     */
    @TableField("serial_number")
    private String serialNumber;
    
    /**
     * MQTT服务器地址
     */
    @TableField("mqtt_server")
    private String mqttServer;
    
    /**
     * MQTT端口
     */
    @TableField("mqtt_port")
    private Integer mqttPort;
    
    /**
     * MQTT用户名
     */
    @TableField("mqtt_username")
    private String mqttUsername;
    
    /**
     * MQTT密码
     */
    @TableField("mqtt_password")
    private String mqttPassword;
    
    /**
     * MQTT客户端ID
     */
    @TableField("mqtt_client_id")
    private String mqttClientId;
    
    /**
     * 通信协议类型：HTTP/MQTT
     */
    @TableField("protocol_type")
    private String protocolType;
    
    /**
     * 设备位置
     */
    @TableField("location")
    private String location;
    
    /**
     * 设备状态 1-在线 0-离线
     */
    @TableField("status")
    private Integer status;
    
    /**
     * 是否启用 1-启用 0-禁用
     */
    @TableField("enabled")
    private Integer enabled;
    
    /**
     * 最后心跳时间
     */
    @TableField("last_heartbeat")
    private LocalDateTime lastHeartbeat;
    
    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    /**
     * 是否删除：1-已删除，0-未删除（已停用软删除，现在为硬删除）
     */
    @TableField("deleted")
    private Integer deleted;
    
    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
} 