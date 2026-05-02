<template>
  <div class="music-panel bg-white/85 backdrop-blur-sm rounded-[2rem] shadow-xl shadow-fuchsia-300/30 p-5 border-2 border-fuchsia-200/50 relative">
    <div class="absolute -top-0.5 left-4 right-4 h-1 bg-gradient-to-r from-fuchsia-300 via-pink-300 to-fuchsia-300 rounded-full opacity-60"></div>

    <!-- Sanrio美乐蒂头像装饰 -->
    <div class="flex items-center justify-center -mt-9 mb-3">
      <svg viewBox="0 0 70 62" class="w-11 h-10 drop-shadow-lg">
        <ellipse cx="35" cy="24" rx="26" ry="21" fill="#F4A0C0" stroke="#E887A8" stroke-width="0.7"/>
        <ellipse cx="17" cy="4" rx="8" ry="15" fill="#F4A0C0" stroke="#E887A8" stroke-width="0.5" transform="rotate(-8 17 4)"/>
        <ellipse cx="17" cy="4" rx="5" ry="11" fill="#FCD8E8" transform="rotate(-8 17 4)"/>
        <ellipse cx="53" cy="14" rx="8" ry="14" fill="#F4A0C0" stroke="#E887A8" stroke-width="0.5" transform="rotate(30 53 14)"/>
        <ellipse cx="53" cy="14" rx="5" ry="10" fill="#FCD8E8" transform="rotate(30 53 14)"/>
        <ellipse cx="33" cy="35" rx="20" ry="17" fill="white" stroke="#F0D0E0" stroke-width="0.5"/>
        <ellipse cx="27" cy="34" rx="1.8" ry="2.5" fill="#3A2530"/>
        <ellipse cx="40" cy="34" rx="1.8" ry="2.5" fill="#3A2530"/>
        <circle cx="28" cy="33" r="0.6" fill="white"/>
        <circle cx="41" cy="33" r="0.6" fill="white"/>
        <ellipse cx="33.5" cy="40" rx="2.2" ry="1.7" fill="#F8C840"/>
        <ellipse cx="21" cy="39" rx="4" ry="2.5" fill="#FCC8D8" opacity="0.5"/>
        <ellipse cx="46" cy="39" rx="4" ry="2.5" fill="#FCC8D8" opacity="0.5"/>
        <g transform="translate(46, 18)">
          <path d="M-6,2.5 Q-6,-7 0,0 Q6,-7 6,2.5 Q6,10 0,4.5 Q-6,10 -6,2.5Z" fill="#E887A8" stroke="#D87090" stroke-width="0.4"/>
          <circle cx="0" cy="2" r="2" fill="#D87090"/>
        </g>
      </svg>
    </div>

    <!-- 标题 -->
    <div class="flex items-center justify-between mb-4">
      <div class="flex items-center gap-1.5">
        <span class="text-lg">🎵</span>
        <h2 class="text-sm font-semibold text-fuchsia-500 tracking-wider">My Melody 音乐盒</h2>
        <div class="flex gap-0.5 ml-1">
          <div class="w-1.5 h-1.5 rounded-full bg-fuchsia-300"></div>
          <div class="w-1.5 h-1.5 rounded-full bg-pink-300"></div>
          <div class="w-1.5 h-1.5 rounded-full bg-purple-300"></div>
        </div>
      </div>
      <div class="flex gap-1.5">
        <button class="bunny-btn px-3 py-1.5 text-[11px] font-medium text-fuchsia-500 bg-fuchsia-100 hover:bg-fuchsia-200 rounded-2xl transition-all border border-fuchsia-200" @click="handleUserDetail">🎀 我的歌单</button>
        <button class="bunny-btn px-3 py-1.5 text-[11px] font-medium text-fuchsia-500 bg-fuchsia-100 hover:bg-fuchsia-200 rounded-2xl transition-all border border-fuchsia-200" @click="showPlayList = !showPlayList">{{ showPlayList ? '📋 隐藏列表' : '📋 播放列表' }}</button>
      </div>
    </div>

    <!-- 当前播放 -->
    <div v-if="currentMusic" class="bg-fuchsia-100/50 rounded-2xl p-4 mb-4 border-2 border-fuchsia-200/60">
      <div class="text-center mb-3">
        <p class="text-sm font-semibold text-fuchsia-600 truncate max-w-[200px] mx-auto">{{ currentMusic.name }}</p>
        <p class="text-xs text-fuchsia-400">{{ currentMusic.singer }}</p>
      </div>
      <div v-if="duration > 0" class="mb-3">
        <input type="range" :min="0" :max="duration" :value="currentTime" class="w-full h-1.5 rounded-full appearance-none bg-fuchsia-200 cursor-pointer accent-fuchsia-400 range-pink" @change="handleSeek($event.target.value)" />
        <div class="flex justify-between text-[10px] text-fuchsia-400 mt-1">
          <span>🎵 {{ formatTime(currentTime) }}</span>
          <span>{{ formatTime(duration) }} 🎵</span>
        </div>
      </div>
      <div class="flex justify-center gap-3">
        <button class="bunny-btn px-6 py-2.5 bg-gradient-to-r from-fuchsia-400 to-pink-400 hover:from-fuchsia-500 hover:to-pink-500 text-white text-sm font-semibold rounded-2xl shadow-md shadow-fuchsia-300/40 transition-all duration-200 hover:shadow-lg active:scale-[0.98]" @click="handlePlayPause">{{ isPlaying ? '⏸ 暂停' : '▶ 播放' }}</button>
        <button class="bunny-btn px-6 py-2.5 bg-gradient-to-r from-purple-400 to-fuchsia-400 hover:from-purple-500 hover:to-fuchsia-500 text-white text-sm font-semibold rounded-2xl shadow-md shadow-purple-300/40 transition-all duration-200 hover:shadow-lg active:scale-[0.98]" @click="handleNext">⏭ 切歌</button>
      </div>
    </div>

    <div v-else class="bg-fuchsia-100/50 rounded-2xl p-6 mb-4 border-2 border-dashed border-fuchsia-200/60 text-center">
      <svg viewBox="0 0 50 42" class="w-12 h-10 mx-auto mb-2">
        <ellipse cx="25" cy="18" rx="20" ry="16" fill="#F4A0C0" stroke="#E887A8" stroke-width="0.5"/>
        <ellipse cx="11" cy="2" rx="6" ry="11" fill="#F4A0C0" stroke="#E887A8" stroke-width="0.4" transform="rotate(-8 11 2)"/>
        <ellipse cx="38" cy="10" rx="6" ry="10" fill="#F4A0C0" stroke="#E887A8" stroke-width="0.4" transform="rotate(30 38 10)"/>
        <ellipse cx="24" cy="26" rx="16" ry="13" fill="white" stroke="#F0D0E0" stroke-width="0.4"/>
        <ellipse cx="19" cy="25" rx="1.3" ry="2" fill="#3A2530"/>
        <ellipse cx="30" cy="25" rx="1.3" ry="2" fill="#3A2530"/>
        <ellipse cx="24.5" cy="30" rx="1.8" ry="1.3" fill="#F8C840"/>
      </svg>
      <p class="text-sm text-fuchsia-400">♡ My Melody 在等歌呢 ~ 搜索点歌吧 ♡</p>
    </div>

    <MusicList />
    <Lyric v-if="Object.keys(currentLyric).length > 0" :lyricMap="currentLyric" :transMap="currentTransLyric" :currentTime="currentTime" :songName="currentMusic?.name || ''" :singer="currentMusic?.singer || ''" />

    <!-- 弹窗们 keep same Teleports -->
    <Teleport to="body">
      <div v-if="showUserPlaylists" class="modal-overlay" @click.self="showUserPlaylists = false">
        <div class="modal-card w-full max-w-sm border-2 border-fuchsia-200">
          <div class="flex items-center justify-between px-5 py-3 border-b-2 border-fuchsia-100">
            <div class="flex items-center gap-2"><span class="text-base">🐰</span><h3 class="text-sm font-semibold text-fuchsia-500">我的歌单</h3><span class="text-xs text-fuchsia-300">🎀</span></div>
            <button class="text-xl text-fuchsia-300 hover:text-fuchsia-500 transition-all" @click="showUserPlaylists = false">×</button>
          </div>
          <div class="overflow-y-auto max-h-80 p-2 scrollbar-thin">
            <div v-if="userPlaylists.length > 0">
              <div v-for="pl in userPlaylists" :key="pl.dissId" class="flex justify-between items-center px-4 py-3 rounded-2xl hover:bg-fuchsia-100 cursor-pointer transition-all" @click="handleLoadPlaylist(pl)">
                <div class="flex items-center gap-2 min-w-0"><span class="text-sm shrink-0">🎵</span><span class="text-sm text-fuchsia-600 truncate">{{ pl.title || pl.name || pl.dissId }}</span></div>
                <span v-if="pl.count !== undefined" class="text-[11px] text-fuchsia-400 ml-2 shrink-0 bg-fuchsia-100 px-2 py-0.5 rounded-full">{{ pl.count }}首</span>
              </div>
            </div>
            <div v-else class="text-center py-10"><span class="text-2xl block mb-2">🐰</span><span class="text-sm text-fuchsia-400">{{ userPlaylistStatus }}</span></div>
          </div>
        </div>
      </div>
    </Teleport>
    <Teleport to="body">
      <div v-if="showPlaylistSongs" class="modal-overlay" @click.self="showPlaylistSongs = false">
        <div class="modal-card w-full max-w-sm border-2 border-fuchsia-200">
          <div class="flex items-center justify-between px-5 py-3 border-b-2 border-fuchsia-100">
            <div class="flex items-center gap-2 min-w-0"><span class="text-sm shrink-0">🎀</span><h3 class="text-sm font-semibold text-fuchsia-500 truncate">{{ currentPlaylistName }}</h3></div>
            <button class="text-xl text-fuchsia-300 hover:text-fuchsia-500 transition-all" @click="showPlaylistSongs = false">×</button>
          </div>
          <div class="overflow-y-auto max-h-80 p-2 scrollbar-thin">
            <div v-for="song in playlistSongs" :key="song.songId || song.songmid || song.songid" class="flex items-center justify-between px-4 py-3 rounded-2xl hover:bg-fuchsia-100 transition-all group">
              <div class="min-w-0"><p class="text-sm text-fuchsia-600 truncate">{{ song.songName || song.name || song.songname }}</p><p class="text-xs text-fuchsia-400 mt-0.5">{{ song.singerName || song.singer || song.singername }}</p></div>
              <button class="bunny-btn ml-2 px-3 py-1.5 text-[11px] font-medium text-white bg-gradient-to-r from-fuchsia-400 to-pink-400 hover:from-fuchsia-500 hover:to-pink-500 rounded-2xl shadow-sm shadow-fuchsia-300/40 transition-all active:scale-95 shrink-0 opacity-0 group-hover:opacity-100" @click="handleAddPlaylistSong(song)">🎵 点歌</button>
            </div>
            <div v-if="playlistSongs.length === 0" class="text-center py-10"><span class="text-2xl block mb-2">🐰</span><span class="text-sm text-fuchsia-400">暂无歌曲</span></div>
          </div>
        </div>
      </div>
    </Teleport>
    <Teleport to="body">
      <div v-if="showPlayList" class="modal-overlay" @click.self="showPlayList = false">
        <PlayList :playList="playList" :currentIndex="currentIndex" @play="handlePlayFromList" @close="showPlayList = false" @top="handleTop" @delete="handleDelete" @next="handleNext" />
      </div>
    </Teleport>

    <!-- 点歌气泡提示 -->
    <Teleport to="body">
      <div class="toast-area">
        <div v-for="t in toasts" :key="t.id" class="toast-bubble">
          <span class="toast-sparkles">
            <span v-for="s in t.sparkles" :key="s.i" class="sparkle-dot" :style="{ left: s.x + '%', top: s.y + '%', animationDelay: s.d + 's', fontSize: s.z + 'px' }">✨</span>
          </span>
          <span class="toast-icon">{{ t.icon }}</span>
          <span class="toast-msg">{{ t.msg }}</span>
        </div>
      </div>
    </Teleport>
  </div>
</template>

<script setup>
import { ref, watch, onUnmounted } from "vue";
import { Howl } from "howler";
import MusicList from "./MusicList.vue";
import PlayList from "./PlayList.vue";
import Lyric from "./Lyric.vue";
import { getLyric, userDetail, playList as loadPlayListApi } from "@/api/music";
import { useWsStore } from "@/stores/websocket";
import { useUserStore } from "@/stores/user";

const wsStore = useWsStore();
const userStore = useUserStore();

const playList = ref([]);
const currentIndex = ref(-1);
const currentMusic = ref(null);
const isPlaying = ref(false);
const showPlayList = ref(false);
const currentTime = ref(0);
const duration = ref(0);
const currentLyric = ref({});
const currentTransLyric = ref({});
const showUserPlaylists = ref(false);
const userPlaylists = ref([]);
const userPlaylistStatus = ref("加载中...");
const showPlaylistSongs = ref(false);
const playlistSongs = ref([]);
const currentPlaylistName = ref("");
const toasts = ref([]);
let toastId = 0;

const toastMsgs = [
  { icon: "🐰", msg: "点歌成功！My Melody 也好喜欢这首歌~" },
  { icon: "🌸", msg: "已加入播放列表！一起享受吧~" },
  { icon: "💝", msg: "歌单+1！Melody 开心得直点头~" },
  { icon: "🎀", msg: "好听的歌！Melody 的耳朵竖起来了~" },
  { icon: "💕", msg: "切歌精灵收到！马上为你安排~" },
  { icon: "✨", msg: "魔法点歌成功！闪闪发光中~" },
  { icon: "🩷", msg: "甜蜜音符已送达！Melody 在跳舞~" },
  { icon: "🌟", msg: "歌曲已捕获！藏进 Melody 的音乐盒~" },
];

const playDingSound = () => {
  try {
    const ctx = new AudioContext();
    const o = ctx.createOscillator();
    const g = ctx.createGain();
    o.connect(g);
    g.connect(ctx.destination);
    o.type = "sine";
    o.frequency.setValueAtTime(880, ctx.currentTime);
    o.frequency.exponentialRampToValueAtTime(1320, ctx.currentTime + 0.06);
    o.frequency.exponentialRampToValueAtTime(1100, ctx.currentTime + 0.12);
    g.gain.setValueAtTime(0.25, ctx.currentTime);
    g.gain.exponentialRampToValueAtTime(0.01, ctx.currentTime + 0.25);
    o.start(ctx.currentTime);
    o.stop(ctx.currentTime + 0.25);
  } catch (e) { /* ignore */ }
};

const showToast = (songName) => {
  if (!songName) return;
  const r = toastMsgs[Math.floor(Math.random() * toastMsgs.length)];
  const id = ++toastId;
  const sparkles = Array.from({ length: 8 }, (_, i) => ({
    i,
    x: Math.random() * 70 + 15,
    y: Math.random() * 50 + 25,
    d: Math.random() * 0.6,
    z: 8 + Math.random() * 8,
  }));
  toasts.value.push({ id, icon: r.icon, msg: `${r.msg} (${songName})`, sparkles });
  setTimeout(() => { toasts.value = toasts.value.filter((t) => t.id !== id); }, 2800);
};

let currentHowl = null;
let currentHowlSongId = null;

const playAudio = (url, startTime = 0) => {
  if (!url) return;
  stopAudio();
  let firstPlay = true;
  currentHowl = new Howl({
    src: [url], html5: true, volume: 1,
    onplay: () => {
      isPlaying.value = true;
      duration.value = currentHowl?.duration() || 0;
      if (firstPlay && startTime > 0 && currentHowl) {
        firstPlay = false;
        currentHowl.seek(startTime);
        currentTime.value = startTime;
        if (currentHowl._sounds) {
          for (const s of currentHowl._sounds) s._ended = false;
        }
        currentHowl.play();
        return;
      }
      firstPlay = false;
      updateTime();
    },
    onpause: () => { isPlaying.value = false; },
    onend: () => { isPlaying.value = false; currentTime.value = 0; sendWs("next"); },
    onload: () => { duration.value = currentHowl?.duration() || 0; },
  });
  currentHowl.play();
};

let timeTimer = null;
let syncPlayTimer = null;

const resumeHowl = () => {
  if (!currentHowl) return;
  currentHowl.play();
  isPlaying.value = true;
  updateTime();
};

const syncPlayAudio = (url, startTime, serverTimeStamp) => {
  if (!url) return;
  const delay = serverTimeStamp ? serverTimeStamp - Date.now() : 0;
  clearTimeout(syncPlayTimer);
  if (delay > 0) {
    syncPlayTimer = setTimeout(() => { playAudio(url, startTime); }, delay);
  } else {
    playAudio(url, startTime);
  }
};

const updateTime = () => { clearInterval(timeTimer); timeTimer = setInterval(() => { if (currentHowl && currentHowl.playing()) { currentTime.value = currentHowl.seek(); } }, 200); };

const stopAudio = () => { clearInterval(timeTimer); clearTimeout(syncPlayTimer); if (currentHowl) { currentHowl.unload(); currentHowl = null; currentHowlSongId = null; } };
onUnmounted(() => { clearInterval(timeTimer); clearTimeout(syncPlayTimer); if (currentHowl) { currentHowl.unload(); currentHowl = null; } });

const CACHE_TTL = 5 * 60 * 1000;

const cacheGet = (key) => {
  try {
    const raw = localStorage.getItem(`zwmusic_${key}`);
    if (!raw) return null;
    const { data, ts } = JSON.parse(raw);
    if (Date.now() - ts > CACHE_TTL) { localStorage.removeItem(`zwmusic_${key}`); return null; }
    return data;
  } catch { return null; }
};

const cacheSet = (key, data) => {
  try { localStorage.setItem(`zwmusic_${key}`, JSON.stringify({ data, ts: Date.now() })); } catch { /* quota exceeded */ }
};

const handleUserDetail = async () => {
  showUserPlaylists.value = true;
  const cacheKey = `playlists_${userStore.getUsername}`;
  const cached = cacheGet(cacheKey);
  if (cached) {
    userPlaylists.value = cached;
    userPlaylistStatus.value = cached.length > 0 ? "" : "暂无歌单";
    return;
  }
  userPlaylistStatus.value = "加载中...";
  try {
    const response = await userDetail(userStore.getUsername);
    if (response.data) { const list = response.data.songLists || []; userPlaylists.value = list; userPlaylistStatus.value = list.length > 0 ? "" : "暂无歌单"; cacheSet(cacheKey, list); }
    else { userPlaylists.value = []; userPlaylistStatus.value = "暂无歌单"; }
  } catch (error) { userPlaylists.value = []; userPlaylistStatus.value = "获取失败: " + (error.message || "未知错误"); }
};

const handleLoadPlaylist = async (pl) => {
  const playListId = pl.dissId; if (!playListId) return;
  const cacheKey = `plsongs_${userStore.getUsername}_${playListId}`;
  const cached = cacheGet(cacheKey);
  if (cached) {
    playlistSongs.value = cached;
    currentPlaylistName.value = pl.title || pl.name || "";
    showPlaylistSongs.value = true;
    return;
  }
  try {
    const response = await loadPlayListApi(userStore.getUsername, playListId);
    if (response.data) {
      const songs = response.data.songList || response.data.songs || response.data.list || [];
      playlistSongs.value = songs;
      currentPlaylistName.value = pl.title || pl.name || "";
      showPlaylistSongs.value = true;
      cacheSet(cacheKey, songs);
    }
  } catch (error) { console.error("加载歌单失败:", error); }
};

const handleAddPlaylistSong = (song) => {
  const ws = getMusicWs(); if (!ws) return;
  ws.sendMessage({ type: "add", timeStamp: Date.now(), sender: userStore.getUsername, music: { songid: song.songId || song.songmid || song.songid || song.id, name: song.songName || song.name || song.songname || song.title, singer: song.singerName || song.singer || song.singername || "" } });
};

const getMusicWs = () => wsStore.getWsInstance("musicws");
const sendWs = (type, extra = {}) => { const ws = getMusicWs(); if (!ws) return; ws.sendMessage({ type, timeStamp: Date.now(), sender: userStore.getUsername, ...extra }); };

const handleMessage = (msg) => {
  switch (msg.type) {
    case "sync_playlist":
      if (msg.musicList && Array.isArray(msg.musicList)) playList.value = msg.musicList.map((m) => ({ songid: m.songid, name: m.name, singer: m.singer }));
      if (msg.currentMusic && msg.currentMusic.songid) currentMusic.value = { songid: msg.currentMusic.songid, name: msg.currentMusic.name, singer: msg.currentMusic.singer };
      else if (playList.value.length > 0) currentMusic.value = { ...playList.value[0] };
      if (currentMusic.value) { if (!playList.value.some((s) => s.songid === currentMusic.value.songid)) playList.value.unshift(currentMusic.value); currentIndex.value = playList.value.findIndex((s) => s.songid === currentMusic.value.songid); loadLyric(currentMusic.value.songid); }
      if (msg.currentTime !== null && msg.currentTime !== undefined) currentTime.value = Number(msg.currentTime);
      if (msg.isPlaying && currentMusic.value && msg.url) { currentHowlSongId = currentMusic.value.songid; syncPlayAudio(msg.url, currentTime.value, msg.timeStamp); } else isPlaying.value = false;
      break;
    case "add": if (msg.music) { playList.value.push({ songid: msg.music.songid, name: msg.music.name, singer: msg.music.singer }); if (playList.value.length === 1) sendWs("play", { index: 0, music: playList.value[0] }); showToast(msg.music.name); playDingSound(); } break;
    case "top": if (msg.music) { const sid = msg.music.songid; const idx = playList.value.findIndex((s) => s.songid === sid); if (idx >= 1) { const [item] = playList.value.splice(idx, 1); playList.value.splice(1, 0, item); currentIndex.value = playList.value.findIndex((s) => s.songid === currentMusic.value?.songid); } } break;
    case "delete":
      if (msg.music) {
        const songid = msg.music.songid; const idx = playList.value.findIndex((s) => s.songid === songid);
        if (idx >= 0) { playList.value.splice(idx, 1); if (currentIndex.value === idx) { stopAudio(); if (playList.value.length === 0) { currentMusic.value = null; currentIndex.value = -1; isPlaying.value = false; } else if (msg.sender === userStore.getUsername) { const ni = idx < playList.value.length ? idx : 0; const ns = playList.value[ni]; currentMusic.value = ns; currentIndex.value = ni; currentTime.value = 0; duration.value = 0; loadLyric(ns.songid); sendWs("play", { index: ni, music: ns }); } } else if (currentIndex.value > idx) currentIndex.value--; }
      } else if (msg.index !== null && msg.index !== undefined) {
        const idx = msg.index - 1; if (idx >= 0 && idx < playList.value.length) { playList.value.splice(idx, 1); if (currentIndex.value === idx) { stopAudio(); if (playList.value.length === 0) { currentMusic.value = null; currentIndex.value = -1; isPlaying.value = false; } else if (msg.sender === userStore.getUsername) { const ni = idx < playList.value.length ? idx : 0; const ns = playList.value[ni]; currentMusic.value = ns; currentIndex.value = ni; currentTime.value = 0; duration.value = 0; loadLyric(ns.songid); sendWs("play", { index: ni, music: ns }); } } else if (currentIndex.value > idx) currentIndex.value--; }
      }
      break;
    case "next":
      if (currentIndex.value >= 0 && currentIndex.value < playList.value.length) playList.value.splice(currentIndex.value, 1);
      if (msg.music && msg.music.songid) { stopAudio(); currentMusic.value = msg.music; currentIndex.value = playList.value.findIndex((s) => s.songid === msg.music.songid); currentTime.value = 0; duration.value = 0; loadLyric(msg.music.songid); if (msg.url) { currentHowlSongId = msg.music.songid; syncPlayAudio(msg.url, 0, msg.timeStamp); } }
      else { if (playList.value.length === 0) { stopAudio(); currentMusic.value = null; currentIndex.value = -1; isPlaying.value = false; return; } if (currentIndex.value >= playList.value.length) currentIndex.value = 0; const ns = playList.value[currentIndex.value]; if (ns) { stopAudio(); currentMusic.value = ns; currentTime.value = 0; duration.value = 0; loadLyric(ns.songid); sendWs("play", { index: currentIndex.value, music: ns }); } }
      break;
    case "play": if (msg.music) { const sameSong = currentHowlSongId === msg.music.songid; currentMusic.value = msg.music; currentIndex.value = playList.value.findIndex((s) => s.songid === msg.music.songid); if (currentIndex.value < 0) { playList.value.push({ songid: msg.music.songid, name: msg.music.name, singer: msg.music.singer }); currentIndex.value = playList.value.length - 1; } currentTime.value = msg.time ?? currentTime.value; if (msg.url) { if (sameSong) { resumeHowl(); } else { currentHowlSongId = msg.music.songid; loadLyric(msg.music.songid); syncPlayAudio(msg.url, currentTime.value, msg.timeStamp); } } } break;
    case "pause": isPlaying.value = false; if (currentHowl) currentHowl.pause(); if (msg.music) { currentMusic.value = msg.music; currentIndex.value = playList.value.findIndex((s) => s.songid === msg.music.songid); currentTime.value = msg.time ?? 0; loadLyric(msg.music.songid); } break;
    case "jump": if (msg.time !== null && msg.time !== undefined) { currentTime.value = msg.time; if (currentHowl) { currentHowl.seek(msg.time); if (currentHowl._sounds) { for (const s of currentHowl._sounds) s._ended = false; } updateTime(); } } break;
  }
};

const loadLyric = async (songId) => { if (!songId) return; currentLyric.value = {}; currentTransLyric.value = {}; try { const r = await getLyric(songId); if (r.data) { currentLyric.value = r.data.lyricMap || {}; currentTransLyric.value = r.data.transMap || {}; } } catch (e) { console.error("获取歌词失败:", e); } };
const handlePlayPause = () => { if (isPlaying.value) sendWs("pause", { time: currentTime.value }); else sendWs("play", { music: currentMusic.value, time: currentTime.value }); };
const handleNext = () => sendWs("next");
const handleTop = (s, i) => sendWs("top", { index: i + 1, music: { songid: s.songid, name: s.name, singer: s.singer } });
const handleDelete = (s, i) => sendWs("delete", { index: i + 1, music: { songid: s.songid, name: s.name, singer: s.singer } });
const handlePlayFromList = (s, i) => sendWs("play", { index: i, music: { songid: s.songid, name: s.name, singer: s.singer } });
const handleSeek = (v) => sendWs("jump", { time: Number(v) });
const formatTime = (s) => { const m = Math.floor(s / 60); const sec = Math.floor(s % 60); return `${m}:${sec.toString().padStart(2, "0")}`; };

let lastProcessedIndex = -1;
watch(() => wsStore.musicMessagesReceive, (messages) => { if (!messages || messages.length === 0) return; const n = messages.slice(lastProcessedIndex + 1); lastProcessedIndex = messages.length - 1; n.forEach((m) => handleMessage(m)); }, { immediate: true, deep: true });
</script>

<style scoped>
.music-panel { min-height: 100%; }
.range-pink { -webkit-appearance: none; appearance: none; height: 6px; border-radius: 3px; background: #F0B8D0; outline: none; }
.range-pink::-webkit-slider-thumb { -webkit-appearance: none; appearance: none; width: 18px; height: 18px; border-radius: 50%; background: #E887A8; cursor: pointer; box-shadow: 0 2px 8px rgba(232, 135, 168, 0.35); }
.modal-overlay { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: rgba(180, 100, 150, 0.15); backdrop-filter: blur(6px); display: flex; justify-content: center; align-items: center; z-index: 1000; padding: 16px; }
.modal-card { background: white; border-radius: 2rem; box-shadow: 0 12px 40px rgba(232, 135, 168, 0.2); display: flex; flex-direction: column; animation: bounce-in 0.25s ease-out; }
@keyframes bounce-in { 0% { opacity: 0; transform: scale(0.92) translateY(8px); } 100% { opacity: 1; transform: scale(1) translateY(0); } }
.scrollbar-thin::-webkit-scrollbar { width: 5px; }
.scrollbar-thin::-webkit-scrollbar-track { background: transparent; }
.scrollbar-thin::-webkit-scrollbar-thumb { background: #F0B8D0; border-radius: 3px; }
.toast-area { position: fixed; top: 20px; left: 50%; transform: translateX(-50%); z-index: 3000; display: flex; flex-direction: column; gap: 8px; pointer-events: none; }
.toast-bubble { position: relative; background: white; border: 2px solid #F4A0C0; border-radius: 20px; padding: 12px 22px; box-shadow: 0 6px 28px rgba(232, 135, 168, 0.3); animation: toast-pop 2.8s ease-out forwards; white-space: nowrap; overflow: visible; }
.toast-icon { margin-right: 6px; font-size: 18px; }
.toast-msg { font-size: 13px; font-weight: 600; color: #D87090; }
.toast-sparkles { position: absolute; inset: 0; pointer-events: none; overflow: visible; }
.sparkle-dot { position: absolute; animation: sparkle-fade 1.2s ease-out forwards; opacity: 0; }
@keyframes toast-pop { 0% { opacity: 0; transform: translateY(-24px) scale(0.75); } 12% { opacity: 1; transform: translateY(0) scale(1.06); } 20% { transform: scale(1); } 70% { opacity: 1; transform: translateY(0); } 100% { opacity: 0; transform: translateY(-18px) scale(0.9); } }
@keyframes sparkle-fade { 0% { opacity: 0; transform: scale(0) rotate(0deg); } 30% { opacity: 1; transform: scale(1.4) rotate(30deg); } 100% { opacity: 0; transform: scale(0.3) rotate(60deg) translateY(-12px); } }
</style>
