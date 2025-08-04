package com.blackpink.gym.service.impl;

import com.blackpink.gym.entity.FaceInfo;
import com.blackpink.gym.entity.Member;
import com.blackpink.gym.mapper.FaceInfoMapper;
import com.blackpink.gym.mapper.MemberMapper;
import com.blackpink.gym.service.FaceRecognitionService;
import com.blackpink.gym.service.AccessControlDeviceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.*;
import javax.imageio.ImageIO;

/**
 * 人脸识别服务实现类
 * 注意：这是一个模拟实现，实际项目中需要集成真实的人脸识别SDK
 */
@Slf4j
@Service
public class FaceRecognitionServiceImpl implements FaceRecognitionService {

    @Autowired
    private FaceInfoMapper faceInfoMapper;
    
    @Autowired
    private MemberMapper memberMapper;
    
    @Autowired
    private AccessControlDeviceService accessControlDeviceService;
    
    private static final double DEFAULT_CONFIDENCE_THRESHOLD = 0.8;
    private static final int THUMBNAIL_SIZE = 150; // 缩略图尺寸
    
    @Override
    public Map<String, Object> recognizeFace(MultipartFile imageFile) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 1. 提取上传图片的人脸特征
            String uploadedFeatures = extractFaceFeatures(imageFile);
            if (uploadedFeatures == null) {
                result.put("success", false);
                result.put("message", "未检测到人脸信息");
                return result;
            }
            
            // 2. 获取所有已注册的人脸信息
            List<FaceInfo> allFaceInfo = faceInfoMapper.selectAllEnabled();
            
            // 3. 进行人脸匹配
            FaceInfo matchedFace = null;
            double maxConfidence = 0.0;
            
            for (FaceInfo faceInfo : allFaceInfo) {
                double confidence = compareFaceFeatures(uploadedFeatures, faceInfo.getFaceFeatures());
                if (confidence > maxConfidence && confidence >= DEFAULT_CONFIDENCE_THRESHOLD) {
                    maxConfidence = confidence;
                    matchedFace = faceInfo;
                }
            }
            
            // 4. 返回匹配结果
            if (matchedFace != null) {
                Member member = memberMapper.selectById(matchedFace.getMemberId());
                if (member != null && member.getStatus() == 1) {
                    // 更新识别信息
                    faceInfoMapper.updateRecognitionInfo(matchedFace.getId());
                    
                    result.put("success", true);
                    result.put("message", "人脸识别成功");
                    result.put("member", member);
                    result.put("confidence", maxConfidence);
                    result.put("faceId", matchedFace.getId());
                } else {
                    result.put("success", false);
                    result.put("message", "会员状态异常");
                }
            } else {
                result.put("success", false);
                result.put("message", "未找到匹配的会员信息");
            }
            
        } catch (Exception e) {
            log.error("人脸识别失败", e);
            result.put("success", false);
            result.put("message", "人脸识别服务异常：" + e.getMessage());
        }
        
        return result;
    }
    
    @Override
    public boolean bindMemberFace(Long memberId, MultipartFile imageFile) {
        try {
            // 检查会员是否存在
            Member member = memberMapper.selectById(memberId);
            if (member == null) {
                throw new RuntimeException("会员不存在");
            }
            
            // 检查是否已绑定人脸信息
            FaceInfo existingFace = faceInfoMapper.selectByMemberId(memberId);
            if (existingFace != null) {
                throw new RuntimeException("该会员已绑定人脸信息");
            }
            
            // 提取人脸特征
            String faceFeatures = extractFaceFeatures(imageFile);
            if (faceFeatures == null) {
                throw new RuntimeException("未检测到人脸信息");
            }
            
            // 将图片转换为Base64直接存储
            byte[] imageBytes = imageFile.getBytes();
            String faceBase64 = Base64.getEncoder().encodeToString(imageBytes);
            
            // 创建人脸信息记录
            FaceInfo faceInfo = new FaceInfo();
            faceInfo.setMemberId(memberId);
            faceInfo.setFaceFeatures(faceFeatures);
            faceInfo.setFaceImagePath(faceBase64); // 直接存储Base64
            faceInfo.setConfidenceThreshold(DEFAULT_CONFIDENCE_THRESHOLD);
            faceInfo.setStatus(1);
            faceInfo.setRecognitionCount(0);
            faceInfo.setCreateTime(LocalDateTime.now());
            faceInfo.setUpdateTime(LocalDateTime.now());
            faceInfo.setDeleted(0);
            
            return faceInfoMapper.insert(faceInfo) > 0;
            
        } catch (Exception e) {
            log.error("绑定人脸信息失败", e);
            return false;
        }
    }
    
    @Override
    public boolean updateMemberFace(Long memberId, MultipartFile imageFile) {
        try {
            // 检查会员是否存在
            Member member = memberMapper.selectById(memberId);
            if (member == null) {
                throw new RuntimeException("会员不存在");
            }
            
            FaceInfo existingFace = faceInfoMapper.selectByMemberId(memberId);
            
            // 提取人脸特征
            String faceFeatures = extractFaceFeatures(imageFile);
            if (faceFeatures == null) {
                throw new RuntimeException("未检测到人脸信息");
            }
            
            // 将图片转换为Base64直接存储
            byte[] imageBytes = imageFile.getBytes();
            String faceBase64 = Base64.getEncoder().encodeToString(imageBytes);
            
            if (existingFace == null) {
                // 如果该会员还没有人脸信息，则创建新的记录
                log.info("会员{}未绑定人脸信息，将创建新的人脸记录", memberId);
                
                FaceInfo faceInfo = new FaceInfo();
                faceInfo.setMemberId(memberId);
                faceInfo.setFaceFeatures(faceFeatures);  // 存储人脸特征
                faceInfo.setFaceImagePath(faceBase64);   // 存储人脸图片base64
                faceInfo.setConfidenceThreshold(DEFAULT_CONFIDENCE_THRESHOLD);
                faceInfo.setStatus(1);
                faceInfo.setRecognitionCount(0);
                faceInfo.setCreateTime(LocalDateTime.now());
                faceInfo.setUpdateTime(LocalDateTime.now());
                faceInfo.setDeleted(0);
                
                return faceInfoMapper.insert(faceInfo) > 0;
            } else {
                // 如果已存在人脸信息，则更新
                log.info("会员{}已有人脸信息，将进行更新", memberId);
                
                // 更新人脸信息
                existingFace.setFaceFeatures(faceFeatures);  // 更新人脸特征
                existingFace.setFaceImagePath(faceBase64);   // 更新人脸图片base64
                existingFace.setUpdateTime(LocalDateTime.now());
                
                return faceInfoMapper.updateById(existingFace) > 0;
            }
            
        } catch (Exception e) {
            log.error("更新人脸信息失败", e);
            return false;
        }
    }
    
    @Override
    public boolean deleteMemberFace(Long memberId) {
        try {
            FaceInfo faceInfo = faceInfoMapper.selectByMemberId(memberId);
            if (faceInfo != null) {
                // 软删除记录
                return faceInfoMapper.deleteById(faceInfo.getId()) > 0;
            }
            return true;
        } catch (Exception e) {
            log.error("删除人脸信息失败", e);
            return false;
        }
    }
    
    @Override
    public boolean hasFaceInfo(Long memberId) {
        FaceInfo faceInfo = faceInfoMapper.selectByMemberId(memberId);
        return faceInfo != null && faceInfo.getStatus() == 1;
    }
    
    @Override
    public String extractFaceFeatures(MultipartFile imageFile) {
        try {
            // 模拟人脸特征提取
            // 实际项目中这里应该调用真实的人脸识别SDK
            
            // 简单验证图片格式
            String contentType = imageFile.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return null;
            }
            
            // 验证文件大小
            if (imageFile.getSize() > 5 * 1024 * 1024) { // 5MB
                throw new RuntimeException("图片文件过大");
            }
            
            // 模拟生成人脸特征向量（实际应该是真实的特征提取算法）
            byte[] imageBytes = imageFile.getBytes();
            String features = Base64.getEncoder().encodeToString(
                Arrays.copyOf(imageBytes, Math.min(imageBytes.length, 1024))
            );
            
            log.info("模拟提取人脸特征，特征长度: {}", features.length());
            return features;
            
        } catch (IOException e) {
            log.error("提取人脸特征失败", e);
            return null;
        }
    }
    
    @Override
    public double compareFaceFeatures(String features1, String features2) {
        try {
            // 模拟人脸特征比较
            // 实际项目中这里应该使用真实的特征比较算法
            
            if (features1 == null || features2 == null) {
                return 0.0;
            }
            
            // 简单的字符串相似度比较（仅用于演示）
            int commonLength = Math.min(features1.length(), features2.length());
            int matches = 0;
            
            for (int i = 0; i < commonLength; i++) {
                if (features1.charAt(i) == features2.charAt(i)) {
                    matches++;
                }
            }
            
            double similarity = (double) matches / commonLength;
            
            // 添加一些随机性来模拟真实的识别结果
            Random random = new Random();
            similarity += (random.nextDouble() - 0.5) * 0.2; // ±0.1的随机偏移
            similarity = Math.max(0.0, Math.min(1.0, similarity)); // 确保在0-1范围内
            
            log.debug("模拟人脸特征比较，相似度: {}", similarity);
            return similarity;
            
        } catch (Exception e) {
            log.error("比较人脸特征失败", e);
            return 0.0;
        }
    }
    
    @Override
    public String getMemberFaceBase64(Long memberId) {
        try {
            log.info("开始获取会员{}的人脸Base64数据", memberId);
            FaceInfo faceInfo = faceInfoMapper.selectByMemberId(memberId);
            log.info("查询到的人脸信息: {}", faceInfo);
            
            if (faceInfo == null || faceInfo.getFaceImagePath() == null) {
                log.warn("会员{}的人脸信息不存在", memberId);
                return null;
            }
            
            String faceFeatures = faceInfo.getFaceFeatures();


            // 如果是base64数据，直接返回
            log.info("成功获取会员{}的人脸Base64数据，大小: {} 字符", memberId, faceFeatures.length());
            return faceFeatures;

            
        } catch (Exception e) {
            log.error("获取会员{}人脸Base64失败", memberId, e);
            return null;
        }
    }
    
    @Override
    public String getMemberFaceThumbnail(Long memberId) {
        try {
            FaceInfo faceInfo = faceInfoMapper.selectByMemberId(memberId);
            if (faceInfo == null || faceInfo.getFaceImagePath() == null) {
                log.warn("会员{}的人脸信息不存在", memberId);
                return null;
            }
            
            // 获取原始Base64数据
            String originalBase64 = faceInfo.getFaceImagePath();
            
            // 生成缩略图
            String thumbnailBase64 = generateThumbnail(originalBase64);
            
            log.info("成功生成会员{}的人脸缩略图，大小: {} 字符", memberId, thumbnailBase64.length());
            return thumbnailBase64;
            
        } catch (Exception e) {
            log.error("获取会员{}人脸缩略图失败", memberId, e);
            return null;
        }
    }
    
    /**
     * 生成缩略图
     */
    private String generateThumbnail(String originalBase64) {
        try {
            // 解码Base64
            byte[] imageBytes = Base64.getDecoder().decode(originalBase64);
            
            // 创建BufferedImage
            BufferedImage originalImage = ImageIO.read(new ByteArrayInputStream(imageBytes));
            if (originalImage == null) {
                throw new RuntimeException("无法读取图片数据");
            }
            
            // 计算缩略图尺寸，保持宽高比
            int originalWidth = originalImage.getWidth();
            int originalHeight = originalImage.getHeight();
            
            int thumbnailWidth = THUMBNAIL_SIZE;
            int thumbnailHeight = THUMBNAIL_SIZE;
            
            if (originalWidth > originalHeight) {
                thumbnailHeight = (int) ((double) originalHeight / originalWidth * THUMBNAIL_SIZE);
            } else {
                thumbnailWidth = (int) ((double) originalWidth / originalHeight * THUMBNAIL_SIZE);
            }
            
            // 创建缩略图
            BufferedImage thumbnailImage = new BufferedImage(thumbnailWidth, thumbnailHeight, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = thumbnailImage.createGraphics();
            
            // 设置高质量渲染
            g2d.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2d.setRenderingHint(java.awt.RenderingHints.KEY_RENDERING, java.awt.RenderingHints.VALUE_RENDER_QUALITY);
            g2d.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            
            // 绘制缩略图
            g2d.drawImage(originalImage.getScaledInstance(thumbnailWidth, thumbnailHeight, Image.SCALE_SMOOTH), 0, 0, null);
            g2d.dispose();
            
            // 转换为Base64
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            ImageIO.write(thumbnailImage, "jpeg", outputStream);
            byte[] thumbnailBytes = outputStream.toByteArray();
            
            return Base64.getEncoder().encodeToString(thumbnailBytes);
            
        } catch (Exception e) {
            log.error("生成缩略图失败", e);
            // 如果缩略图生成失败，返回原图
            return originalBase64;
        }
    }
    
    @Override
    public boolean syncMemberFaceToAllDevices(Long memberId) {
        try {
            log.info("开始同步会员{}的人脸信息到所有设备", memberId);
            
            // 检查会员是否存在
            Member member = memberMapper.selectById(memberId);
            if (member == null) {
                log.error("会员不存在: {}", memberId);
                return false;
            }
            
            log.info("会员信息: ID={}, 姓名={}, 会员号={}", member.getId(), member.getName(), member.getMemberNumber());
            
            // 获取人脸Base64数据
            String faceBase64 = getMemberFaceBase64(memberId);
            if (faceBase64 == null || faceBase64.isEmpty()) {
                log.error("会员{}的人脸数据获取失败，无法同步到设备", memberId);
                return false;
            }
            
            log.info("成功获取会员{}的人脸数据，长度: {} 字符", memberId, faceBase64.length());
            
            // 调用设备服务同步到所有设备
            boolean syncResult = accessControlDeviceService.syncMemberToAllDevices(memberId, faceBase64);
            
            if (syncResult) {
                log.info("会员{}人脸信息同步到设备成功", memberId);
                
                // 更新会员的人脸绑定状态
                member.setFaceBindingStatus(1);
                memberMapper.updateById(member);
                log.info("已更新会员{}的人脸绑定状态", memberId);
            } else {
                log.error("会员{}人脸信息同步到设备失败", memberId);
            }
            
            return syncResult;
            
        } catch (Exception e) {
            log.error("同步会员{}人脸信息到设备异常", memberId, e);
            return false;
        }
    }
    
    @Override
    public boolean deleteMemberFaceFromAllDevices(Long memberId) {
        try {
            // 从所有设备删除会员信息
            boolean deleteResult = accessControlDeviceService.deleteMemberFromAllDevices(memberId);
            
            if (deleteResult) {
                log.info("会员{}人脸信息从设备删除成功", memberId);
            } else {
                log.error("会员{}人脸信息从设备删除失败", memberId);
            }
            
            return deleteResult;
            
        } catch (Exception e) {
            log.error("从设备删除会员{}人脸信息异常", memberId, e);
            return false;
        }
    }
} 