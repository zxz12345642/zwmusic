package com.xzzixtt.zwmusic.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xzzixtt.zwmusic.entity.dao.ChatMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;


import java.util.List;
@Mapper
public interface ChatMessageMapper extends BaseMapper<ChatMessage> {
    /**
     * 批量插入聊天消息（自定义XML实现，高性能）
     * @param chatMessageList 待插入的消息列表
     */
    void batchInsert(@Param("list") List<ChatMessage> chatMessageList);
}
