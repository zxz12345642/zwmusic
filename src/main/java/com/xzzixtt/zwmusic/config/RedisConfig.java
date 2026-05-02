package com.xzzixtt.zwmusic.config;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Redis 配置类（适配 Spring Boot 3.x+，无废弃 API、无序列化乱码）
 * 解决：setObjectMapper 弃用 + expire(Duration) 方法解析错误
 */
@Configuration
public class RedisConfig {

    /**
     * 自定义 RedisTemplate<String, Object>：JSON 序列化（明文存储，方便调试）
     * 核心改进：通过构造器传入 ObjectMapper，替代废弃的 setObjectMapper 方法
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);

        // 1. 初始化 ObjectMapper（保留原有的序列化规则，兼容对象类型还原）
        ObjectMapper om = new ObjectMapper();
        // 开启所有字段的可见性，保证私有字段能被序列化/反序列化
        om.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
        // 开启类型信息存储，反序列化时能还原为原始实体类（而非LinkedHashMap）
        om.activateDefaultTyping(
                LaissezFaireSubTypeValidator.instance,
                ObjectMapper.DefaultTyping.NON_FINAL
        );

        // 2. 初始化 Jackson2JsonRedisSerializer（构造器传入 ObjectMapper，解决弃用问题）
        Jackson2JsonRedisSerializer<Object> jacksonSerializer = new Jackson2JsonRedisSerializer<>(om, Object.class);

        // 3. 配置序列化器（键/哈希键用 String，值/哈希值用 JSON）
        StringRedisSerializer stringSerializer = new StringRedisSerializer();
        template.setKeySerializer(stringSerializer);        // 主键序列化
        template.setValueSerializer(jacksonSerializer);     // 值序列化
        template.setHashKeySerializer(stringSerializer);    // 哈希键序列化
        template.setHashValueSerializer(jacksonSerializer); // 哈希值序列化

        // 4. 初始化模板（必须调用，否则序列化配置不生效）
        template.afterPropertiesSet();
        return template;
    }

    /**
     * 字符串专用 StringRedisTemplate（Spring 原生封装，String 序列化，无需额外配置）
     * 适用于纯字符串操作（如 List/Set 存储字符串），比 RedisTemplate 更轻便
     */
    @Bean
    public StringRedisTemplate stringRedisTemplate(RedisConnectionFactory factory) {
        StringRedisTemplate template = new StringRedisTemplate();
        template.setConnectionFactory(factory);
        // StringRedisTemplate 默认就是 String 序列化，无需重复配置
        template.afterPropertiesSet();
        return template;
    }
}