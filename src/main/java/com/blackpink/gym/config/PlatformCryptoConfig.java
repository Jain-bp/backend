package com.blackpink.gym.config;

import com.blackpink.gym.util.CryptoUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;

/**
 * 平台加密配置
 * 管理platformKey和platformIV，确保系统中使用一致的加密密钥
 */
@Slf4j
@Data
@Configuration
@ConfigurationProperties(prefix = "blackpink.platform.crypto")
public class PlatformCryptoConfig {
    
    /**
     * 24字节对称密钥，用于AES加密
     * 如果配置文件中未指定，将自动生成安全随机密钥
     */
    private String platformKey;
    
    /**
     * 16字节初始化向量，用于AES-CBC模式
     * 如果配置文件中未指定，将自动生成安全随机IV
     */
    private String platformIV;
    
    /**
     * 平台显示名称
     */
    private String platformName = "BlackPink健身房管理平台";
    
    /**
     * 是否启用加密功能
     */
    private boolean enabled = true;
    
    /**
     * 初始化配置，确保密钥符合规范
     */
    @PostConstruct
    public void init() {
        // 验证或生成platformKey
        if (platformKey == null || platformKey.trim().isEmpty() || !CryptoUtils.isValidPlatformKey(platformKey)) {
            if (platformKey != null && !platformKey.trim().isEmpty()) {
                log.warn("配置的platformKey不符合规范(必须24字节)，将生成新的安全密钥");
            }
            platformKey = CryptoUtils.generatePlatformKey();
            log.info("已生成新的platformKey: {}****", platformKey.substring(0, 8)); // 只显示前8位保证安全
        } else {
            log.info("使用配置的platformKey: {}****", platformKey.substring(0, 8));
        }
        
        // 验证或生成platformIV
        if (platformIV == null || platformIV.trim().isEmpty() || !CryptoUtils.isValidPlatformIV(platformIV)) {
            if (platformIV != null && !platformIV.trim().isEmpty()) {
                log.warn("配置的platformIV不符合规范(必须16字节)，将生成新的安全IV");
            }
            platformIV = CryptoUtils.generatePlatformIV();
            log.info("已生成新的platformIV: {}****", platformIV.substring(0, 8)); // 只显示前8位保证安全
        } else {
            log.info("使用配置的platformIV: {}****", platformIV.substring(0, 8));
        }
        
        log.info("平台加密配置初始化完成: enabled={}, platformName={}", enabled, platformName);
        
        // 安全提醒
        if (enabled) {
            log.warn("!!! 安全提醒 !!!");
            log.warn("platformKey和platformIV是系统安全的关键，请确保：");
            log.warn("1. 不要在日志中完整打印这些值");
            log.warn("2. 在生产环境中通过配置文件或环境变量设置固定值");
            log.warn("3. 定期更换密钥以提高安全性");
            log.warn("4. 确保配置文件的访问权限受到保护");
        }
    }
    
    /**
     * 加密密码
     * @param password 明文密码
     * @return 加密后的Base64字符串
     */
    public String encryptPassword(String password) {
        if (!enabled) {
            log.warn("加密功能未启用，直接返回明文密码");
            return password;
        }
        return CryptoUtils.encryptPassword(platformKey, platformIV, password);
    }
    
    /**
     * 解密密码
     * @param encryptedPassword 加密的密码
     * @return 明文密码
     */
    public String decryptPassword(String encryptedPassword) {
        if (!enabled) {
            log.warn("加密功能未启用，直接返回输入值");
            return encryptedPassword;
        }
        return CryptoUtils.decryptPassword(platformKey, platformIV, encryptedPassword);
    }
    
    /**
     * 获取安全的密钥显示（用于日志等，不暴露完整密钥）
     */
    public String getSafePlatformKeyDisplay() {
        if (platformKey == null || platformKey.length() < 8) {
            return "****";
        }
        return platformKey.substring(0, 4) + "****" + platformKey.substring(platformKey.length() - 4);
    }
    
    /**
     * 获取安全的IV显示（用于日志等，不暴露完整IV）
     */
    public String getSafePlatformIVDisplay() {
        if (platformIV == null || platformIV.length() < 8) {
            return "****";
        }
        return platformIV.substring(0, 4) + "****" + platformIV.substring(platformIV.length() - 4);
    }
}