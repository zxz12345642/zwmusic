package com.xzzixtt.zwmusic.QQMusicApi;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.Header;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.xzzixtt.zwmusic.entity.qq.UserDetailResult;
import com.xzzixtt.zwmusic.utils.QQMusicCookieUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * QQ音乐 /detail 接口
 * 改为Spring Bean，通过 QQMusicCookieUtil 获取实时Cookie
 */
@Slf4j
@Component
public class UserDetail {
    private static final String DETAIL_URL = "http://c.y.qq.com/rsc/fcgi-bin/fcg_get_profile_homepage.fcg";
    private static final Pattern JSONP_PATTERN = Pattern.compile("^[^\\{]*(\\{.*\\})[^\\}]*$");

    @Resource
    private QQMusicCookieUtil qqMusicCookieUtil;

    /**
     * 获取用户主页详情
     */
    public UserDetailResult getUserDetail(String userId) {
        UserDetailResult result = new UserDetailResult();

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
        params.put("cid", 205360838);
        params.put("userid", userId);
        params.put("reqfrom", 1);

        UserDetailResult userDetailResult = null;
        try {
            HttpResponse response = HttpRequest.get(DETAIL_URL)
                    .header(Header.REFERER, "https://y.qq.com/portal/profile.html")
                    .header(Header.USER_AGENT, "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Safari/537.36")
                    .header(Header.COOKIE, cookie)
                    .form(params)
                    .timeout(10000)
                    .execute();

            String resBody = response.body();
            log.debug("用户详情原始响应：{}", resBody);

            String jsonStr = parseJsonp(resBody);
            if (jsonStr == null || jsonStr.isEmpty()) {
                return result;
            }

            JSONObject resJson = JSONUtil.parseObj(jsonStr);
            int code = resJson.getInt("code", -1);

            if (code == 1000) {
                return result;
            }

            userDetailResult = new UserDetailResult();
            JSONObject dataJson = resJson.getJSONObject("data");

            JSONArray myMusicArray = dataJson.getJSONArray("mymusic");
            if (!myMusicArray.isEmpty()) {
                JSONObject favSongList = myMusicArray.getJSONObject(0);
                userDetailResult.setFavSongListId(favSongList.getStr("id", ""));
            }

            JSONObject myDissJson = dataJson.getJSONObject("mydiss");
            JSONArray songListArray = myDissJson.getJSONArray("list");
            List<UserDetailResult.CustomSongList> songLists = new ArrayList<>();

            if (!songListArray.isEmpty()) {
                songLists = songListArray.stream()
                        .filter(item -> item instanceof JSONObject)
                        .map(item -> {
                            JSONObject songListJson = (JSONObject) item;
                            UserDetailResult.CustomSongList customSongList = new UserDetailResult.CustomSongList();
                            customSongList.setDissId(songListJson.getLong("dissid", 0L));
                            customSongList.setTitle(songListJson.getStr("title", ""));
                            return customSongList;
                        })
                        .filter(list -> list.getDissId() > 0 && StrUtil.isNotBlank(list.getTitle()))
                        .collect(Collectors.toList());
            }
            // 将"我喜欢"作为第一个歌单
            String favId = userDetailResult.getFavSongListId();
            if (StrUtil.isNotBlank(favId)) {
                UserDetailResult.CustomSongList favList = new UserDetailResult.CustomSongList();
                favList.setDissId(Long.parseLong(favId));
                favList.setTitle("我喜欢");
                songLists.add(0, favList);
            }
            userDetailResult.setSongLists(songLists);

        } catch (Exception e) {
            log.error("获取用户详情失败：", e);
        }

        return userDetailResult;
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
