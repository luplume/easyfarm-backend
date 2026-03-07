package com.easyfarm.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT工具类
 * 用于生成、解析和验证JWT token
 */
@Component
public class JwtUtils {

    /**
     * 密钥
     */
    @Value("${spring.jwt.secret}")
    private String secretKey;

    /**
     * token过期时间（毫秒）
     */
    @Value("${spring.jwt.expiration}")
    private long expirationTime;

    /**
     * 刷新token过期时间（毫秒）
     */
    @Value("${spring.jwt.refresh.expiration:86400000}")
    private long refreshExpirationTime;

    /**
     * 签发者
     */
    @Value("${spring.jwt.issuer}")
    private String issuer;

    /**
     * Header名称
     */
    @Value("${spring.jwt.header.name}")
    private String headerName;

    /**
     * Header前缀
     */
    @Value("${spring.jwt.header.prefix}")
    private String headerPrefix;

    /**
     * 生成JWT token
     * @param subject 用户标识
     * @param claims 自定义声明
     * @return token字符串
     */
    public String generateToken(String subject, Map<String, Object> claims) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + expirationTime);
        
        Key key = getSigningKey();
        
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(now)
                .setExpiration(expiration)
                .setIssuer(issuer)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * 生成刷新token
     * @param subject 用户标识
     * @param claims 自定义声明
     * @return token字符串
     */
    public String generateRefreshToken(String subject, Map<String, Object> claims) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + refreshExpirationTime);
        
        Key key = getSigningKey();

        Map<String, Object> refreshClaims = new HashMap<>();
        if (claims != null) {
            // 只保留必要的用户标识信息
            if (claims.containsKey("userId")) {
                refreshClaims.put("userId", claims.get("userId"));
            }
            if (claims.containsKey("username")) {
                refreshClaims.put("username", claims.get("username"));
            }
        }
        // 添加刷新令牌标识
        refreshClaims.put("type", "refresh");

        return Jwts.builder()
                .setClaims(refreshClaims)
                .setSubject(subject)
                .setIssuedAt(now)
                .setExpiration(expiration)
                .setIssuer(issuer)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * 生成JWT token（无自定义声明）
     * @param subject 用户标识
     * @return token字符串
     */
    public String generateToken(String subject) {
        return generateToken(subject, null);
    }

    /**
     * 解析JWT token
     * @param token token字符串
     * @return Claims对象
     */
    public Claims parseToken(String token) {
        Key key = getSigningKey();
        
        return Jwts.parser()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * 从token中获取subject
     * @param token token字符串
     * @return subject
     */
    public String getSubjectFromToken(String token) {
        return parseToken(token).getSubject();
    }

    /**
     * 从token中获取自定义声明
     * @param token token字符串
     * @param claimName 声明名称
     * @return 声明值
     */
    public Object getClaimFromToken(String token, String claimName) {
        return parseToken(token).get(claimName);
    }

    /**
     * 验证token是否过期
     * @param token token字符串
     * @return 是否过期
     */
    public boolean isTokenExpired(String token) {
        return parseToken(token).getExpiration().before(new Date());
    }

    /**
     * 验证token是否有效
     * @param token token字符串
     * @return 是否有效
     */
    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return !isTokenExpired(token);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 获取签名密钥
     * @return Key对象
     */
    private Key getSigningKey() {
        byte[] keyBytes = secretKey.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * 从Bearer token中提取token
     * @param bearerToken Bearer token 或纯 token
     * @return token字符串
     */
    public String extractTokenFromBearer(String bearerToken) {
        if (bearerToken == null || bearerToken.isEmpty()) {
            return null;
        }
        if (bearerToken.startsWith(headerPrefix)) {
            String token = bearerToken.substring(headerPrefix.length());
            return token.trim();
        }
        return bearerToken.trim();
    }
}
