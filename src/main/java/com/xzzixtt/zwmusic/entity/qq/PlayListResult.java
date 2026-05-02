package com.xzzixtt.zwmusic.entity.qq;

import lombok.Data;
import java.util.List;

/**
 * QQ音乐歌单详情返回结果（和UserDetailResult风格一致）
 */
@Data
public class PlayListResult {

        // 歌单基础信息
        private String playListId;    // 歌单ID
        private String playListName;  // 歌单名称
        // 歌曲列表（核心字段）
        private List<SongInfo> songList;

    @Data
    public static class SongInfo {
        private String songId;      // 歌曲ID
        private String songName;  // 歌曲名
        private String singerId;    // 歌手ID
        private String singerName;// 歌手名
    }
}