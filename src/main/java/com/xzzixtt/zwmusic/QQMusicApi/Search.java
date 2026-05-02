package com.xzzixtt.zwmusic.QQMusicApi;

import cn.hutool.http.Header;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.xzzixtt.zwmusic.entity.qq.SearchResult;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
public class Search {
    // 固定配置
    private static final String G_TK = "5381";
    private static final String DEFAULT_SEARCH_URL = "https://c.y.qq.com/soso/fcgi-bin/client_search_cp";
    private static final String PLAYLIST_SEARCH_URL = "https://c.y.qq.com/soso/fcgi-bin/client_music_search_songlist";
    // 匹配JSONP中的JSON内容
    private static final Pattern JSONP_PATTERN = Pattern.compile("^[^\\{]*(\\{.*\\})[^\\}]*$");

    /**
     * 统一搜索接口（精简版：只返回核心字段）
     * @param key 搜索关键词（必填）
     * @param pageNo 页码（默认1）
     * @param pageSize 每页条数（默认20）
     * @param t 搜索类型（默认0=单曲，支持2/7/8/9/12）
     * @return 搜索结果（只含核心字段）
     */
    public static SearchResult search(String key, Integer pageNo, Integer pageSize, Integer t) {
        SearchResult result = new SearchResult();
        // 初始化空列表，避免空指针
        result.setList(new ArrayList<>());

        // 1. 参数初始化 & 校验
        pageNo = (pageNo == null || pageNo < 1) ? 1 : pageNo;
        pageSize = (pageSize == null || pageSize < 1) ? 20 : pageSize;
        t = (t == null) ? 0 : t;

        // 关键词为空 → 直接返回错误
        if (key == null || key.trim().isEmpty()) {
            return result;
        }

        // 2. 构建请求URL和参数
        String url = t == 2 ? PLAYLIST_SEARCH_URL : DEFAULT_SEARCH_URL;
        Map<String, Object> params = new HashMap<>();

        // 歌单搜索参数特殊处理
        if (t == 2) {
            params.put("remoteplace", "txt.yqq.playlist");
            params.put("page_no", pageNo - 1);
            params.put("num_per_page", pageSize);
            params.put("query", key);
            params.put("format", "json");
        } else {
            // 通用搜索参数（单曲/歌词/专辑等）
            params.put("format", "json");
            params.put("n", pageSize);
            params.put("p", pageNo);
            params.put("w", key);
            params.put("cr", 1);
            params.put("g_tk", G_TK);
            params.put("t", t);
            params.put("jsonpCallback", "callback");
        }

        // 3. 发送请求
        try (HttpResponse response = HttpRequest.get(url)
                .header(Header.REFERER, "https://y.qq.com")
                .header(Header.USER_AGENT, "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Safari/537.36")
                .header("Accept", "application/json, text/javascript, */*; q=0.01")
                .form(params)
                .timeout(10000)
                .execute()) {

            // 处理响应编码
            String resBody = response.body();
            log.debug("原始响应：{}", resBody);

            // 4. 处理JSONP格式
            String jsonStr = parseJsonp(resBody);
            if (jsonStr == null || jsonStr.isEmpty()) {
                return result;
            }

            // 5. 解析JSON
            JSONObject resJson = JSONUtil.parseObj(jsonStr);
            JSONObject dataJson = resJson.getJSONObject("data");

            // 区分歌单和其他类型
            if (t == 2) {
                // 歌单解析（精简字段）
                result.setList(parseSimplifiedPlaylistList(dataJson, "list"));
            } else {
                // 单曲/专辑等解析（精简字段）
                JSONObject searchJson = dataJson.getJSONObject(getTypeKey(t));
                // 只提取单曲的核心字段
                if (t == 0) {
                    result.setList(parseSimplifiedSongList(searchJson, "list"));
                } else {
                    // 其他类型暂时返回原始精简版
                    result.setList(parseSimplifiedOtherList(searchJson, "list"));
                }
            }

        } catch (Exception e) {
            log.error("搜索失败：", e);
            result.setList(new ArrayList<>());
        }
        System.out.println(result+"123");
        return result;
    }

    /**
     * 解析精简的歌曲列表（补充核心标识字段：songmid、albummid、歌手mid）
     * 包含：歌曲id、songmid、歌曲名、歌手id、歌手mid、歌手名、专辑id、albummid、专辑名
     */
    private static List<Map<String, Object>> parseSimplifiedSongList(JSONObject jsonObj, String key) {
        List<Map<String, Object>> resultList = new ArrayList<>();
        try {
            if (jsonObj == null) {
                return resultList;
            }

            Object obj = jsonObj.get(key);
            if (obj == null) {
                return resultList;
            }

            JSONArray jsonArray = null;
            if (obj instanceof JSONArray) {
                jsonArray = (JSONArray) obj;
            } else if (obj instanceof String str && !str.isEmpty()) {
                jsonArray = JSONUtil.parseArray(str);
            }

            if (jsonArray != null && !jsonArray.isEmpty()) {
                for (Object item : jsonArray) {
                    if (item instanceof JSONObject songJson) {
                        // 构建精简的歌曲信息
                        Map<String, Object> simpleSong = new HashMap<>();

                        // 1. 歌曲核心字段（补充songmid）
                        simpleSong.put("songmid", songJson.getStr("songmid", "")); // 歌曲唯一mid标识
                        simpleSong.put("songName", songJson.getStr("songname", ""));

                        // 2. 歌手核心字段（补充歌手mid）
                        JSONArray singerArray = songJson.getJSONArray("singer");
                        if (!singerArray.isEmpty() && singerArray.get(0) instanceof JSONObject singerJson) {
                            simpleSong.put("singerMid", singerJson.getStr("mid", "")); // 歌手唯一mid标识
                            simpleSong.put("singerName", singerJson.getStr("name", ""));
                        } else {
                            simpleSong.put("singerMid", "");
                            simpleSong.put("singerName", "");
                        }

                        // 3. 专辑核心字段（补充albummid）
                        simpleSong.put("albummid", songJson.getStr("albummid", "")); // 专辑唯一mid标识
                        simpleSong.put("albumName", songJson.getStr("albumname", ""));

                        resultList.add(simpleSong);
                    }
                }
            }
        } catch (Exception e) {
            log.warn("解析精简歌曲列表失败：{}", e.getMessage());
        }
        return resultList;
    }

    /**
     * 解析精简的歌单列表（示例：可根据需要调整）
     */
    private static List<Map<String, Object>> parseSimplifiedPlaylistList(JSONObject jsonObj, String key) {
        List<Map<String, Object>> resultList = new ArrayList<>();
        try {
            if (jsonObj == null) {
                return resultList;
            }

            Object obj = jsonObj.get(key);
            if (obj == null) {
                return resultList;
            }

            JSONArray jsonArray = null;
            if (obj instanceof JSONArray) {
                jsonArray = (JSONArray) obj;
            } else if (obj instanceof String str && !str.isEmpty()) {
                jsonArray = JSONUtil.parseArray(str);
            }

            if (jsonArray != null && !jsonArray.isEmpty()) {
                for (Object item : jsonArray) {
                    if (item instanceof JSONObject playlistJson) {
                        Map<String, Object> simplePlaylist = new HashMap<>();
                        // 歌单核心字段（示例）
                        simplePlaylist.put("dissId", playlistJson.getLong("dissid", 0L));
                        simplePlaylist.put("dissName", playlistJson.getStr("dissname", ""));
                        simplePlaylist.put("creatorId", playlistJson.getLong("creator_uin", 0L));
                        simplePlaylist.put("creatorName", playlistJson.getStr("creator_name", ""));
                        resultList.add(simplePlaylist);
                    }
                }
            }
        } catch (Exception e) {
            log.warn("解析精简歌单列表失败：{}", e.getMessage());
        }
        return resultList;
    }

    /**
     * 解析其他类型的精简列表（歌词/专辑/歌手/MV）
     */
    private static List<Map<String, Object>> parseSimplifiedOtherList(JSONObject jsonObj, String key) {
        List<Map<String, Object>> resultList = new ArrayList<>();
        // 可根据需要扩展其他类型的精简逻辑
        return resultList;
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

    /**
     * 类型key映射
     */
    private static String getTypeKey(int t) {
        return switch (t) {
            case 0 -> "song";
            case 7 -> "lyric";
            case 8 -> "album";
            case 9 -> "singer";
            case 12 -> "mv";
            default -> "";
        };
    }

    // ---------------------- 测试方法 ----------------------
    public static void main(String[] args) {
        // 搜索“晴天”，只返回核心字段（包含songmid、albummid、singerMid）
        SearchResult songResult = search("周杰伦", 1, 10, 9);
        if (songResult.getList() != null && !songResult.getList().isEmpty()) {
            // 打印第一条精简结果（验证mid字段）
            System.out.println("第一条歌曲完整信息：" + songResult.getList().get(0));
            // 批量打印核心mid字段
            System.out.println("\n核心标识字段提取：");
            for (Map<String, Object> song : songResult.getList()) {
                System.out.printf("歌曲：%s | songmid：%s | 歌手：%s | singerMid：%s | 专辑：%s | albummid：%s%n",
                        song.get("songName"), song.get("songmid"),
                        song.get("singerName"), song.get("singerMid"),
                        song.get("albumName"), song.get("albummid"));
            }
        } else {
            System.out.println("暂无单曲数据");
        }
    }
}