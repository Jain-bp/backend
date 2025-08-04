package com.blackpink.gym.dto;

import lombok.Data;

/**
 * 设备识别回调请求DTO
 */
@Data
public class DeviceIdentifyCallbackRequest {
    
    private String deviceKey;           // 设备序列号
    private String time;               // 识别记录毫秒级时间戳
    private String ip;                 // 设备当前IP地址
    private String personId;           // 人员ID
    private String path;               // 照片存储路径
    private String idcardNum;          // personId对应的卡号
    private String model;              // 识别模式
    private String passTimeType;       // 有效时间段判断
    private String permissionTimeType; // 有效日期判断
    private String aliveType;          // 活体判断结果
    private String identifyType;       // 人员比对结果
    private String data;               // 身份证信息(加密)
    private String type;               // 识别方式_人员类型
    private String base64;             // 现场照base64码
    private String recModeType;        // 识别模式判断(已废弃)
    private Integer recType;           // 识别方式 1:本地识别 2:云端识别
    private Integer dstOffset;         // 夏令时时间偏移(秒)
    private Integer passbackTriggerType; // 反潜触发类型
    private Integer maskState;         // 口罩状态
    private String workCode;           // 工作码
    private String attendance;         // 考勤状态
} 