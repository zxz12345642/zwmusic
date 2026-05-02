package com.xzzixtt.zwmusic.utils;

import com.xzzixtt.zwmusic.config.JwtConfig;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.Map;

/**
 * JWT工具类（适配 JJWT 0.12.5，无弃用方法）
 */
@Slf4j
@Component
public class JwtUtil {
    @Resource
    private JwtConfig jwtConfig;

    /**
     * 获取签名密钥（HS256）
     */
    private Key getSignKey() {
        byte[] keyBytes = jwtConfig.getSecret().getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * 生成JWT（带扩展 claims）
     */
    public String generateToken(Integer userId, Map<String, Object> claims) {
        Date now = new Date();
        Date expireDate = new Date(now.getTime() + jwtConfig.getExpire());

        JwtBuilder builder = Jwts.builder()
                .subject(userId.toString())
                .issuedAt(now)
                .expiration(expireDate)
                .signWith(getSignKey()); // 0.12.x 推荐：自动识别算法

        if (claims != null && !claims.isEmpty()) {
            builder.claims(claims); // 0.12.x 推荐用 .claims() 替代 .setClaims()
        }

        return builder.compact();
    }

    /**
     * 简化版生成Token（仅 userId）
     */
    public String generateToken(Integer userId) {
        return generateToken(userId, null);
    }

    /**
     * 解析Token，获取Claims（0.12.x 标准写法）
     */
    public Claims parseToken(String token) {
        try {
            return Jwts.parser()
                    .setSigningKey(getSignKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (ExpiredJwtException e) {
            log.error("JWT已过期: {}", token.substring(0, Math.min(token.length(), 20)) + "...");
            throw e;
        } catch (MalformedJwtException e) {
            log.error("JWT格式错误");
            throw e;
        } catch (SignatureException e) {
            log.error("JWT签名验证失败（被篡改/密钥不匹配）");
            throw e;
        } catch (UnsupportedJwtException e) {
            log.error("不支持的JWT算法/格式");
            throw e;
        } catch (IllegalArgumentException e) {
            log.error("JWT为空或非法");
            throw e;
        } catch (Exception e) {
            log.error("JWT解析失败", e);
            throw new RuntimeException("无效的JWT", e);
        }
    }

    /**
     * 从Token获取userId
     */
    public Integer getUserIdFromToken(String token) {
        Claims claims = parseToken(token);
        return Integer.parseInt(claims.getSubject());
    }

    /**
     * 校验Token是否有效（未过期+签名合法）
     */
    public boolean isTokenValid(String token) {
        try {
            Claims claims = parseToken(token);
            return claims.getExpiration().after(new Date());
        } catch (Exception e) {
            log.debug("JWT校验失败: {}", e.getMessage());
            return false;
        }
    }
}