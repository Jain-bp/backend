package com.blackpink.gym.dto;

import lombok.Data;
import java.util.List;

/**
 * MQTT人员管理请求DTO
 */
@Data
public class MqttPersonRequest {
    
    /**
     * 人员信息
     */
    @Data
    public static class PersonInfo {
        private String personId;
        private String name;
        private String cardNo;
        private String idNumber;
        private String idCardType;
        private String password;
        private String qrCode;
        private String orgId;
    }
    
    /**
     * 人脸信息
     */
    @Data
    public static class FaceInfo {
        private String url;
        private String image;
        private String registerId;
        private FaceBox faceBox;
    }
    
    /**
     * 人脸框信息
     */
    @Data
    public static class FaceBox {
        private Integer xmin;
        private Integer xmax;
        private Integer ymin;
        private Integer ymax;
    }
    
    /**
     * 指纹信息
     */
    @Data
    public static class FingerInfo {
        private String feature;
        private String version;
        private String registerId;
    }
    
    /**
     * 规则信息
     */
    @Data
    public static class RuleInfo {
        private ReaderRule readerRule;
        private TimezoneRule timezoneRule;
    }
    
    /**
     * 读头规则
     */
    @Data
    public static class ReaderRule {
        private String ruleId;
        private String name;
        private Integer mode;
        private Integer type;
        private String permit;
        private String position;
        private String remark;
        private String remoteId;
        private Integer remoteType;
        private Long startAt;
        private Long endAt;
        private Object content;
    }
    
    /**
     * 时间规则
     */
    @Data
    public static class TimezoneRule {
        private String ruleId;
        private String name;
        private Object content;
        private Long startAt;
        private Long endAt;
    }
    
    /**
     * 分页信息
     */
    @Data
    public static class PageInfo {
        private Integer pageNum;
        private Integer limit;
    }
    
    /**
     * 特征过滤信息
     */
    @Data
    public static class HasFeature {
        private Integer face;  // 0：没有注册照，1：有人脸，2：全部
        private Integer finger; // 0：没有指纹，1：有指纹，2：全部
    }
    
    // ==== 人员注册请求 ====
    @Data
    public static class AddPersonRequest {
        private PersonInfo person;
        private List<FaceInfo> face;
        private List<FingerInfo> finger;
        private List<RuleInfo> rule;
    }
    
    // ==== 人员更新请求 ====
    @Data
    public static class UpdatePersonRequest {
        private PersonInfo person;
        private List<FaceInfo> face;
        private List<FingerInfo> finger;
        private List<RuleInfo> rule;
    }
    
    // ==== 人员删除请求 ====
    @Data
    public static class DeletePersonRequest {
        private List<String> personId;
    }
    
    // ==== 人员查询请求 ====
    @Data
    public static class FindPersonRequest {
        private String name;
        private String orgId;
        private String idNumber;
        private String idCardType;
        private String cardNo;
        private PageInfo page;
        private Boolean sort;
        private HasFeature hasFeature;
        private String registerId;
        private Object expand;
    }
    
    // ==== 获取人员详细信息请求 ====
    @Data
    public static class GetPersonInfoRequest {
        private String personId;
    }
} 