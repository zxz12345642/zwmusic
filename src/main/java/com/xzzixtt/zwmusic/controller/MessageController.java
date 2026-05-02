package com.xzzixtt.zwmusic.controller;

import com.xzzixtt.zwmusic.entity.Result;
import com.xzzixtt.zwmusic.entity.respond.ChatMessageRespond;
import com.xzzixtt.zwmusic.service.MessageService;
import jakarta.annotation.Resource;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/msg")
public class MessageController {
    @Resource
    MessageService messageService;

    // 1. 查询所有消息：无参，仅处理查询无结果场景
    @GetMapping("/getMsg")
    public Result<List<ChatMessageRespond>> getMessage() {
        List<ChatMessageRespond> messageList = messageService.getMessage();
        // 判断：查询无结果，返回404失败
        if (messageList == null || messageList.isEmpty()) {
            return Result.failed(404, "暂无任何聊天消息");
        }
        // 正常有数据，返回成功
        return Result.success(messageList);
    }

    // 2. 按时间查询：校验入参+判断无结果
    @GetMapping("/getMsgByTime")
    public Result<List<ChatMessageRespond>> getMessageByTime(String time) {
        // 第一步：校验入参非空
        if (!StringUtils.hasText(time)) {
            return Result.failed(400, "请传入有效时间");
        }
        // 第二步：调用服务查询
        List<ChatMessageRespond> messageList = messageService.getMessageByTime(time);
        // 第三步：判断无结果
        if (messageList == null || messageList.isEmpty()) {
            return Result.failed(404, "未查询到[" + time + "]对应的聊天消息");
        }
        return Result.success(messageList);
    }

    // 3. 按发送者查询：校验入参+判断无结果
    @GetMapping("/getMsgBySender")
    public Result<List<ChatMessageRespond>> getMessageBySender(String username) {
        // 第一步：校验入参非空（可扩展：校验用户名是否存在于用户表）
        if (!StringUtils.hasText(username)) {
            return Result.failed(400, "发送者用户名不能为空");
        }
        // 第二步：调用服务查询
        List<ChatMessageRespond> messageList = messageService.getMessageBySender(username);
        // 第三步：判断无结果
        if (messageList == null || messageList.isEmpty()) {
            return Result.failed(404, "未查询到发送者[" + username + "]的任何聊天消息");
        }
        return Result.success(messageList);
    }
}