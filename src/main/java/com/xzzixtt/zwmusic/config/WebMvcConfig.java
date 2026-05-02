package com.xzzixtt.zwmusic.config;

import com.xzzixtt.zwmusic.JwtInterceptor;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * WebMvc配置类：注册JWT拦截器，配置拦截/放行路径
 */
@Configuration // 标记为配置类，Spring启动时自动加载
public class WebMvcConfig implements WebMvcConfigurer {

    @Resource
    private JwtInterceptor jwtInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                // 1. 配置需要JWT鉴权的拦截路径（/** 表示所有路径，后续通过excludePathPatterns排除放行路径）
                .addPathPatterns("/**")
                // 2. 配置放行路径（免鉴权接口，多个路径用逗号分隔，支持通配符*）
                .excludePathPatterns(
                        // 用户模块：登录、注册接口放行
                        "/user/login",
                        "/user/register",
                        // 可选：静态资源放行（如前端页面、图片、js/css等，若有）
                        "/static/**",
                        "/images/**",
                        "/css/**",
                        "/js/**",
                        // 可选：swagger接口文档放行（若集成了Swagger/knife4j）
                        "/swagger-ui/**",
                        "/v3/api-docs/**",
                        "/doc.html"
                );
    }
}