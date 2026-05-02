package com.xzzixtt.zwmusic.entity.qq;

import lombok.Data;
import java.util.Map;

@Data
public class LyricResult {
        private String songmid;        // 歌曲mid
        private String rawLyric;       // 原始LRC歌词（可选保留）
        private Map<String, String> lyricMap;  // 解析后的歌词Map（时间→歌词）
        private Map<String, String> transMap;  // 解析后的翻译Map（时间→翻译）
    private boolean success=true;
}