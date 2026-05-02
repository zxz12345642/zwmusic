package com.xzzixtt.zwmusic.controller;

import com.xzzixtt.zwmusic.entity.Result;
import com.xzzixtt.zwmusic.entity.qq.*;
import com.xzzixtt.zwmusic.service.MusicService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/music")
public class MusicController {
    @Resource
    MusicService musicService;
    @GetMapping("/lyric")
    Result<LyricResult> getLyric(String songId){
        return Result.success(musicService.getLyric(songId));
    }

    @GetMapping("/playlist")
    Result<PlayListResult> getPlayList(String playListId, String username){
        return Result.success(musicService.getPlayList(playListId,username));
    }

    @GetMapping("/search")
    Result<SearchResult> search(String key, Integer pageNo, Integer pageSize, Integer t){
        return Result.success(musicService.search(key,pageNo,pageSize,t));
    }

    @GetMapping("/songUrl")
    Result<SongUrlResult> getSongUrl(String songId,String songName,String singer){
        return Result.success(musicService.getSongUrl(songId,songName,singer));
    }

    @GetMapping("/userDetail")
    Result<UserDetailResult> getUserDetail(String username){
        return Result.success(musicService.getUserDetail(username));
    }


}
