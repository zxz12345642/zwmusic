package com.xzzixtt.zwmusic.entity.qq;

import lombok.Data;
import java.util.List;

/**
 * 用户详情接口返回实体（精简版）
 */
@Data
public class UserDetailResult {

    private String favSongListId;
    private List<CustomSongList> songLists;
    @Data
    public static class CustomSongList {
        private Long dissId;    // 歌单ID
        private String title;   // 歌单名称
    }
}