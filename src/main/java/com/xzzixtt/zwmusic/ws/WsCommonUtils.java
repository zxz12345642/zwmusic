package com.xzzixtt.zwmusic.ws;

import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.filter.SimplePropertyPreFilter;
import com.xzzixtt.zwmusic.entity.dao.Music;
import com.xzzixtt.zwmusic.entity.request.ChatMessageRequest;
import com.xzzixtt.zwmusic.entity.request.MusicMessageRequest;
import com.xzzixtt.zwmusic.service.MusicService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import static com.xzzixtt.zwmusic.ws.ChatWs.onlineUsers;
import static com.xzzixtt.zwmusic.ws.MusicWs.*;

@Component
public class WsCommonUtils {
    @Resource
    MusicService musicService;
    private final SimplePropertyPreFilter MESSAGE_FILTER = new SimplePropertyPreFilter(ChatMessageRequest.class);

    // 缓存当前歌曲URL，避免重复获取
    private volatile String cachedSongId;
    private volatile String cachedPlayUrl;

    // ====================== Chat 消息 ======================

    private String buildChatMessageJson(ChatMessageRequest req) {
        JSONObject json = new JSONObject();
        json.put("type", req.getType());
        json.put("timeStamp", req.getTimeStamp());
        json.put("sender", req.getSender());
        json.put("content", req.getContent());
        return json.toJSONString();
    }

    public void send(WebSocketSession session, ChatMessageRequest req) throws IOException {
        if (session == null || !session.isOpen() || req == null) return;
        session.sendMessage(new TextMessage(buildChatMessageJson(req)));
    }

    public void chatBroadcast(ChatMessageRequest req) throws IOException {
        if (req == null || onlineUsers.isEmpty()) return;
        String json = buildChatMessageJson(req);
        for (WebSocketSession session : onlineUsers.values()) {
            if (session.isOpen()) session.sendMessage(new TextMessage(json));
        }
    }

    public void chatBroadcast(List<WebSocketSession> sessions, ChatMessageRequest req) throws IOException {
        if (sessions == null || sessions.isEmpty() || req == null) return;
        String json = buildChatMessageJson(req);
        for (WebSocketSession session : sessions) {
            if (session.isOpen()) session.sendMessage(new TextMessage(json));
        }
    }

    public void sendToUserChat(String username, ChatMessageRequest req) throws IOException {
        if (username == null || username.isBlank() || req == null) return;
        WebSocketSession session = onlineUsers.get(username);
        if (session != null && session.isOpen()) {
            session.sendMessage(new TextMessage(buildChatMessageJson(req)));
        }
    }

    // ====================== Music 消息 ======================

    private String getOrFetchPlayUrl(String songId, String name, String singer) {
        if (songId == null) return null;
        if (!songId.equals(cachedSongId)) {
            cachedPlayUrl = musicService.getSongUrl(songId, name, singer).getPlayUrl();
            cachedSongId = songId;
        }
        return cachedPlayUrl;
    }

    private String buildMusicMessageJson(MusicMessageRequest req) {
        JSONObject json = new JSONObject();
        json.put("type", req.getType());
        json.put("timeStamp", req.getTimeStamp() + 1000);
        json.put("sender", req.getSender());
        json.put("music", req.getMusic());

        boolean needUrl = "play".equals(req.getType()) || "next".equals(req.getType());
        if (needUrl && req.getMusic() != null) {
            String playUrl = getOrFetchPlayUrl(
                    req.getMusic().getSongid(),
                    req.getMusic().getName(),
                    req.getMusic().getSinger());
            json.put("url", playUrl);
        }
        json.put("time", MusicWs.getCurrentTime());
        return json.toJSONString();
    }

    public void sendMusic(WebSocketSession session, MusicMessageRequest req, boolean success) throws IOException {
        if (session == null || !session.isOpen() || req == null) return;
        if (!success) {
            session.sendMessage(new TextMessage("false"));
            return;
        }
        session.sendMessage(new TextMessage(buildMusicMessageJson(req)));
    }

    public void musicBroadcast(MusicMessageRequest req, boolean success) throws IOException {
        if (req == null || onlineUsersMusic.isEmpty()) return;
        if (!success) {
            for (WebSocketSession session : onlineUsersMusic.values()) {
                if (session.isOpen()) session.sendMessage(new TextMessage("false"));
            }
            return;
        }
        String json = buildMusicMessageJson(req);
        for (WebSocketSession session : onlineUsersMusic.values()) {
            if (session.isOpen()) session.sendMessage(new TextMessage(json));
        }
    }

    public void MusicBroadcast(List<WebSocketSession> sessions, MusicMessageRequest req, boolean success) throws IOException {
        if (sessions == null || sessions.isEmpty() || req == null) return;
        if (!success) {
            for (WebSocketSession session : sessions) {
                if (session.isOpen()) session.sendMessage(new TextMessage("false"));
            }
            return;
        }
        String json = buildMusicMessageJson(req);
        for (WebSocketSession session : sessions) {
            if (session.isOpen()) session.sendMessage(new TextMessage(json));
        }
    }

    public void sendToUserMusic(String username, MusicMessageRequest req, boolean success) throws IOException {
        if (username == null || username.isBlank() || req == null) return;
        WebSocketSession session = onlineUsersMusic.get(username);
        if (session != null && session.isOpen()) {
            sendMusic(session, req, success);
        }
    }

    // ====================== Session → Username ======================

    public static String getUsernameBySession(WebSocketSession session) {
        if (session == null) return null;
        return (String) session.getAttributes().get("username");
    }

    public static String getUsernameBySessionMusic(WebSocketSession session) {
        if (session == null) return null;
        return (String) session.getAttributes().get("username");
    }

    // ====================== 新用户同步 ======================

    public void syncFullPlaylistToNewUser(WebSocketSession session) throws IOException {
        if (session == null || !session.isOpen()) return;

        JSONObject json = new JSONObject();
        json.put("type", "sync_playlist");
        json.put("timeStamp", System.currentTimeMillis());
        json.put("sender", "system");
        json.put("musicList", musicList);
        json.put("currentMusic", currentMusic);
        json.put("currentTime", MusicWs.getCurrentTime());
        json.put("isPlaying", isPlaying);

        Music current = currentMusic;
        if (isPlaying && current != null && current.getSongid() != null) {
            String playUrl = getOrFetchPlayUrl(
                    current.getSongid(),
                    current.getName(),
                    current.getSinger());
            json.put("url", playUrl);
        }

        session.sendMessage(new TextMessage(json.toJSONString()));
    }
}
