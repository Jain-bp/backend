package com.blackpink.gym.dto;

import lombok.Data;
import java.util.List;

/**
 * 闸机设备人员注册请求DTO
 */
@Data
public class DevicePersonRequest {
    
    /**
     * 设备密码
     */
    private String pass;
    
    /**
     * 人员信息
     */
    private PersonInfo person;
    
    /**
     * 注册照片1
     */
    private FaceInfo face1;
    
    /**
     * 注册照片2
     */
    private FaceInfo face2;
    
    /**
     * 注册照片3
     */
    private FaceInfo face3;
    
    @Data
    public static class PersonInfo {
        /**
         * 人员ID
         */
        private String id;
        
        /**
         * 人员名称
         */
        private String name;
        
        /**
         * 人员卡号
         */
        private String idcardNum;
        
        /**
         * 身份证号
         */
        private String iDNumber;
        
        /**
         * 手机号
         */
        private String phone;
        
        /**
         * 人员备注
         */
        private String tag;
        
        /**
         * 用户密码
         */
        private String password;
        
        /**
         * 二维码内容
         */
        private String qrCode;
        
        /**
         * 人脸验证权限 1:关 2:开
         */
        private Integer facePermission = 2;
        
        /**
         * 刷卡验证权限 1:关 2:开
         */
        private Integer idCardPermission = 2;
        
        /**
         * 身份证验证权限 1:关 2:开
         */
        private Integer iDNumberPermission = 2;
        
        /**
         * 密码验证权限 1:关 2:开
         */
        private Integer passwordPermission = 1;
        
        /**
         * 指纹验证权限 1:关 2:开
         */
        private Integer fingerPermission = 1;
        
        /**
         * 二维码权限 1:关 2:开
         */
        private Integer qrCodePermission = 1;
        
        /**
         * 人脸&卡验证权限 1:关 2:开
         */
        private Integer faceAndCardPermission = 1;
        
        /**
         * 刷卡+密码权限 1:关 2:开
         */
        private Integer cardAndPasswordPermission = 1;
        
        /**
         * 人脸+二维码权限 1:关 2:开
         */
        private Integer faceAndQrCodePermission = 1;
        
        /**
         * 人脸+指纹权限 1:关 2:开
         */
        private Integer faceAndFingerPermission = 1;
        
        /**
         * 人员类型 0:长期人员 1:临时员工
         */
        private Integer role = 0;
        
        /**
         * 关联的计划表
         */
        private String scheduleId;
    }
    
    @Data
    public static class FaceInfo {
        /**
         * 照片ID
         */
        private String faceId;
        
        /**
         * 照片URL
         */
        private String url;
        
        /**
         * 照片base64编码
         */
        private String base64;
        
        /**
         * 是否宽松检测
         */
        private Boolean isEasyWay = false;
        
        /**
         * 人像框位置
         */
        private BoundingBox bbox;
    }
    
    @Data
    public static class BoundingBox {
        private Integer bottom;
        private Boolean empty;
        private Integer left;
        private Integer right;
        private Integer top;
    }
} 