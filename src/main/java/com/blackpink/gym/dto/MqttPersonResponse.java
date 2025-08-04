package com.blackpink.gym.dto;

import lombok.Data;
import java.util.List;

/**
 * MQTT人员管理响应DTO
 */
@Data
public class MqttPersonResponse {
    
    /**
     * 人员操作结果
     */
    @Data
    public static class PersonResult {
        private String personId;
        private Boolean result;
        private String message;
    }
    
    /**
     * 人脸操作结果
     */
    @Data
    public static class FaceResult {
        private Integer code;
        private String message;
        private String registerId;
        private Boolean result;
    }
    
    /**
     * 指纹操作结果
     */
    @Data
    public static class FingerResult {
        private Integer code;
        private String message;
        private String registerId;
        private Boolean result;
    }
    
    /**
     * 人员列表项
     */
    @Data
    public static class PersonListItem {
        private MqttPersonRequest.PersonInfo person;
        private List<FaceInfo> face;
        private List<FingerInfo> finger;
    }
    
    /**
     * 人脸信息（用于查询响应）
     */
    @Data
    public static class FaceInfo {
        private String registerId;
    }
    
    /**
     * 指纹信息（用于查询响应）
     */
    @Data
    public static class FingerInfo {
        private String registerId;
    }
    
    // ==== 人员注册响应 ====
    @Data
    public static class AddPersonResponse {
        private MqttPersonRequest.PersonInfo person;
        private List<FaceResult> face;
        private List<FingerResult> finger;
        private List<MqttPersonRequest.RuleInfo> rule;
    }
    
    // ==== 人员删除响应 ====
    @Data
    public static class DeletePersonResponse {
        private List<PersonResult> person;
    }
    
    // ==== 人员更新响应 ====
    @Data
    public static class UpdatePersonResponse {
        private List<FaceResult> face;
        private List<FingerResult> finger;
    }
    
    // ==== 人员查询响应 ====
    @Data
    public static class FindPersonResponse {
        private Integer total;
        private List<PersonListItem> list;
    }
    
    // ==== 获取人员详细信息响应 ====
    @Data
    public static class GetPersonInfoResponse {
        private Long endAt;
        private String ruleId;
        private Long startAt;
        private PersonDetailInfo person;
        private List<MqttPersonRequest.RuleInfo> rule;
    }
    
    /**
     * 人员详细信息
     */
    @Data
    public static class PersonDetailInfo {
        private String cardNo;
        private Long createdAt;
        private Long endAt;
        private String idNumber;
        private String idCardType;
        private String name;
        private String password;
        private String permit;
        private String personId;
        private String phone;
        private String qrCode;
        private String remark;
        private String remoteId;
    }
} 