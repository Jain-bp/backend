package com.blackpink.gym.dto;

import lombok.Data;

/**
 * 闸机设备API响应DTO
 */
@Data
public class DevicePersonResponse {
    
    /**
     * 响应码
     */
    private String code;
    
    /**
     * 响应消息
     */
    private String msg;
    
    /**
     * 操作结果 1:成功 0:失败
     */
    private Integer result;
    
    /**
     * 是否成功
     */
    private Boolean success;
    
    /**
     * 响应数据
     */
    private Object data;
    
    /**
     * 人员注册成功后的数据
     */
    @Data
    public static class PersonData {
        private String id;
        private String name;
        private String idcardNum;
        private String iDNumber;
        private String phone;
        private String tag;
        private String password;
        private String qrCode;
        private Integer facePermission;
        private Integer idCardPermission;
        private Integer iDNumberPermission;
        private Integer passwordPermission;
        private Integer fingerPermission;
        private Integer qrCodePermission;
        private Integer faceAndCardPermission;
        private Integer cardAndPasswordPermission;
        private Integer faceAndQrCodePermission;
        private Integer faceAndFingerPermission;
        private Long createTime;
    }
    
    /**
     * 人员删除响应数据
     */
    @Data
    public static class DeleteData {
        /**
         * 有效删除的ID
         */
        private String effective;
        
        /**
         * 无效的ID
         */
        private String invalid;
    }
} 