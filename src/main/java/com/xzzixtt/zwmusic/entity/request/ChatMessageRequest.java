package com.xzzixtt.zwmusic.entity.request;

import com.alibaba.fastjson2.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChatMessageRequest {
    String type;
    Long timeStamp;
    String sender;
    String recipient;
    String content;
}
