package com.blackpink.gym.dto;

import lombok.Data;

/**
 * MQTT识别记录推送DTO
 */
@Data
public class MqttIdentifyRecord {
    
    /**
     * 识别记录推送请求
     */
    @Data
    public static class PushIdentifyRecordRequest {
        private String recordId;        // 识别记录id
        private String personId;        // 人员id
        private Integer type;           // 按照位掩码方式
        private String name;            // 识别时人员姓名
        private Integer mode;           // 识别模式：0：本地识别，1：远程识别
        private Integer result;         // 识别结果：0：成功，1：失败
        private Integer failType;       // 失败类型
        private Integer soptType;       // 识别现场类型
        private Long createAt;          // 识别时间
        private String cardNo;          // 人员绑定的卡号
        private String idNumber;        // 人员绑定的身份证件号
        private String idCardType;      // 身份证件类型
        private Boolean multiple;       // 是否是多人识别
        private SpotContent spotContent; // 现场信息
        private Integer groupStatus;    // 组状态：0：单人 1：多人
    }
    
    /**
     * 现场信息
     */
    @Data
    public static class SpotContent {
        private String spotImage;       // 现场照base64编码
    }
    
    /**
     * 识别记录推送响应
     */
    @Data
    public static class PushIdentifyRecordResponse {
        // 通常只需要基本的成功响应结构
        // 具体数据由业务需要决定
    }
} 