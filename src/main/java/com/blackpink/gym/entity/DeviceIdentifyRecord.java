package com.blackpink.gym.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 设备识别记录实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("device_identify_record")
public class DeviceIdentifyRecord {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    @TableField("device_key")
    private String deviceKey;
    
    @TableField("device_ip")
    private String deviceIp;
    
    @TableField("person_id")
    private String personId;
    
    @TableField("member_no")
    private String memberNo;
    
    @TableField("member_name")
    private String memberName;
    
    @TableField("identify_time")
    private Long identifyTime;
    
    @TableField("identify_type")
    private String identifyType;
    
    @TableField("alive_type")
    private String aliveType;
    
    @TableField("pass_time_type")
    private String passTimeType;
    
    @TableField("permission_time_type")
    private String permissionTimeType;
    
    @TableField("identify_mode")
    private String identifyMode;
    
    @TableField("type_detail")
    private String typeDetail;
    
    @TableField("photo_path")
    private String photoPath;
    
    @TableField("base64_photo")
    private String base64Photo;
    
    @TableField("callback_status")
    private Integer callbackStatus;
    
    @TableField("create_time")
    private LocalDateTime createTime;
    
    @TableField("update_time")
    private LocalDateTime updateTime;
} 