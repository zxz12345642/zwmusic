package com.xzzixtt.zwmusic.utils;

import jakarta.annotation.Resource;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * Redis 通用工具类：封装常用操作（已补充缺失方法）
 */
@Component
public class RedisUtils {
    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    // ==================== 新增：键存在判断（核心缺失方法） ====================
    /**
     * 判断Redis Key是否存在
     * @param key 键名
     * @return true-存在，false-不存在
     */
    public boolean exists(String key) {
        return Boolean.TRUE.equals(stringRedisTemplate.hasKey(key));
    }

    // ==================== 新增：简化版set（业务代码直接调用，无需处理Optional） ====================
    /**
     * 存储String类型，带过期时间（适配业务回写Redis场景）
     * @param key 键名
     * @param value 字符串值
     * @param expire 过期时间
     * @param unit 时间单位
     */
    public void set(String key, String value, long expire, TimeUnit unit) {
        setString(key, value, expire, unit);
    }

    // ==================== 新增：简化版get（业务代码直接调用，自动处理null） ====================
    /**
     * 获取String类型值（适配业务读取Redis场景，null返回空字符串）
     * @param key 键名
     * @return 字符串值，null则返回""
     */
    public String get(String key) {
        return getString(key).orElse("");
    }

    // ==================== 原有 String 操作 ====================
    public void setString(String key, String value) {
        stringRedisTemplate.opsForValue().set(key, value);
    }

    public void setString(String key, String value, long expire, TimeUnit unit) {
        stringRedisTemplate.opsForValue().set(key, value, expire, unit);
    }

    public Optional<String> getString(String key) {
        return Optional.of(stringRedisTemplate.opsForValue().get(key));
    }

    public void deleteKey(String key) {
        stringRedisTemplate.delete(key);
    }

    // ==================== 原有 List 操作 ====================
    public void lPush(String key, String value) {
        stringRedisTemplate.opsForList().leftPush(key, value);
    }

    public void lTrim(String key, long start, long end) {
        stringRedisTemplate.opsForList().trim(key, start, end);
    }

    public List<String> lRange(String key, long start, long end) {
        return stringRedisTemplate.opsForList().range(key, start, end);
    }

    // ==================== 原有 Hash 操作 ====================
    public void hPutAll(String key, Map<String, Object> map) {
        redisTemplate.opsForHash().putAll(key, map);
    }

    public void hPut(String key, String hashKey, Object value) {
        redisTemplate.opsForHash().put(key, hashKey, value);
    }

    public Map<Object, Object> hGetAll(String key) {
        return redisTemplate.opsForHash().entries(key);
    }

    public Optional<Object> hGet(String key, String hashKey) {
        return Optional.of(redisTemplate.opsForHash().get(key, hashKey));
    }

    // ==================== 原有 过期时间操作 ====================
    public void expireKey(String key, long expire, TimeUnit unit) {
        stringRedisTemplate.expire(key, expire, unit);
    }
}