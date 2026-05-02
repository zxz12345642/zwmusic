package com.xzzixtt.zwmusic.entity.dao;

import com.alibaba.fastjson2.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("chat_message")
public class ChatMessage {
    @TableId(type = IdType.AUTO)
    private Integer id;
    @JSONField(name = "content")
    private String message;
    private String sender;
    private String recipient;
    @JSONField(name = "timeStamp")
    private Long time;
    @TableField("is_delete")
    private boolean isDelete;
}
