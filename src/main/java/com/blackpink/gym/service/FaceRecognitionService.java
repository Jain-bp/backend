package com.blackpink.gym.service;

import com.blackpink.gym.entity.Member;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * 人脸识别服务接口
 */
public interface FaceRecognitionService {
    
    /**
     * 识别人脸并返回匹配的会员信息
     * @param imageFile 人脸图片文件
     * @return 识别结果，包含会员信息和置信度
     */
    Map<String, Object> recognizeFace(MultipartFile imageFile);
    
    /**
     * 绑定会员人脸信息
     * @param memberId 会员ID
     * @param imageFile 人脸图片文件
     * @return 绑定结果
     */
    boolean bindMemberFace(Long memberId, MultipartFile imageFile);
    
    /**
     * 更新会员人脸信息
     * @param memberId 会员ID
     * @param imageFile 新的人脸图片文件
     * @return 更新结果
     */
    boolean updateMemberFace(Long memberId, MultipartFile imageFile);
    
    /**
     * 删除会员人脸信息
     * @param memberId 会员ID
     * @return 删除结果
     */
    boolean deleteMemberFace(Long memberId);
    
    /**
     * 检查会员是否已绑定人脸信息
     * @param memberId 会员ID
     * @return 是否已绑定
     */
    boolean hasFaceInfo(Long memberId);
    
    /**
     * 提取人脸特征
     * @param imageFile 图片文件
     * @return 人脸特征数据
     */
    String extractFaceFeatures(MultipartFile imageFile);
    
    /**
     * 比较两个人脸特征的相似度
     * @param features1 特征1
     * @param features2 特征2
     * @return 相似度评分（0-1之间）
     */
    double compareFaceFeatures(String features1, String features2);
    
    /**
     * 获取会员人脸图片的Base64编码
     * @param memberId 会员ID
     * @return 人脸图片Base64编码，如果不存在则返回null
     */
    String getMemberFaceBase64(Long memberId);
    
    /**
     * 获取会员人脸缩略图的Base64编码
     * @param memberId 会员ID
     * @return 人脸缩略图Base64编码，如果不存在则返回null
     */
    String getMemberFaceThumbnail(Long memberId);
    
    /**
     * 同步会员人脸信息到所有设备
     * @param memberId 会员ID
     * @return 同步结果
     */
    boolean syncMemberFaceToAllDevices(Long memberId);
    
    /**
     * 从所有设备删除会员人脸信息
     * @param memberId 会员ID
     * @return 删除结果
     */
    boolean deleteMemberFaceFromAllDevices(Long memberId);
} 