package com.xzzixtt.zwmusic.utils;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;

/**
 * 基于Hutool实现的Cookie配置读取/写入工具（Spring组件版）
 * 从Spring配置注入文件路径，非静态实现，支持@Autowired注入使用
 */
@Slf4j
@Component // 标记为Spring组件，交给容器管理
public class QQMusicCookieUtil {
    @Value("${cookie.file.path}")
    private String cookieFilePath;
    private JSONObject cookieConfig;

    /**
     * 初始化方法：Spring注入属性后执行（替代原静态代码块）
     * &#064;PostConstruct  保证在构造器、属性注入完成后执行，避免空指针
     */
    @PostConstruct
    public void init() {
        // 校验配置路径非空
        if (StrUtil.isBlank(cookieFilePath)) {
            throw new IllegalArgumentException("Cookie配置文件路径未配置！请在application.yml/properties中配置cookie.file.path");
        }
        try {
            // 读取配置文件并初始化JSON对象（修复hutool方法名：readUtf8Str 而非 readUtf8String）
            String jsonContent = FileUtil.readUtf8String(cookieFilePath);
            cookieConfig = JSONUtil.parseObj(jsonContent);
            log.info("Cookie配置文件加载成功，路径：{}，包含UIN数量：{}", cookieFilePath, cookieConfig.keySet().size());
        } catch (Exception e) {
            log.error("Cookie配置文件加载失败，路径：{}", cookieFilePath, e);
            throw new RuntimeException("初始化Cookie工具类失败", e);
        }
    }

    /**
     * 获取指定UIN对应的Cookie字符串（浏览器格式：key1=value1; key2=value2;）
     * @param uin QQ账号（如3520450550）
     * @return 可直接用于HTTP请求的Cookie字符串
     */
    public String getCookieStrByUin(String uin) {
        // 1. 校验UIN是否存在
        if (!cookieConfig.containsKey(uin)) {
            throw new IllegalArgumentException("UIN【" + uin + "】在Cookie配置文件中不存在！");
        }

        // 2. 拼接标准Cookie字符串
        JSONObject cookieMap = cookieConfig.getJSONObject(uin);
        StringBuilder cookieStr = new StringBuilder();
        Set<String> cookieKeys = cookieMap.keySet();
        for (String key : cookieKeys) {
            String value = cookieMap.getStr(key);
            cookieStr.append(key).append("=").append(value).append("; ");
        }

        // 3. 移除最后一个多余的分号+空格
        if (!cookieStr.isEmpty()) {
            cookieStr.delete(cookieStr.length() - 2, cookieStr.length());
        }
        return cookieStr.toString();
    }

    /**
     * 获取配置文件中的第一个UIN（默认UIN）
     * @return 第一个UIN（如3520450550）
     */
    public String getDefaultUin() {
        return cookieConfig.keySet().iterator().next();
    }

    /**
     * 获取指定UIN的原始Cookie键值对（JSONObject）
     * @param uin QQ账号
     * @return Cookie键值对JSON对象
     */
    public JSONObject getCookieJsonByUin(String uin) {
        if (!cookieConfig.containsKey(uin)) {
            throw new IllegalArgumentException("UIN【" + uin + "】在Cookie配置文件中不存在！");
        }
        return cookieConfig.getJSONObject(uin);
    }

    /**
     * 存储/更新指定UIN的Cookie信息
     * @param uin QQ账号（JSON根节点的key，如3520450550）
     * @param cookie 浏览器格式的Cookie字符串（key1=value1; key2=value2; ...）
     * @return 操作是否成功
     */
    public boolean setCookie(String uin, String cookie) {
        // 边界校验：UIN或Cookie字符串为空直接返回失败
        if (StrUtil.isBlank(uin) || StrUtil.isBlank(cookie)) {
            log.warn("Cookie存储失败，UIN或Cookie字符串为空");
            return false;
        }

        try {
            // 1. 解析Cookie字符串为JSONObject
            JSONObject cookieJson = parseCookieStrToJson(cookie);
            // 2. 更新内存中的JSON对象（存在则覆盖，不存在则新增）
            cookieConfig.set(uin, cookieJson);
            // 3. 持久化到文件
            writeJsonToFile();
            log.info("Cookie存储成功，UIN：{}", uin);
            return true;
        } catch (Exception e) {
            log.error("Cookie存储失败，UIN：{}", uin, e);
            return false;
        }
    }

    /**
     * 解析浏览器格式的Cookie字符串为JSONObject（处理所有边界情况）
     */
    private JSONObject parseCookieStrToJson(String cookieStr) {
        JSONObject cookieJson = new JSONObject();
        List<String> cookieItemList = StrUtil.split(cookieStr, ';');
        String[] cookieItems = cookieItemList.toArray(new String[0]);
        for (String item : cookieItems) {
            String trimItem = StrUtil.trim(item);
            if (StrUtil.isBlank(trimItem)) {
                continue;
            }
            int eqIndex = trimItem.indexOf('=');
            if (eqIndex == -1) {
                cookieJson.set(trimItem, "");
            } else {
                String key = StrUtil.trim(trimItem.substring(0, eqIndex));
                String value = StrUtil.trim(trimItem.substring(eqIndex + 1));
                cookieJson.set(key, value);
            }
        }
        return cookieJson;
    }

    /**
     * 将内存中的Cookie配置持久化到文件（直接使用注入的路径，无需ResourceUtil）
     */
    private void writeJsonToFile() {
        try {
            File cookieFile = new File(cookieFilePath);
            // 确保父目录存在（防止路径不存在报错）
            FileUtil.mkdir(cookieFile.getParentFile());
            // 格式化JSON输出（4空格缩进，保证可读性）
            String prettyJson = JSONUtil.toJsonPrettyStr(cookieConfig);
            // UTF-8编码覆盖写入
            FileUtil.writeString(prettyJson, cookieFile, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("Cookie配置文件写入失败，路径：{}", cookieFilePath, e);
            throw new RuntimeException("Cookie文件持久化失败", e);
        }
    }

}