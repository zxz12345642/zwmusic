package com.xzzixtt.zwmusic.ws;

import com.alibaba.fastjson2.JSON;
import com.xzzixtt.zwmusic.entity.request.ChatMessageRequest;
import com.xzzixtt.zwmusic.service.MessageService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class ChatWs extends TextWebSocketHandler {
    @Resource
    private MessageService messageService;
    @Resource
    WsCommonUtils wsCommonUtils;
    public static final Map<String, WebSocketSession> onlineUsers = new ConcurrentHashMap<>();
    private static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();
    private static final String WS_PATH_TEMPLATE = "/chatws/{username}";
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String actualPath = session.getUri().getPath();
        log.info("连接中 | 实际WS路径：{}", actualPath);
        String username = PATH_MATCHER.extractUriTemplateVariables(WS_PATH_TEMPLATE, actualPath).get("username");
        if (username == null || username.isBlank()) {
            session.close();
            log.warn("连接失败 | 路径未传入有效用户名，会话已关闭");
            return;
        }
        if (onlineUsers.containsKey(username)) {
            WebSocketSession oldSession = onlineUsers.get(username);
            oldSession.close();
            onlineUsers.remove(username);
            log.info("重复登录 | 用户{}异地登录，旧会话已关闭", username);
        }
        onlineUsers.put(username, session);
        session.getAttributes().put("username", username);
        // 6. 连接成功日志（含关键信息，便于排查）
        log.info("连接成功 | 用户名：{}，会话ID：{}，实际路径：{}，当前在线人数：{}，在线用户：{}",
                username, session.getId(), actualPath, onlineUsers.size(), onlineUsers.keySet());
    }
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage textMessage) {
        String messageStr = textMessage.getPayload();
        log.debug("消息接收 | 会话ID：{}，原始JSON：{}", session.getId(), messageStr);
        try {
            // 解析前端JSON为自定义Message实体
            ChatMessageRequest chatMessageRequest = JSON.parseObject(messageStr, ChatMessageRequest.class);
            log.debug("{}",chatMessageRequest);
            String sendUser = WsCommonUtils.getUsernameBySession(session);
            if (chatMessageRequest.getType() == null || chatMessageRequest.getTimeStamp() == null || chatMessageRequest.getSender() == null||chatMessageRequest.getContent()==null) {
                log.warn("消息过滤 | 发送用户：{}，消息缺少核心字段，已驳回", sendUser);
                return;
            }

            log.debug("消息解析 | 发送用户：{}，消息类型：{}，时间戳：{}，消息内容：{}",
                    sendUser, chatMessageRequest.getType(), chatMessageRequest.getTimeStamp(), chatMessageRequest.getContent());

            // 仅处理"add"类型聊天消息
            switch (chatMessageRequest.getType()) {
                case "add" -> {
                    messageService.saveMessage(chatMessageRequest);
                    wsCommonUtils.chatBroadcast(chatMessageRequest);
                    log.debug("消息处理完成 | 发送用户：{}，消息已存入Redis并全员广播", sendUser);
                }
                case "delete" -> log.debug("删除消息 | 发送用户：{}，该操作仅记录不广播", sendUser);
                default ->
                        log.warn("消息过滤 | 发送用户：{}，无效消息类型：{}，仅支持add类型", sendUser, chatMessageRequest.getType());
            }
        } catch (Exception e) {
            log.error("消息处理异常 | 会话ID：{}，原始消息：{}，异常原因：{}",
                    session.getId(), messageStr, e.getMessage(), e);
        }
    }
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String username = WsCommonUtils.getUsernameBySession(session);
        // 移除在线用户（仅当用户存在时）
        if (username != null && onlineUsers.containsKey(username)) {
            onlineUsers.remove(username);
            log.info("连接关闭 | 用户名：{}，会话ID：{}，关闭原因：{}，当前在线人数：{}",
                    username, session.getId(), status.getReason(),
                    onlineUsers.size());
        }
    }
    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        log.error("连接异常 | 会话ID：{}，异常原因：{}", session.getId(), exception.getMessage(), exception);
        // 异常时强制移除在线用户，避免内存泄漏
        String username = WsCommonUtils.getUsernameBySession(session);
        if (username != null && onlineUsers.containsKey(username)) {
            onlineUsers.remove(username);
            log.info("异常处理 | 用户名：{}因连接异常被移除，当前在线人数：{}", username, onlineUsers.size());
        }
        // 关闭异常会话
        if (session.isOpen()) {
            session.close();
        }
    }
}