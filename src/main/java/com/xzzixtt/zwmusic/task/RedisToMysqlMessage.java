package com.xzzixtt.zwmusic.task;

import com.alibaba.fastjson2.JSON;
import com.xzzixtt.zwmusic.mapper.ChatMessageMapper;
import com.xzzixtt.zwmusic.entity.dao.ChatMessage;
import com.xzzixtt.zwmusic.utils.RedisUtils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Redis消息同步到MySQL的任务类
 * 1. @Component 标记为Spring组件，让容器托管
 * 2. @Scheduled 实现定时执行（可选，根据业务需求）
 */
@Slf4j
@Component
public class RedisToMysqlMessage {
    @Resource
    private ChatMessageMapper chatMessageMapper;
    @Resource
    private RedisUtils redisUtils;
    private static final String REDIS_CHAT_SAVE_KEY = "chat:msg:save";
    @Scheduled(fixedRate = 5000)
    @Transactional(rollbackFor = Exception.class)
    public void syncMessageToMysql() {
        List<ChatMessage> messageList = this.getChatMessageFromRedis();
        if (messageList != null && !messageList.isEmpty()) {
            log.debug("同步的数据{}",messageList);
            chatMessageMapper.batchInsert(messageList);
            this.deleteRedisSyncedMessage(messageList);
        }
    }

    // 示例2：普通自定义方法（供其他组件调用，如接口、服务类）
    public void manualSync(List<ChatMessage> messageList) {
        if (messageList != null && !messageList.isEmpty()) {
            chatMessageMapper.batchInsert(messageList);
        }
    }

    private List<ChatMessage> getChatMessageFromRedis() {
        List<String> jsonStrList  = redisUtils.lRange(REDIS_CHAT_SAVE_KEY, 0, -1);
        try {
            return jsonStrList.stream()
                    .map(jsonStr -> JSON.parseObject(jsonStr, ChatMessage.class))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Redis JSON字符串转ChatMessage失败，原因：{}", e.getMessage());
            return Collections.emptyList();
        }
    }
    private void deleteRedisSyncedMessage(List<ChatMessage> messageList) {
        redisUtils.deleteKey(REDIS_CHAT_SAVE_KEY);
    }
}