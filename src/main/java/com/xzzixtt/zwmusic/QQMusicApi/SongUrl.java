package com.xzzixtt.zwmusic.QQMusicApi;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.http.Header;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.xzzixtt.zwmusic.entity.qq.SongUrlResult;
import com.xzzixtt.zwmusic.utils.QQMusicCookieUtil;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 对齐Node.js的/url接口：单首歌播放链接获取
 * 核心特性：音质选择、循环重试、缓存、重定向
 * 重构为Spring管理的Bean，通过依赖注入使用QQMusicCookieUtil
 */
@Slf4j
@Component // 标记为Spring组件，交给容器管理
public class SongUrl {

    // 注入Cookie工具类（关键修复：不再手动new）
    @Resource
    private QQMusicCookieUtil qqMusicCookieUtil;

    // 固定参数
    private static final String VKEY_URL = "https://u.y.qq.com/cgi-bin/musicu.fcg";
    private static final String G_TK = "5381";
    private static final String PLATFORM = "20";

    // 音质映射（完全对齐Node.js的typeMap）
    private static final Map<String, TypeObj> TYPE_MAP = new HashMap<>();
    static {
        TYPE_MAP.put("m4a", new TypeObj("C400", ".m4a"));
        TYPE_MAP.put("128", new TypeObj("M500", ".mp3"));
        TYPE_MAP.put("320", new TypeObj("M800", ".mp3"));
        TYPE_MAP.put("ape", new TypeObj("A000", ".ape"));
        TYPE_MAP.put("flac", new TypeObj("F000", ".flac"));
    }

    // 音质配置内部类
    @Getter
    private static class TypeObj {
        private final String s; // 前缀（如M500）
        private final String e; // 后缀（如.mp3）

        public TypeObj(String s, String e) {
            this.s = s;
            this.e = e;
        }
    }

    /**
     * 获取单首歌播放链接（对齐Node.js /url接口）
     * 【重要】改为非static方法，才能使用注入的qqMusicCookieUtil
     * @param id songmid（必填）
     * @param type 音质类型（128/m4a/320/ape/flac，默认128）
     * @param mediaId 默认为id
     * @param isRedirect 是否重定向（0=返回链接，1=重定向）
     * @param ownCookie 是否使用请求cookie的uin（false=默认uin）
     * @return 播放链接结果
     */
    public SongUrlResult getPlayUrl(String id, String type, String mediaId, int isRedirect, boolean ownCookie) {
        // 1. 参数校验
        if (id == null || id.isEmpty()) {
            SongUrlResult result = new SongUrlResult();
            result.setSongId("");
            result.setPlayUrl("");
            log.error("id不能为空");
            return result;
        }

        // 2. 音质参数处理
        type = (type == null || type.isEmpty()) ? "128" : type;
        TypeObj typeObj = TYPE_MAP.get(type);
        if (typeObj == null) {
            SongUrlResult result = new SongUrlResult();
            result.setSongId(id);
            result.setPlayUrl("");
            log.error("type传错了，支持：128/m4a/320/ape/flac");
            return result;
        }

        // 3. mediaId默认等于id
        mediaId = (mediaId == null || mediaId.isEmpty()) ? id : mediaId;

        try {
            // 4. 获取UIN和Cookie（使用注入的工具类）
            String defaultUin = qqMusicCookieUtil.getDefaultUin();
            String qqmusicKey = qqMusicCookieUtil.getCookieJsonByUin(defaultUin).getStr("qqmusic_key", "");
            String cookieStr = qqMusicCookieUtil.getCookieStrByUin(defaultUin);

            // 5. 构建filename（对齐Node.js：typeObj.s + id + mediaId + typeObj.e）
            String file = typeObj.getS() + id + mediaId + typeObj.getE();
            // 随机guid（对齐Node.js：Math.random()*10000000取整）
            String guid = String.valueOf(RandomUtil.randomInt(10000000));

            // 6. 循环重试获取purl（最多10次，对齐Node.js）
            String purl = "";
            String domain = "";
            int count = 0;
            while (purl.isEmpty() && count < 10) {
                count++;
                try {
                    // 构建请求参数（完全对齐Node.js）
                    Map<String, Object> req0Param = MapUtil.<String, Object>builder()
                            .put("filename", List.of(file))
                            .put("guid", guid)
                            .put("songmid", List.of(id))
                            .put("songtype", List.of(0))
                            .put("uin", defaultUin)
                            .put("loginflag", 1)
                            .put("platform", PLATFORM)
                            .build();

                    Map<String, Object> req0 = MapUtil.<String, Object>builder()
                            .put("module", "vkey.GetVkeyServer")
                            .put("method", "CgiGetVkey")
                            .put("param", req0Param)
                            .build();

                    Map<String, Object> comm = MapUtil.<String, Object>builder()
                            .put("uin", defaultUin)
                            .put("format", "json")
                            .put("ct", 19) // 关键：Node.js是19，之前错写24
                            .put("cv", 0)
                            .put("authst", qqmusicKey) // 关键：补充qqmusic_key
                            .build();

                    Map<String, Object> data = MapUtil.<String, Object>builder()
                            .put("req_0", req0)
                            .put("comm", comm)
                            .build();

                    // URL参数（完全对齐Node.js）
                    Map<String, Object> urlParams = new HashMap<>();
                    urlParams.put("-", "getplaysongvkey");
                    urlParams.put("g_tk", G_TK);
                    urlParams.put("loginUin", defaultUin);
                    urlParams.put("hostUin", "0");
                    urlParams.put("format", "json");
                    urlParams.put("inCharset", "utf8");
                    urlParams.put("outCharset", "utf-8¬ice=0"); // 保留Node.js的特殊字符
                    urlParams.put("platform", "yqq.json");
                    urlParams.put("needNewCode", "0");
                    urlParams.put("data", JSONUtil.toJsonStr(data));

                    // 发送请求（关键修复：form → addParams）
                    try (HttpResponse response = HttpRequest.get(VKEY_URL)
                            .form(urlParams) // 修复：替换错误的form方法
                            .header(Header.COOKIE, cookieStr)
                            .header(Header.REFERER, "https://y.qq.com/portal/player.html")
                            .header(Header.USER_AGENT, "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Safari/537.36")
                            .timeout(10000)
                            .execute()) {

                        JSONObject resultJson = JSONUtil.parseObj(response.body());
                        log.debug("第{}次请求结果：{}", count, resultJson);

                        // 校验返回数据
                        if (!resultJson.containsKey("req_0") || !resultJson.getJSONObject("req_0").containsKey("data")) {
                            continue;
                        }

                        JSONObject req0Data = resultJson.getJSONObject("req_0").getJSONObject("data");
                        // 提取domain（过滤ws开头，对齐Node.js）
                        if (domain.isEmpty() && req0Data.containsKey("sip") && CollectionUtil.isNotEmpty(req0Data.getJSONArray("sip"))) {
                            domain = req0Data.getJSONArray("sip").stream()
                                    .map(Object::toString)
                                    .filter(s -> !s.startsWith("http://ws"))
                                    .findFirst()
                                    .orElse(req0Data.getJSONArray("sip").getStr(0));
                        }

                        // 提取purl
                        if (req0Data.containsKey("midurlinfo") && CollectionUtil.isNotEmpty(req0Data.getJSONArray("midurlinfo"))) {
                            purl = req0Data.getJSONArray("midurlinfo").getJSONObject(0).getStr("purl", "");
                        }
                    }
                } catch (Exception e) {
                    log.error("第{}次请求失败：{}", count, e.getMessage(), e);
                }
            }

            // 7. 结果处理
            SongUrlResult result = new SongUrlResult();
            result.setSongId(id);
            if (purl.isEmpty()) {
                result.setPlayUrl("");
                log.error("获取播放链接出错，songid：{}", id);
            } else {
                String fullUrl = domain + purl;
                result.setPlayUrl(fullUrl);
                // 若isRedirect=1，可在这里处理重定向（web环境下使用response.sendRedirect）
                if (isRedirect == 1) {
                    log.debug("重定向到播放链接：{}", fullUrl);
                }
            }
            return result;

        } catch (Exception e) {
            log.error("获取播放链接异常，songid：{}", id, e);
            SongUrlResult result = new SongUrlResult();
            result.setSongId(id);
            result.setPlayUrl("");
            return result;
        }
    }

    // 简化调用：默认参数（非static）
    public SongUrlResult getPlayUrl(String id) {
        return getPlayUrl(id, "128", id, 0, false);
    }
}