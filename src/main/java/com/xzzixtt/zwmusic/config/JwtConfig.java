package com.xzzixtt.zwmusic.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * JWT配置类：读取application.yml中的jwt配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "jwt") // 匹配配置文件中的jwt前缀
public class JwtConfig {
    /**
     * 签名密钥
     */
    private String secret;
    /**
     * 令牌过期时间（毫秒）
     */
    private Long expire;
    /**
     * 请求头存储键名
     */
    private String header;
}