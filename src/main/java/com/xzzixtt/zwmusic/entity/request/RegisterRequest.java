package com.xzzixtt.zwmusic.entity.request;

import lombok.Builder;
import lombok.Getter;

/**
 * 注册参数封装类 - 建造者模式实现，支持链式调用
 * 必选参数：username、password（构造器强制传入）
 * 可选参数：qq、eMail（builder链式设置）
 */
@Getter // 仅生成getter，字段私有化，避免外部直接修改
@Builder
public class RegisterRequest {
    // 必选字段
    private final String username;
    private final String password;
    // 可选字段
    private String qq;
    private String email;
    private String nickname;
}