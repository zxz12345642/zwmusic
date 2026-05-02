package com.xzzixtt.zwmusic.service;

import com.xzzixtt.zwmusic.entity.dao.Music;
import com.xzzixtt.zwmusic.entity.qq.*;

public interface MusicService {
    LyricResult getLyric(String songId);
    PlayListResult getPlayList(String playListId, String username);
    /**
     * 统一搜索接口（精简版：只返回核心字段）
     * @param key 搜索关键词（必填）
     * @param pageNo 页码（默认1）
     * @param pageSize 每页条数（默认20）
     * @param t 搜索类型（默认0=单曲，支持2/7/8/9/12）
     * @return 搜索结果（只含核心字段）
     */
    SearchResult search(String key, Integer pageNo, Integer pageSize, Integer t);
    SongUrlResult getSongUrl(String id,String songName,String singer);
    UserDetailResult getUserDetail(String username);
    boolean addMusicToList(Music music);
    boolean deleteMusicFromList(int key);
    boolean nextMusic();
    boolean topMusic(int index);
}
