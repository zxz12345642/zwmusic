package com.xzzixtt.zwmusic.exception;

/**
 * 自定义业务异常类
 * 用于处理业务层的逻辑错误（如用户名重复、密码错误、用户名不存在等）
 * 继承RuntimeException（运行时异常），无需手动try-catch，由全局异常处理器统一捕获
 */
public class BusinessException extends RuntimeException {

    // 构造方法1：仅传入异常提示信息
    public BusinessException(String message) {
        super(message);
    }

    // 构造方法2：传入提示信息+底层异常（可选，用于封装原始异常，便于日志排查）
    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}