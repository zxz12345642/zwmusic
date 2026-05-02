package com.xzzixtt.zwmusic.handler;


import com.xzzixtt.zwmusic.entity.Result;
import com.xzzixtt.zwmusic.exception.BusinessException;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;


/**
 * 全局异常处理器
 * 捕获所有@RestController注解的接口抛出的异常，统一返回Result格式JSON
 */
@Slf4j
@RestControllerAdvice // 核心注解：作用于所有@RestController，返回JSON格式
public class GlobalExceptionHandler {

    /**
     * 1. 捕获自定义业务异常（BusinessException）
     * 场景：用户名重复、密码错误、用户名不存在等业务逻辑错误
     */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e, HttpServletRequest request) {
        // 记录异常日志（含请求路径，便于排查）
        log.error("业务异常 | 请求路径：{} | 异常信息：{}", request.getRequestURI(), e.getMessage());
        // 返回400码（业务异常），自定义提示信息
        return Result.failed(e.getMessage());
    }

    /**
     * 2. 捕获JWT令牌过期异常
     * 场景：前端携带的JWT令牌超过配置的过期时间
     */
    @ExceptionHandler(ExpiredJwtException.class)
    public Result<Void> handleExpiredJwtException(ExpiredJwtException e, HttpServletRequest request) {
        log.error("JWT异常-令牌过期 | 请求路径：{} | 异常信息：{}", request.getRequestURI(), e.getMessage());
        return Result.failed(401, "JWT令牌已过期，请重新登录");
    }

    /**
     * 3. 捕获JWT令牌格式错误异常
     * 场景：令牌格式非法、无Bearer前缀、令牌被篡改等
     */
    @ExceptionHandler(JwtException.class)
    public Result<Void> handleJwtFormatException(Exception e, HttpServletRequest request) {
        log.error("JWT异常-令牌无效 | 请求路径：{} | 异常类型：{} | 异常信息：{}",
                request.getRequestURI(), e.getClass().getSimpleName(), e.getMessage());
        return Result.failed(401, "JWT令牌无效（格式错误/被篡改），请重新登录");
    }

    /**
     * 4. 捕获404异常（接口路径不存在）
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    public Result<Void> handle404Exception(NoHandlerFoundException e, HttpServletRequest request) {
        log.error("系统异常-404 | 请求路径：{} | 异常信息：{}", request.getRequestURI(), e.getMessage());
        return Result.failed(404, "请求的接口路径不存在");
    }

    /**
     * 5. 捕获系统通用运行时异常（如空指针、数组越界等）
     */
    @ExceptionHandler(RuntimeException.class)
    public Result<Void> handleRuntimeException(RuntimeException e, HttpServletRequest request) {
        // 打印完整异常堆栈（便于排查系统bug）
        log.error("系统运行时异常 | 请求路径：{}", request.getRequestURI(), e);
        return Result.failed(500, "系统内部错误，请联系管理员");
    }

    /**
     * 6. 捕获所有未匹配的异常（兜底处理）
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleAllException(Exception e, HttpServletRequest request) {
        // 打印完整异常堆栈
        log.error("系统未知异常 | 请求路径：{}", request.getRequestURI(), e);
        return Result.failed(500, "系统未知错误，请联系管理员");
    }
}