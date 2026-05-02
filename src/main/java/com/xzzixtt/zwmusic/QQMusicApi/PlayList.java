package com.xzzixtt.zwmusic.QQMusicApi;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.Header;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.xzzixtt.zwmusic.entity.qq.PlayListResult;
import com.xzzixtt.zwmusic.utils.QQMusicCookieUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * QQ音乐 /playlist 接口
 * 改为Spring Bean，通过 QQMusicCookieUtil 获取实时Cookie
 */
@Slf4j
@Component
public class PlayList {
    private static final String PLAYLIST_URL = "http://c.y.qq.com/qzone/fcg-bin/fcg_ucc_getcdinfo_byids_cp.fcg";
    private static final Pattern JSONP_PATTERN = Pattern.compile("^[^\\{]*(\\{.*\\})[^\\}]*$");

    @Resource
    private QQMusicCookieUtil qqMusicCookieUtil;

    /**
     * 获取歌单详情
     */
    public PlayListResult getPlayListDetail(String playListId, String userId) {
        PlayListResult result = new PlayListResult();

        if (playListId == null || playListId.trim().isEmpty()) {
            return result;
        }
        if (userId == null || userId.trim().isEmpty()) {
            return result;
        }

        // 从 QQMusicCookieUtil 获取实时Cookie（关键修复：不再从静态COOKIE_MAP读取）
        JSONObject cookieObj;
        try {
            cookieObj = qqMusicCookieUtil.getCookieJsonByUin(userId.trim());
        } catch (Exception e) {
            log.warn("未找到QQ号[{}]的Cookie", userId);
            return result;
        }
        if (cookieObj == null) {
            return result;
        }

        String cookie = convertCookieObjToStr(cookieObj);
        if (StrUtil.isBlank(cookie)) {
            return result;
        }

        Map<String, Object> params = new HashMap<>();
        params.put("type", 1);
        params.put("utf8", 1);
        params.put("disstid", playListId);
        params.put("loginUin", 0);

        PlayListResult detailData = null;
        try {
            HttpResponse response = HttpRequest.get(PLAYLIST_URL)
                    .header(Header.REFERER, "https://y.qq.com/n/yqq/playlist")
                    .header(Header.USER_AGENT, "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Safari/537.36")
                    .header(Header.COOKIE, cookie)
                    .form(params)
                    .timeout(10000)
                    .execute();

            String resBody = response.body();
            log.debug("歌单详情原始响应：{}", resBody);

            String jsonStr = parseJsonp(resBody);
            if (jsonStr == null || jsonStr.isEmpty()) {
                return result;
            }

            JSONObject resJson = JSONUtil.parseObj(jsonStr);
            int code = resJson.getInt("code", -1);

            if (code == 1000) {
                return result;
            }

            detailData = new PlayListResult();

            JSONArray cdList = resJson.getJSONArray("cdlist");
            if (cdList.isEmpty()) {
                return result;
            }
            JSONObject playListJson = cdList.getJSONObject(0);
            detailData.setPlayListId(playListJson.getStr("disstid", ""));
            detailData.setPlayListName(playListJson.getStr("dissname", ""));

            JSONArray songListArray = playListJson.getJSONArray("songlist");
            List<PlayListResult.SongInfo> songList = new ArrayList<>();

            if (!songListArray.isEmpty()) {
                songList = songListArray.stream()
                        .filter(item -> item instanceof JSONObject)
                        .map(item -> {
                            JSONObject songJson = (JSONObject) item;
                            PlayListResult.SongInfo songInfo = new PlayListResult.SongInfo();
                            songInfo.setSongId(songJson.getStr("songmid"));
                            songInfo.setSongName(songJson.getStr("songname", ""));
                            JSONArray singerArray = songJson.getJSONArray("singer");
                            if (!singerArray.isEmpty()) {
                                JSONObject singerJson = singerArray.getJSONObject(0);
                                songInfo.setSingerId(singerJson.getStr("mid", ""));
                                songInfo.setSingerName(singerJson.getStr("name", "未知歌手"));
                            } else {
                                songInfo.setSingerId("");
                                songInfo.setSingerName("未知歌手");
                            }
                            return songInfo;
                        })
                        .collect(Collectors.toList());
            }
            detailData.setSongList(songList);

        } catch (Exception e) {
            log.error("获取歌单详情失败：", e);
        }

        return detailData;
    }

    private static String convertCookieObjToStr(JSONObject cookieObj) {
        if (cookieObj == null || cookieObj.isEmpty()) {
            return "";
        }
        StringBuilder cookieStr = new StringBuilder();
        for (String key : cookieObj.keySet()) {
            String value = cookieObj.getStr(key, "");
            if (StrUtil.isNotBlank(value)) {
                cookieStr.append(key).append("=").append(value).append("; ");
            }
        }
        if (cookieStr.length() > 2) {
            cookieStr.delete(cookieStr.length() - 2, cookieStr.length());
        }
        return cookieStr.toString();
    }

    private static String parseJsonp(String jsonpStr) {
        if (jsonpStr == null || jsonpStr.isEmpty()) {
            return null;
        }
        jsonpStr = jsonpStr.trim();
        if (jsonpStr.startsWith("{") && jsonpStr.endsWith("}")) {
            return jsonpStr;
        }
        Matcher matcher = JSONP_PATTERN.matcher(jsonpStr);
        return matcher.find() ? matcher.group(1) : null;
    }
}
