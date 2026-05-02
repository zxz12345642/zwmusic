package com.xzzixtt.zwmusic.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * 统一 API 响应结果封装
 * @param <T> 数据类型
 */
@Data
public class Result<T> implements Serializable {
    private long code;
    private String message;
    private T data;
    private long timeStamp;

    private Result(long code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.timeStamp = System.currentTimeMillis();
    }

    // 成功返回
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "操作成功", data);
    }

    // 成功但不带数据
    public static <T> Result<T> success() {
        return success(null);
    }

    // 失败返回
    public static <T> Result<T> failed(String message) {
        return new Result<>(500, message, null);
    }

    // 失败返回（自定义状态码）
    public static <T> Result<T> failed(long code, String message) {
        return new Result<>(code, message, null);
    }
}