package com.xzzixtt.zwmusic.controller;

import cn.hutool.json.JSONObject;
import com.xzzixtt.zwmusic.entity.Result;
import com.xzzixtt.zwmusic.entity.request.CookieRequest;
import com.xzzixtt.zwmusic.service.Impl.MusicServiceImpl;
import com.xzzixtt.zwmusic.utils.QQMusicCookieUtil;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cookie")
public class CookieController {
    @Resource
    MusicServiceImpl musicService;
    @Resource
    QQMusicCookieUtil qqMusicCookieUtil;
    @GetMapping()
    Result<JSONObject> getCookie(String username){
        String qq=musicService.getQqNumberByUsername(username);
        return Result.success(qqMusicCookieUtil.getCookieJsonByUin(qq));
    }
    @PostMapping()
    Result setCookie(@RequestBody CookieRequest cookieRequest){
        String qq=musicService.getQqNumberByUsername(cookieRequest.getUsername());
        if (qqMusicCookieUtil.setCookie(qq,cookieRequest.getCookie())) {
            return Result.success();
        }
        return Result.failed("添加失败");
    }
}
