package com.xzzixtt.zwmusic.entity.respond;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChatMessageRespond {
    Long timeStamp;
    String sender;
    String recipient;
    String content;
}
