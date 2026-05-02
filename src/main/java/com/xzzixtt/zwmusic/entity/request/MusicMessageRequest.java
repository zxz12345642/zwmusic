package com.xzzixtt.zwmusic.entity.request;

import com.xzzixtt.zwmusic.entity.dao.Music;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MusicMessageRequest {
    String type;
    Long timeStamp;
    String sender;
    String recipient;
    Music music;
    Float time;
    Integer index;
}
