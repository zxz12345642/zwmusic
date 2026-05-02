package com.xzzixtt.zwmusic.config;

import com.xzzixtt.zwmusic.ws.ChatWs;
import com.xzzixtt.zwmusic.ws.MusicWs;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * Spring WebSocket专属配置
 * 开启WebSocket支持 + 注册处理器 + 配置访问路径
 */
@Configuration
@EnableWebSocket // 核心：开启Spring WebSocket框架支持
public class WebSocketConfig implements WebSocketConfigurer {

    @Resource
    private ChatWs chatWs; // 直接注入Spring管理的处理器
    @Resource
    private MusicWs musicWs;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        // 配置WebSocket访问路径：ws://localhost:8080/chat/{username}
        registry.addHandler(chatWs, "/chatws/{username}")
                .setAllowedOrigins("*"); // 开发环境允许所有跨域，生产环境替换为前端域名（如http://localhost:8081）
        registry.addHandler(musicWs,"/musicws/{username}")
                .setAllowedOrigins("*");
    }
}