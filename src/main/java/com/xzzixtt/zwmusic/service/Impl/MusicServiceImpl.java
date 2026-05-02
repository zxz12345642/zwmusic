package com.xzzixtt.zwmusic.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.xzzixtt.zwmusic.QQMusicApi.*;
import com.xzzixtt.zwmusic.entity.dao.Music;
import com.xzzixtt.zwmusic.entity.dao.User;
import com.xzzixtt.zwmusic.entity.qq.*;
import com.xzzixtt.zwmusic.mapper.MusicMapper;
import com.xzzixtt.zwmusic.mapper.UserMapper;
import com.xzzixtt.zwmusic.service.MusicService;
import com.xzzixtt.zwmusic.utils.RedisUtils;
import com.alibaba.fastjson2.JSON;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.concurrent.TimeUnit;

import static com.xzzixtt.zwmusic.ws.MusicWs.*;

@Slf4j
@Service
public class MusicServiceImpl implements MusicService {
    private static final String REDIS_USER_QQ_KEY = "user:qq:";
    private static final String REDIS_SONG_URL_KEY = "music:url:";
    private static final String REDIS_SONG_EXIST_KEY = "music:exist:";
    public static final long USER_QQ_EXPIRE_DAYS = 7;
    private static final long SONG_URL_EXPIRE_HOURS = 24;
    private static final Integer DEFAULT_PAGE_NO = 1;
    private static final Integer DEFAULT_PAGE_SIZE = 20;
    private static final Integer DEFAULT_SEARCH_TYPE = 0;
    @Resource
    private RedisUtils redisUtils;
    @Resource
    private MusicMapper musicMapper;
    @Resource
    private UserMapper userMapper;
    @Resource
    SongUrl songUrl;
    @Resource
    PlayList playList;
    @Resource
    UserDetail userDetail;
    @Override
    public LyricResult getLyric(String songId) {
        if (songId == null || songId.isBlank()) {
            log.error("获取歌词失败：歌曲id不能为空或空白，方法:getLyric");
            throw new IllegalArgumentException("id不能为空");
        }
        return Lyric.getLyric(songId);
    }
    @Override
    public PlayListResult getPlayList(String playListId, String username) {
        // 1. 入参严格校验
        if (playListId == null || playListId.isBlank()) {
            log.error("获取歌单失败：歌单id不能为空或空白，方法:getPlayList");
            throw new IllegalArgumentException("歌单id不能为空");
        }
        if (username == null || username.isBlank()) {
            log.error("获取歌单失败：用户名不能为空或空白，方法:getPlayList");
            throw new IllegalArgumentException("用户信息不能为空");
        }

        // 2. 调用通用方法获取用户QQ号（Redis优先→数据库兜底→回写Redis）
        String qqNumber = getQqNumberByUsername(username);

        // 3. 调用QQ音乐接口获取歌单详情
        log.info("调用QQ音乐歌单接口，歌单ID=[{}]，用户[{}]，QQ号=[{}]", playListId, username, qqNumber);
        PlayListResult playListResult = playList.getPlayListDetail(playListId, qqNumber);

        // 4. 接口返回结果校验

        log.info("获取歌单[{}]成功，用户[{}]，歌单数据正常返回", playListId, username);
        return playListResult;
    }
    @Override
    public SearchResult search(String key, Integer pageNo, Integer pageSize, Integer t) {
        // 1. 入参校验（严格按接口规范）
        if (key == null || key.isBlank()) {
            log.error("搜索失败：搜索关键词key不能为空或空白，方法:search");
            throw new IllegalArgumentException("搜索关键词为必填项");
        }
        // 2. 非必填参数赋默认值
        Integer finalPageNo = (pageNo == null || pageNo < 1) ? DEFAULT_PAGE_NO : pageNo;
        Integer finalPageSize = (pageSize == null || pageSize < 1 || pageSize > 50) ? DEFAULT_PAGE_SIZE : pageSize;
        Integer finalType = (!isValidSearchType(t)) ? DEFAULT_SEARCH_TYPE : t;

        log.info("执行QQ音乐搜索，关键词=[{}]，页码=[{}]，每页条数=[{}]，搜索类型=[{}]",
                key, finalPageNo, finalPageSize, finalType);
        // 3. 调用QQ音乐搜索接口

        // 4. 结果校验
        return Search.search(key, finalPageNo, finalPageSize, finalType);
    }
    @Override
    @Transactional(rollbackFor = Exception.class)
    public SongUrlResult getSongUrl(String id,String songName,String singer) {
        // 1. 入参校验
        if (id == null || id.isBlank()) {
            log.error("获取歌曲播放链接失败：歌曲id不能为空或空白，方法:getSongUrl");
            throw new IllegalArgumentException("歌曲id不能为空");
        }

        // 2. 定义Redis Key
        String songUrlRedisKey = REDIS_SONG_URL_KEY + id; // 歌曲链接缓存Key
        String songExistRedisKey = REDIS_SONG_EXIST_KEY + id; // 歌曲入库标记Key
        SongUrlResult songUrlResult = null;

        // 3. 核心：Redis快速判断是否已入库（避免每次查数据库）
        if (!redisUtils.exists(songExistRedisKey)) {
            log.debug("Redis未检测到歌曲[{}]入库标记，开始数据库兜底查询", id);
            // 3.1 数据库兜底查询（仅Redis标记失效时执行，极少情况）
            QueryWrapper<Music> queryWrapper = new QueryWrapper<Music>()
                    .eq("songid", id);
            Music dbMusic = musicMapper.selectOne(queryWrapper);

            if (dbMusic == null) {
                log.debug("数据库未查询到歌曲[{}]，发起网络请求并执行入库", id);
                // 3.2 未入库：网络请求获取完整信息（含songid/name/singer/url）
                songUrlResult = songUrl.getPlayUrl(id);
                songUrlResult.setSongName(songName);
                songUrlResult.setSinger(singer);
                // 3.3 网络结果校验
                if (songUrlResult.getPlayUrl() == null || songUrlResult.getPlayUrl().isBlank()) {
                    log.error("调用QQ音乐接口获取歌曲[{}]信息失败，返回结果为空", id);
                    throw new RuntimeException("获取歌曲播放链接失败，请稍后重试");
                }
                // 3.4 组装Music实体，执行入库（仅存统计信息，不存url）
                Music music = Music.builder()
                        .songid(id)
                        .name(songUrlResult.getSongName())
                        .singer(songUrlResult.getSinger())
                        .build();
                musicMapper.insert(music);
                log.debug("歌曲[{}]基础信息已成功入库（id:{}, 名称:{}, 歌手:{}）", id, music.getSongid(), music.getName(), music.getSinger());
            }
            redisUtils.set(songExistRedisKey, "1", 30L, TimeUnit.DAYS);
            log.debug("歌曲[{}]入库标记已写入Redis，Key=[{}]，有效期30天", id, songExistRedisKey);
        }

        // 4. 所有请求统一获取实时播放URL（缓存优先，无则网络请求，保证URL有效性）
        if (redisUtils.exists(songUrlRedisKey)) {
            String urlJson = redisUtils.get(songUrlRedisKey);
            songUrlResult = JSON.parseObject(urlJson, SongUrlResult.class);
            log.debug("从Redis获取歌曲[{}]播放链接成功，Key=[{}]", id, songUrlRedisKey);
        } else {
            // 若步骤3未执行网络请求（已入库），则单独请求URL
            if (songUrlResult == null) {
                log.debug("Redis无歌曲[{}]链接缓存，发起网络请求获取实时URL", id);
                songUrlResult = songUrl.getPlayUrl(id);
                // 网络结果二次校验
                if (songUrlResult.getPlayUrl() == null || songUrlResult.getPlayUrl().isBlank()) {
                    log.error("调用QQ音乐接口获取歌曲[{}]播放链接失败，返回结果为空", id);
                    throw new RuntimeException("获取歌曲播放链接失败，请稍后重试");
                }
            }
            // 回写Redis链接缓存，24小时有效期
            String urlJson = JSON.toJSONString(songUrlResult);
            redisUtils.set(songUrlRedisKey, urlJson, SONG_URL_EXPIRE_HOURS, TimeUnit.HOURS);
            log.debug("歌曲[{}]实时播放链接已回写Redis，Key=[{}]，有效期24小时", id, songUrlRedisKey);
        }

        return songUrlResult;
    }
    @Override
    public UserDetailResult getUserDetail(String username) {
        // 1. 入参校验
        if (username == null || username.isBlank()) {
            log.error("获取用户详情失败：用户名不能为空或空白，方法:getUserDetail");
            throw new IllegalArgumentException("用户名不能为空");
        }

        // 2. 调用通用方法获取用户QQ号（与歌单、后续其他业务复用）
        String qqNumber = getQqNumberByUsername(username);

        // 3. 调用QQ音乐接口根据QQ号获取用户详情（QQ号作为用户唯一标识）
        log.info("调用QQ音乐用户详情接口，用户[{}]，QQ号=[{}]", username, qqNumber);
        UserDetailResult userDetailResult = userDetail.getUserDetail(qqNumber);


        log.info("获取用户[{}]详情成功，QQ号=[{}]", username, qqNumber);
        return userDetailResult;
    }
    @Override
    public boolean addMusicToList(Music music) {
        musicList.add(music);
        log.debug("新加入{},当前列表{}",music,musicList);
        return true;
    }

    @Override
    public boolean deleteMusicFromList(int musicNo) {
        // 合法性校验：编号需≥1、≤当前总数量，避免索引越界
        if (musicNo < 1 || musicNo > musicList.size()) {
            return false;
        }
        log.debug("移除{}",musicList.get(musicNo-1));
        musicList.remove(musicNo - 1);
        log.debug("当前列表{}",musicList);
        return true;
    }

    @Override
    public boolean nextMusic() {
        if (musicList.isEmpty())
            return false;
        // 只剩一首歌时，清空列表并停止播放
        if (musicList.size() == 1) {
            musicList.clear();
            currentMusic = new Music();
            currentTime = 0;
            log.debug("最后一首歌已移除，列表已清空");
            return false;
        }
        deleteMusicFromList(1);
        currentMusic=musicList.get(0);
        currentTime=0;
        log.debug("切歌为{},当前列表{}",currentMusic,musicList);
        return true;
    }

    @Override
    public boolean topMusic(int index) {
        if (index < 1 || index > musicList.size()) {
            return false;
        }
        Music topMusic = musicList.remove(index - 1);
        // 插入到第2位（索引1），不影响正在播放的第1位
        if (musicList.size() >= 1) {
            musicList.add(1, topMusic);
        } else {
            musicList.add(topMusic);
        }
        log.debug("置顶歌曲为{},当前列表{}", topMusic, musicList);
        return true;
    }

    public String getQqNumberByUsername(String username) {
        // 1. 构建Redis Key
        String userQqRedisKey = REDIS_USER_QQ_KEY + username;
        String qqNumber;

        // 2. Redis优先查询
        if (redisUtils.exists(userQqRedisKey)) {
            qqNumber = redisUtils.get(userQqRedisKey);
            log.debug("从Redis获取用户[{}]的QQ号成功，Key=[{}]，QQ=[{}]", username, userQqRedisKey, qqNumber);
        } else {
            // 3. 数据库兜底查询（项目通用QueryWrapper写法）
            log.debug("Redis中无用户[{}]的QQ号映射，从数据库查询，Key=[{}]", username, userQqRedisKey);
            QueryWrapper<User> queryWrapper = new QueryWrapper<User>()
                    .eq("username", username)
                    .eq("is_delete", 0);
            User user = userMapper.selectOne(queryWrapper);

            // 4. 结果校验：无QQ号直接抛异常
            if (user == null || user.getQq() == null || user.getQq().isBlank()) {
                log.error("数据库中未查询到用户[{}]绑定的QQ号", username);
                throw new RuntimeException("用户未绑定QQ号，无法执行该操作");
            }
            qqNumber = user.getQq();

            // 5. 回写Redis并设置7天有效期
            redisUtils.set(userQqRedisKey, qqNumber, USER_QQ_EXPIRE_DAYS, TimeUnit.DAYS);
            log.debug("用户[{}]的QQ号[{}]已回写Redis，Key=[{}]，有效期7天", username, qqNumber, userQqRedisKey);
        }

        return qqNumber;
    }

    // ==================== 私有工具方法：校验搜索类型是否合法 ====================
    private boolean isValidSearchType(Integer t) {
        return t == 0 || t == 2 || t == 7 || t == 8 || t == 9 || t == 12;
    }
}