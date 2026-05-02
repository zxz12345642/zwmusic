package com.xzzixtt.zwmusic.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.alibaba.fastjson2.JSON;
import com.xzzixtt.zwmusic.entity.dao.ChatMessage;
import com.xzzixtt.zwmusic.entity.request.ChatMessageRequest;
import com.xzzixtt.zwmusic.entity.respond.ChatMessageRespond;
import com.xzzixtt.zwmusic.mapper.ChatMessageMapper;
import com.xzzixtt.zwmusic.service.MessageService;
import com.xzzixtt.zwmusic.utils.RedisUtils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.xzzixtt.zwmusic.ws.ChatWs.onlineUsers;

@Service
@Slf4j
public class MessageServiceImpl implements MessageService {
    // 全局消息Redis Key
    private static final String REDIS_CHAT_KEY = "chat:msg:global";
    // 消息保存Redis Key
    private static final String REDIS_CHAT_SAVE_KEY = "chat:msg:save";
    // Redis列表最大消息数（防止内存堆积）
    private static final int MAX_MSG_COUNT = 200;
    // 全局Key过期时间（小时）
    private static final long MSG_EXPIRE_HOUR = 12;
    // 专属Key前缀（统一管理，避免拼写错误）
    private static final String REDIS_CHAT_PREFIX = "chat:msg:";

    @Resource
    private RedisUtils redisUtils; // 注入自定义Redis工具类
    @Resource
    private ChatMessageMapper chatMessageMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveMessage(ChatMessageRequest chatMessageRequest) {
        if (chatMessageRequest == null) {
            log.error("保存消息失败：消息对象为null");
            throw new IllegalArgumentException("消息对象不能为空");
        }
        if (chatMessageRequest.getType() == null || chatMessageRequest.getType().isBlank()) {
            log.error("保存消息失败：消息类型type不能为空");
            throw new IllegalArgumentException("消息类型type为必传项");
        }
        if (chatMessageRequest.getTimeStamp() == null) {
            log.error("保存消息失败：时间戳timeStamp不能为空");
            throw new IllegalArgumentException("时间戳timeStamp为必传项");
        }
        if (chatMessageRequest.getSender() == null) {
            log.error("保存消息失败：发送者sender不能为空");
            throw new IllegalArgumentException("消息发送者sender为必传项");
        }
        if (chatMessageRequest.getContent() == null) {
            log.error("保存消息失败：消息内容content不能为空");
            throw new IllegalArgumentException("消息内容content为必传项");
        }
        // 序列化为JSON字符串
        String msgJson = JSON.toJSONString(chatMessageRequest);
        // 左推Redis List（最新消息在头部）
        redisUtils.lPush(REDIS_CHAT_KEY, msgJson);
        redisUtils.lPush(REDIS_CHAT_SAVE_KEY, msgJson);
        // 裁剪List，仅保留最新200条
        redisUtils.lTrim(REDIS_CHAT_KEY, 0, MAX_MSG_COUNT - 1);
        // 设置12小时过期时间
        redisUtils.expireKey(REDIS_CHAT_KEY, MSG_EXPIRE_HOUR, TimeUnit.HOURS);
        log.debug("消息保存成功：类型={}，时间戳={}", chatMessageRequest.getType(), chatMessageRequest.getTimeStamp());
    }

    @Override
    public List<ChatMessageRespond> getMessage() {
        List<String> redisMsgJson = redisUtils.lRange(REDIS_CHAT_KEY, 0, -1);
        if (redisMsgJson != null && !redisMsgJson.isEmpty()) {
            log.debug("从Redis查询所有消息，共{}条", redisMsgJson.size());
            return jsonListToObjList(redisMsgJson);
        }

        // Redis无数据，从数据库查询最新200条
        log.debug("Redis无消息数据，从数据库查询最新200条");
        QueryWrapper<ChatMessage> queryWrapper = new QueryWrapper<ChatMessage>()
                .orderByDesc("id")
                .last("LIMIT " + MAX_MSG_COUNT);
        List<ChatMessage> dbMsgList = chatMessageMapper.selectList(queryWrapper);

        // 回写全局Redis Key（调用无参重载方法）
        List<ChatMessageRespond> result = dbListToRedisAndObjList(dbMsgList);
        log.debug("数据库查询{}条消息，已回写Redis全局Key", dbMsgList.size());
        return result;
    }

    @Override
    public List<ChatMessageRespond> getMessageByTime(String time) {
        // 入参非空校验
        if (time == null || time.isBlank()) {
            log.error("按时间查询消息失败：时间戳time不能为空");
            throw new IllegalArgumentException("时间戳time为必传项");
        }

        try {
            // 秒级时间戳转换与单日范围计算
            long timeStamp = Long.parseLong(time);
            long dayStart = getDayStartTimestamp(timeStamp);
            long dayEnd = getDayEndTimestamp(timeStamp);
            // 生成单日专属Redis Key
            String redisDayKey = REDIS_CHAT_PREFIX + getDateStrFromTimestamp(timeStamp);

            // Redis优先查询
            List<String> redisMsgJson = redisUtils.lRange(redisDayKey, 0, -1);
            if (redisMsgJson != null && !redisMsgJson.isEmpty()) {
                log.debug("从Redis专属Key[{}]查询单日消息，共{}条", redisDayKey, redisMsgJson.size());
                return jsonListToObjList(redisMsgJson);
            }

            // Redis无数据，从数据库查询
            log.debug("Redis专属Key[{}]无数据，从数据库查询单日[{} - {}]消息", redisDayKey, dayStart, dayEnd);
            QueryWrapper<ChatMessage> queryWrapper = new QueryWrapper<ChatMessage>()
                    .ge("time", dayStart)
                    .le("time", dayEnd)
                    .eq("is_delete", 0)
                    .orderByDesc("id");
            List<ChatMessage> dbMsgList = chatMessageMapper.selectList(queryWrapper);

            // 核心修复：传入单日专属Key回写Redis
            List<ChatMessageRespond> result = dbListToRedisAndObjList(dbMsgList, redisDayKey);
            // 设置7天过期时间
            redisUtils.expireKey(redisDayKey, 7, TimeUnit.DAYS);
            log.debug("数据库查询单日消息{}条，已回写Redis专属Key[{}]并设置7天过期", dbMsgList.size(), redisDayKey);
            return result;

        } catch (NumberFormatException e) {
            log.error("按时间查询消息失败：时间戳格式非法，time={}", time, e);
            throw new IllegalArgumentException("时间戳格式非法，需为1970年至今的秒级数字字符串");
        }
    }

    @Override
    public List<ChatMessageRespond> getMessageBySender(String username) {
        // 入参非空+合法性校验
        if (username == null || username.isBlank()) {
            log.error("按发送者查询消息失败：用户名username不能为空/空白");
            throw new IllegalArgumentException("发送者用户名username为必传项，且不能为空白");
        }

        // 生成发送者专属Redis Key
        String redisSenderKey = REDIS_CHAT_PREFIX + username;
        // Redis优先查询
        List<String> redisMsgJson = redisUtils.lRange(redisSenderKey, 0, -1);
        if (redisMsgJson != null && !redisMsgJson.isEmpty()) {
            log.debug("从Redis专属Key[{}]查询发送者消息，共{}条", redisSenderKey, redisMsgJson.size());
            return jsonListToObjList(redisMsgJson);
        }

        // Redis无数据，从数据库查询
        log.debug("Redis专属Key[{}]无数据，从数据库查询发送者[{}]的所有消息", redisSenderKey, username);
        QueryWrapper<ChatMessage> queryWrapper = new QueryWrapper<ChatMessage>()
                .eq("sender", username)
                .eq("is_delete", 0)
                .orderByDesc("time");
        List<ChatMessage> dbMsgList = chatMessageMapper.selectList(queryWrapper);

        // 核心修复：传入发送者专属Key回写Redis
        List<ChatMessageRespond> result = dbListToRedisAndObjList(dbMsgList, redisSenderKey);
        // 设置1天过期时间
        redisUtils.expireKey(redisSenderKey, 1, TimeUnit.DAYS);
        log.debug("数据库查询发送者[{}]消息{}条，已回写Redis专属Key[{}]并设置1天过期",
                username, dbMsgList.size(), redisSenderKey);
        return result;
    }

    @Override
    public int getOnlinePeople() {
        return onlineUsers.size();
    }

    /**
     * 将Redis中的JSON字符串列表转为ChatMessageRespond对象列表
     */
    private List<ChatMessageRespond> jsonListToObjList(List<String> jsonList) {
        if (jsonList == null || jsonList.isEmpty()) {
            return List.of();
        }
        return jsonList.stream()
                .map(json -> JSON.parseObject(json, ChatMessageRespond.class))
                .filter(Objects::nonNull) // 过滤反序列化失败的null对象
                .collect(Collectors.toList());
    }

    /**
     * 重载核心方法：支持指定Redis Key回写（修复专属Key回写问题）
     * @param dbList 数据库查询结果
     * @param redisKey 要回写的Redis Key（全局/单日/发送者专属Key）
     * @return 转换后的响应对象列表
     */
    private List<ChatMessageRespond> dbListToRedisAndObjList(List<ChatMessage> dbList, String redisKey) {
        if (dbList == null || dbList.isEmpty()) {
            return List.of();
        }
        // 数据库对象转响应对象
        List<ChatMessageRespond> rspList = dbList.stream()
                .map(chatMessage -> {
                    ChatMessageRespond rsp = new ChatMessageRespond();
                    rsp.setTimeStamp(chatMessage.getTime());
                    rsp.setSender(chatMessage.getSender());
                    rsp.setContent(chatMessage.getMessage());
                    return rsp;
                })
                .collect(Collectors.toList());
        // 序列化为JSON，回写【指定的Redis Key】（核心修复：移除硬编码）
        rspList.forEach(rsp -> {
            String json = JSON.toJSONString(rsp);
            redisUtils.lPush(redisKey, json);
        });
        // 裁剪指定Key的列表，保持最大条数
        redisUtils.lTrim(redisKey, 0, MAX_MSG_COUNT - 1);
        log.debug("成功向Redis Key[{}]回写{}条消息，已裁剪至最大{}条", redisKey, rspList.size(), MAX_MSG_COUNT);
        return rspList;
    }

    /**
     * 原无参方法：保留，仅用于全局Key chat:msg:global的回写（兼容getMessage()）
     */
    private List<ChatMessageRespond> dbListToRedisAndObjList(List<ChatMessage> dbList) {
        List<ChatMessageRespond> result = dbListToRedisAndObjList(dbList, REDIS_CHAT_KEY);
        // 全局Key单独设置12小时过期时间
        redisUtils.expireKey(REDIS_CHAT_KEY, MSG_EXPIRE_HOUR, TimeUnit.HOURS);
        return result;
    }

    /**
     * 从秒级时间戳获取【当日00:00:00】的秒级时间戳
     */
    private long getDayStartTimestamp(long secondTimestamp) {
        long millis = secondTimestamp * 1000;
        millis = millis - (millis + TimeZone.getDefault().getRawOffset()) % (24 * 60 * 60 * 1000);
        return millis / 1000;
    }

    /**
     * 从秒级时间戳获取【当日23:59:59】的秒级时间戳
     */
    private long getDayEndTimestamp(long secondTimestamp) {
        return getDayStartTimestamp(secondTimestamp) + 24 * 60 * 60 - 1;
    }

    /**
     * 从秒级时间戳提取【yyyyMMdd】格式的日期字符串（用于单日专属Key）
     */
    private String getDateStrFromTimestamp(long secondTimestamp) {
        Date date = new Date(secondTimestamp * 1000);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        sdf.setTimeZone(TimeZone.getDefault());
        return sdf.format(date);
    }
}