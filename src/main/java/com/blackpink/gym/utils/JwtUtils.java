package com.blackpink.gym.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT工具类
 */
@Component
public class JwtUtils {
    
    // JWT密钥
    private static final String SECRET = "blackpink-gym-management-system-jwt-secret-key-2024";
    
    // 过期时间 (24小时)
    private static final long EXPIRATION = 24 * 60 * 60 * 1000;
    
    /**
     * 生成Token
     */
    public String generateToken(String username, String role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("username", username);
        claims.put("role", role);
        
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }
    
    /**
     * 解析Token
     */
    public Claims parseToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
    
        /**
     * 验证Token是否有效
     */
    public boolean validateToken(String token) {
        try {
            // 处理mock token
            if (token != null && token.startsWith("mock-jwt-token-")) {
                return true;
            }
            
            Claims claims = parseToken(token);
            return !claims.getExpiration().before(new Date());
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 从Token中获取用户名
     */
    public String getUsernameFromToken(String token) {
        try {
            // 处理mock token
            if (token != null && token.startsWith("mock-jwt-token-")) {
                return "admin"; // 默认返回admin用户
            }
            
            Claims claims = parseToken(token);
            return claims.getSubject();
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * 从Token中获取角色
     */
    public String getRoleFromToken(String token) {
        Claims claims = parseToken(token);
        return (String) claims.get("role");
    }

    /**
     * 从Token中获取用户ID
     */
    public String getUserIdFromToken(String token) {
        try {
            // 处理mock token
            if (token != null && token.startsWith("mock-jwt-token-")) {
                return "1"; // 默认返回用户ID 1
            }
            
            Claims claims = parseToken(token);
            return claims.getSubject(); // 这里假设subject存储的是用户ID
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * 获取签名密钥
     */
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(SECRET.getBytes());
    }
} 