package com.xzzixtt.zwmusic;

import com.xzzixtt.zwmusic.config.JwtConfig;
import com.xzzixtt.zwmusic.utils.JwtUtil;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Slf4j
@Component
public class JwtInterceptor implements HandlerInterceptor {
    @Resource
    private JwtConfig jwtConfig;
    @Resource
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 1. 从Header中获取令牌
        String token = request.getHeader(jwtConfig.getHeader());
        // 2. 校验令牌是否存在
        if (token == null || "".equals(token.trim())) {
            response.setStatus(401);
            response.getWriter().write("未携带JWT令牌，无访问权限");
            return false;
        }
        // 3. 处理令牌格式：去除Bearer前缀（若有）
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        // 4. 校验令牌有效性
        if (!jwtUtil.isTokenValid(token)) {
            response.setStatus(401);
            response.getWriter().write("JWT令牌无效（过期/被篡改）");
            return false;
        }
        // 5. 解析令牌，获取用户ID，放入请求域（后续接口可直接获取）
        Integer userId = jwtUtil.getUserIdFromToken(token);
        request.setAttribute("userId", userId);
        // 6. 令牌有效，放行请求
        return true;
    }
}