package com.xzzixtt.zwmusic.QQMusicApi;

import cn.hutool.core.codec.Base64;
import cn.hutool.http.Header;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.xzzixtt.zwmusic.entity.qq.LyricResult;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * QQ音乐歌词接口：解析LRC歌词为 时间→歌词 的Map格式
 */
@Slf4j
public class Lyric {
    // 歌词接口URL
    private static final String LYRIC_URL = "http://c.y.qq.com/lyric/fcgi-bin/fcg_query_lyric_new.fcg";
    // 匹配JSONP中的JSON内容
    private static final Pattern JSONP_PATTERN = Pattern.compile("^[^\\{]*(\\{.*\\})[^\\}]*$");
    // 匹配LRC歌词的时间标签（如 [00:00.00]）
    private static final Pattern LRC_TIME_PATTERN = Pattern.compile("\\[(\\d{2}:\\d{2}\\.\\d{2})\\](.*)");
    // 匹配LRC头部信息（如 [ti:晴天] [ar:周杰伦]）
    private static final Pattern LRC_HEADER_PATTERN = Pattern.compile("\\[(ti|ar|al|by|offset):(.+?)\\]");

    /**
     * 查询歌词并解析为 时间→歌词 的Map格式
     * @param songmid 歌曲mid（必填)
     * @return 歌词结果：raw=true返回原始JSON，raw=false返回解析后的Map
     */
    public static LyricResult getLyric(String songmid) {
        // 1. 参数校验
        if (songmid == null || songmid.trim().isEmpty()) {
            LyricResult errorResult = new LyricResult();
            errorResult.setSuccess(false);
            return errorResult;
        }

        // 2. 构建请求参数
        Map<String, Object> params = new HashMap<>();
        params.put("songmid", songmid);
        params.put("pcachetime", System.currentTimeMillis());
        params.put("g_tk", 5381);
        params.put("loginUin", 0);
        params.put("hostUin", 0);
        params.put("inCharset", "utf8");
        params.put("outCharset", "utf-8");
        params.put("notice", 0);
        params.put("platform", "yqq");
        params.put("needNewCode", 0);

        try {
            // 3. 发送请求
            HttpResponse response = HttpRequest.get(LYRIC_URL)
                    .header(Header.REFERER, "https://y.qq.com")
                    .header(Header.USER_AGENT, "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Safari/537.36")
                    .form(params)
                    .timeout(10000)
                    .execute();

            // 4. 处理响应
            String resBody = response.body();
            String jsonStr = parseJsonp(resBody);

            if (jsonStr == null || jsonStr.isEmpty()) {
                LyricResult errorResult = new LyricResult();
                errorResult.setSuccess(false);
                return errorResult;
            }

            // 5. 解析JSON并Base64解码
            JSONObject resultJson = JSONUtil.parseObj(jsonStr);
            String lyricBase64 = resultJson.getStr("lyric", "");
            String transBase64 = resultJson.getStr("trans", "");

            String rawLyric = lyricBase64.isEmpty() ? "" : Base64.decodeStr(lyricBase64);
            String rawTrans = transBase64.isEmpty() ? "" : Base64.decodeStr(transBase64);

                // 解析LRC为 时间→歌词 的Map
            Map<String, String> lyricMap = parseLrcToMap(rawLyric);
            Map<String, String> transMap = parseLrcToMap(rawTrans);

                // 封装返回结果
            LyricResult lyricResult = new LyricResult();
            lyricResult.setSongmid(songmid);
            lyricResult.setLyricMap(lyricMap);       // 解析后的歌词Map
            lyricResult.setTransMap(transMap);       // 解析后的翻译Map
            lyricResult.setRawLyric(rawLyric);       // 保留原始LRC（可选）
            return lyricResult;

        } catch (Exception e) {
            log.error("查询歌词失败：", e);
            LyricResult errorResult = new LyricResult();
            errorResult.setSuccess(false);
            return errorResult;
        }
    }

    /**
     * 核心方法：解析LRC格式歌词为 时间→歌词 的Map
     * @param lrcStr 解码后的LRC歌词字符串
     * @return Map<String, String> 时间（如00:00.00）→ 歌词内容
     */
    private static Map<String, String> parseLrcToMap(String lrcStr) {
        Map<String, String> lyricMap = new LinkedHashMap<>(); // 保持顺序
        if (lrcStr == null || lrcStr.isEmpty()) {
            return lyricMap;
        }

        // 按行分割歌词
        String[] lines = lrcStr.split("\\r?\\n");
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) {
                continue;
            }

            // 跳过头部信息（[ti:] [ar:]等）
            if (LRC_HEADER_PATTERN.matcher(line).matches()) {
                continue;
            }

            // 匹配时间标签和歌词内容
            Matcher matcher = LRC_TIME_PATTERN.matcher(line);
            if (matcher.find()) {
                String time = matcher.group(1).trim();       // 提取时间（如00:00.00）
                String content = matcher.group(2).trim();    // 提取歌词内容
                if (!time.isEmpty() && !content.isEmpty()) {
                    lyricMap.put(time, content);
                }
            }
        }

        return lyricMap;
    }

    /**
     * 解析JSONP格式，提取纯JSON字符串
     */
    private static String parseJsonp(String jsonpStr) {
        if (jsonpStr == null || jsonpStr.isEmpty()) {
            return null;
        }
        jsonpStr = jsonpStr.trim();
        if (jsonpStr.startsWith("{") && jsonpStr.endsWith("}")) {
            return jsonpStr;
        }
        Matcher matcher = JSONP_PATTERN.matcher(jsonpStr);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    // ---------------------- 测试方法 ----------------------
    public static void main(String[] args) {
        // 测试：周杰伦《晴天》的songmid
        String songmid = "0039MnYb0qxYhV";
        Object lyricResult = getLyric(songmid);

        System.out.println("=== 解析后的歌词（时间→歌词）===");
        System.out.println(JSONUtil.toJsonPrettyStr(lyricResult));
    }
}