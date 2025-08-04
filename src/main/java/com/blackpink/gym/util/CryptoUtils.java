package com.blackpink.gym.util;

import lombok.extern.slf4j.Slf4j;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * AES加密工具类
 * 按照设备协议规范实现：AES-CBC-PKCS7，128bit数据块
 */
@Slf4j
public class CryptoUtils {
    
    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/CBC/PKCS5Padding"; // Java中PKCS5Padding等同于PKCS7Padding
    private static final int KEY_LENGTH = 24; // 24字节platformKey
    private static final int IV_LENGTH = 16;  // 16字节platformIV
    
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    
    /**
     * 生成24字节的platformKey（对称密钥）
     * 使用安全随机数生成器，确保密钥的安全性
     */
    public static String generatePlatformKey() {
        byte[] keyBytes = new byte[KEY_LENGTH];
        SECURE_RANDOM.nextBytes(keyBytes);
        // 转换为可打印的十六进制字符串，确保24字节长度
        StringBuilder sb = new StringBuilder();
        for(int i = 0; i < KEY_LENGTH; i++) {
            sb.append(String.format("%02x", keyBytes[i] & 0xff));
        }
        return sb.substring(0, KEY_LENGTH); // 确保严格24字节
    }
    
    /**
     * 生成16字节的platformIV（初始化向量）
     * 用于AES-CBC模式的偏移量
     */
    public static String generatePlatformIV() {
        byte[] ivBytes = new byte[IV_LENGTH];
        SECURE_RANDOM.nextBytes(ivBytes);
        // 转换为可打印的十六进制字符串，确保16字节长度
        StringBuilder sb = new StringBuilder();
        for(int i = 0; i < IV_LENGTH; i++) {
            sb.append(String.format("%02x", ivBytes[i] & 0xff));
        }
        return sb.substring(0, IV_LENGTH); // 确保严格16字节
    }
    
    /**
     * 根据协议规范加密密码
     * 公式：result = Base64(UTF-8(AES_CBC(platformKey,platformIV, 密码)))
     * 
     * @param platformKey 24字节对称密钥
     * @param platformIV 16字节初始化向量
     * @param password 需要加密的密码
     * @return Base64编码的加密结果
     */
    public static String encryptPassword(String platformKey, String platformIV, String password) {
        try {
            // 确保密钥和IV长度正确
            if (platformKey.length() != KEY_LENGTH) {
                throw new IllegalArgumentException("platformKey必须是24字节长度");
            }
            if (platformIV.length() != IV_LENGTH) {
                throw new IllegalArgumentException("platformIV必须是16字节长度");
            }
            
            // 创建密钥规范
            SecretKeySpec keySpec = new SecretKeySpec(platformKey.getBytes(StandardCharsets.UTF_8), ALGORITHM);
            IvParameterSpec ivSpec = new IvParameterSpec(platformIV.getBytes(StandardCharsets.UTF_8));
            
            // 初始化加密器
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec);
            
            // 加密密码
            byte[] encryptedBytes = cipher.doFinal(password.getBytes(StandardCharsets.UTF_8));
            
            // Base64编码返回
            return Base64.getEncoder().encodeToString(encryptedBytes);
            
        } catch (Exception e) {
            log.error("密码加密失败: {}", e.getMessage(), e);
            throw new RuntimeException("密码加密失败", e);
        }
    }
    
    /**
     * 解密密码（用于验证或调试）
     * 
     * @param platformKey 24字节对称密钥
     * @param platformIV 16字节初始化向量
     * @param encryptedPassword Base64编码的加密密码
     * @return 解密后的明文密码
     */
    public static String decryptPassword(String platformKey, String platformIV, String encryptedPassword) {
        try {
            // 确保密钥和IV长度正确
            if (platformKey.length() != KEY_LENGTH) {
                throw new IllegalArgumentException("platformKey必须是24字节长度");
            }
            if (platformIV.length() != IV_LENGTH) {
                throw new IllegalArgumentException("platformIV必须是16字节长度");
            }
            
            // 创建密钥规范
            SecretKeySpec keySpec = new SecretKeySpec(platformKey.getBytes(StandardCharsets.UTF_8), ALGORITHM);
            IvParameterSpec ivSpec = new IvParameterSpec(platformIV.getBytes(StandardCharsets.UTF_8));
            
            // 初始化解密器
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);
            
            // Base64解码并解密
            byte[] encryptedBytes = Base64.getDecoder().decode(encryptedPassword);
            byte[] decryptedBytes = cipher.doFinal(encryptedBytes);
            
            return new String(decryptedBytes, StandardCharsets.UTF_8);
            
        } catch (Exception e) {
            log.error("密码解密失败: {}", e.getMessage(), e);
            throw new RuntimeException("密码解密失败", e);
        }
    }
    
    /**
     * 验证platformKey是否符合规范
     * @param platformKey 待验证的密钥
     * @return true如果符合规范
     */
    public static boolean isValidPlatformKey(String platformKey) {
        return platformKey != null && platformKey.length() == KEY_LENGTH;
    }
    
    /**
     * 验证platformIV是否符合规范
     * @param platformIV 待验证的初始化向量
     * @return true如果符合规范
     */
    public static boolean isValidPlatformIV(String platformIV) {
        return platformIV != null && platformIV.length() == IV_LENGTH;
    }
}