package com.xzzixtt.zwmusic.service;

import com.xzzixtt.zwmusic.entity.request.ChatMessageRequest;
import com.xzzixtt.zwmusic.entity.respond.ChatMessageRespond;

import java.util.List;

public interface MessageService {
    void saveMessage(ChatMessageRequest chatMessageRequest);
    List<ChatMessageRespond> getMessage();
    List<ChatMessageRespond> getMessageByTime(String time);
    List<ChatMessageRespond> getMessageBySender(String username);
    int getOnlinePeople();
}
