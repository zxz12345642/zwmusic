package com.xzzixtt.zwmusic.ws;

import com.alibaba.fastjson2.JSON;
import com.xzzixtt.zwmusic.entity.dao.Music;
import com.xzzixtt.zwmusic.entity.request.ChatMessageRequest;
import com.xzzixtt.zwmusic.entity.request.MusicMessageRequest;
import com.xzzixtt.zwmusic.service.MusicService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Slf4j
@Component
public class MusicWs extends TextWebSocketHandler {
    @Resource
    MusicService musicService;
    @Resource
    WsCommonUtils wsCommonUtils;
    public static final Map<String, WebSocketSession> onlineUsersMusic = new ConcurrentHashMap<>();
    public static final List<Music> musicList = new CopyOnWriteArrayList<>();
    public static volatile Music currentMusic = new Music();
    public static volatile float currentTime=0;
    public static volatile boolean isPlaying = false;
    private static volatile long playStartTimeMillis = 0;
    private static volatile float playStartPosition = 0;

    public static float getCurrentTime() {
        if (!isPlaying) return currentTime;
        long elapsed = System.currentTimeMillis() - playStartTimeMillis;
        return playStartPosition + elapsed / 1000.0f;
    }

    private static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();
    private static final String WS_PATH_TEMPLATE = "/musicws/{username}";

    // ====================== 连接建立：新用户同步全部数据 ======================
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
        if (onlineUsersMusic.containsKey(username)) {
            WebSocketSession oldSession = onlineUsersMusic.get(username);
            oldSession.close();
            onlineUsersMusic.remove(username);
            log.info("重复登录 | 用户{}异地登录，旧会话已关闭", username);
        }
        onlineUsersMusic.put(username, session);
        session.getAttributes().put("username", username);
        log.info("连接成功 | 用户名：{}，会话ID：{}，实际路径：{}，当前在线人数：{}，在线用户：{}",
                username, session.getId(), actualPath, onlineUsersMusic.size(), onlineUsersMusic.keySet());

        // ====================== 新增：新用户进来 → 发送完整歌单 + 当前歌曲 + 进度 ======================
        try {
            wsCommonUtils.syncFullPlaylistToNewUser(session);
        } catch (Exception e) {
            log.error("新用户同步歌单失败", e);
        }
    }

    // ====================== 你原来的消息逻辑 100% 完全保留 ======================
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage textMessage) {
        String messageStr = textMessage.getPayload();
        log.debug("消息接收 | 会话ID：{}，原始JSON：{}", session.getId(), messageStr);
        try {
            MusicMessageRequest musicMessageRequest = JSON.parseObject(messageStr, MusicMessageRequest.class);
            String sendUser = WsCommonUtils.getUsernameBySessionMusic(session);
            if (musicMessageRequest.getType() == null || musicMessageRequest.getTimeStamp() == null || musicMessageRequest.getSender() == null) {
                log.warn("消息过滤 | 发送用户：{}，消息缺少核心字段，已驳回", sendUser);
                return;
            }

            log.debug("消息解析 | 发送用户：{}，消息类型：{}，时间戳：{}，消息内容：{}",
                    sendUser, musicMessageRequest.getType(), musicMessageRequest.getTimeStamp(), musicMessageRequest.getMusic());

            switch (musicMessageRequest.getType()) {
                case "add" -> {
                    wsCommonUtils.musicBroadcast(musicMessageRequest,musicService.addMusicToList(musicMessageRequest.getMusic()));
                    log.debug("消息处理完成 | 发送用户：{}", sendUser);
                }
                case "delete" -> {
                    if (musicMessageRequest.getIndex()==null){
                        log.warn("缺少索引,无法删除");
                        return;
                    }
                    int index = musicMessageRequest.getIndex();
                    boolean deleted = musicService.deleteMusicFromList(index);
                    if (!deleted) {
                        log.warn("删除失败 | 索引：{}，列表大小：{}", index, musicList.size());
                        return;
                    }
                    // 被删除的歌是否是正在播放的歌（通过songid比较）
                    if (musicMessageRequest.getMusic() != null
                            && currentMusic.getSongid() != null
                            && currentMusic.getSongid().equals(musicMessageRequest.getMusic().getSongid())) {
                        if (musicList.isEmpty()) {
                            isPlaying = false;
                            currentMusic = new Music();
                            currentTime = 0;
                        } else {
                            currentMusic = musicList.get(0);
                            playStartPosition = 0;
                            playStartTimeMillis = System.currentTimeMillis();
                            currentTime = 0;
                            isPlaying = true;
                        }
                    }
                    wsCommonUtils.musicBroadcast(musicMessageRequest, true);
                }
                case "play" -> {
                    if (musicMessageRequest.getMusic() != null) {
                        currentMusic = musicMessageRequest.getMusic();
                        if (currentMusic.getSongid() != null) {
                            for (int i = 0; i < musicList.size(); i++) {
                                if (currentMusic.getSongid().equals(musicList.get(i).getSongid())) {
                                    musicList.add(0, musicList.remove(i));
                                    break;
                                }
                            }
                        }
                    }
                    playStartPosition = musicMessageRequest.getTime() != null ? musicMessageRequest.getTime() : currentTime;
                    playStartTimeMillis = System.currentTimeMillis();
                    isPlaying = true;
                    wsCommonUtils.musicBroadcast(musicMessageRequest, true);
                }
                case "pause" -> {
                    currentTime = getCurrentTime();
                    isPlaying = false;
                    if (musicMessageRequest.getTime() != null) {
                        currentTime = musicMessageRequest.getTime();
                    }
                    if (musicMessageRequest.getMusic() != null) {
                        currentMusic = musicMessageRequest.getMusic();
                    }
                    wsCommonUtils.musicBroadcast(musicMessageRequest, true);
                }
                case "jump" -> {
                    if (musicMessageRequest.getTime() != null) {
                        playStartPosition = musicMessageRequest.getTime();
                        playStartTimeMillis = System.currentTimeMillis();
                        currentTime = musicMessageRequest.getTime();
                    }
                    wsCommonUtils.musicBroadcast(musicMessageRequest, true);
                }
                case "top" -> {
                    if (musicMessageRequest.getIndex() == null) {
                        log.warn("缺少索引,无法置顶");
                        return;
                    }
                    wsCommonUtils.musicBroadcast(musicMessageRequest, musicService.topMusic(musicMessageRequest.getIndex()));
                }
                case "next" -> {
                    currentTime = 0;
                    boolean ok = musicService.nextMusic();
                    if (ok) {
                        playStartPosition = 0;
                        playStartTimeMillis = System.currentTimeMillis();
                        isPlaying = true;
                        musicMessageRequest.setMusic(currentMusic);
                    } else {
                        isPlaying = false;
                        currentMusic = new Music();
                        musicMessageRequest.setMusic(null);
                    }
                    wsCommonUtils.musicBroadcast(musicMessageRequest, true);
                }
                default ->
                        log.warn("消息过滤 | 发送用户：{}，无效消息类型：{}", sendUser, musicMessageRequest.getType());
            }
        } catch (Exception e) {
            log.error("消息处理异常 | 会话ID：{}，原始消息：{}，异常原因：{}",
                    session.getId(), messageStr, e.getMessage(), e);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String username = WsCommonUtils.getUsernameBySessionMusic(session);
        if (username != null && onlineUsersMusic.containsKey(username)) {
            onlineUsersMusic.remove(username);
            log.info("连接关闭 | 用户名：{}，会话ID：{}，关闭原因：{}，当前在线人数：{}",
                    username, session.getId(), status.getReason(),
                    onlineUsersMusic.size());
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        log.error("连接异常 | 会话ID：{}，异常原因：{}", session.getId(), exception.getMessage(), exception);
        String username = WsCommonUtils.getUsernameBySessionMusic(session);
        if (username != null && onlineUsersMusic.containsKey(username)) {
            onlineUsersMusic.remove(username);
            log.info("异常处理 | 用户名：{}因连接异常被移除，当前在线人数：{}", username, onlineUsersMusic.size());
        }
        if (session.isOpen()) {
            session.close();
        }
    }
}