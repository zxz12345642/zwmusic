<template>
  <div class="mb-4">
    <div class="flex gap-2 mb-3">
      <div class="relative flex-1">
        <span class="absolute left-3 top-1/2 -translate-y-1/2 text-sm select-none">🔍</span>
        <input v-model="searchKey" type="text" placeholder="搜索你喜欢的歌曲..." class="w-full pl-9 pr-4 py-2.5 bg-white border-2 border-fuchsia-200 rounded-2xl text-sm text-fuchsia-700 placeholder-fuchsia-300 focus:outline-none focus:border-fuchsia-400 focus:ring-2 focus:ring-fuchsia-300/50 transition-all" @keyup.enter="handleSearch" />
      </div>
      <button class="bunny-btn px-5 py-2.5 bg-gradient-to-r from-fuchsia-400 to-pink-400 hover:from-fuchsia-500 hover:to-pink-500 text-white text-sm font-semibold rounded-2xl shadow-md shadow-fuchsia-300/40 transition-all duration-200 active:scale-95 flex items-center gap-1" @click="handleSearch">🎵 搜索</button>
    </div>

    <div v-if="songList.length > 0" class="space-y-1.5 max-h-64 overflow-y-auto scrollbar-thin">
      <div v-for="(song, index) in songList" :key="song.songmid || song.songid || index" class="flex items-center justify-between px-4 py-2.5 bg-fuchsia-100/50 rounded-2xl hover:bg-fuchsia-200/60 transition-all cursor-pointer group border border-fuchsia-100" @click="handleAdd(song, $event)">
        <div class="flex items-center gap-2 min-w-0">
          <span class="text-xs text-fuchsia-400 shrink-0">🎵</span>
          <div class="min-w-0"><p class="text-sm text-fuchsia-600 truncate">{{ song.songName }}</p><p class="text-xs text-fuchsia-400 mt-0.5">{{ song.singerName }}</p></div>
        </div>
        <button
          class="bunny-btn add-btn ml-2 px-3 py-1.5 text-[11px] font-medium text-white bg-gradient-to-r from-fuchsia-400 to-pink-400 hover:from-fuchsia-500 hover:to-pink-500 rounded-2xl shadow-sm shrink-0 opacity-0 group-hover:opacity-100 transition-all active:scale-95 relative"
          :class="{ sparkling: sparkleBtns.has(song.songmid || song.songid || index) }"
          @click.stop="handleAdd(song, $event)"
        >
          点歌
          <span v-if="sparkleBtns.has(song.songmid || song.songid || index)" class="sparkle-ring"></span>
        </button>
      </div>
    </div>
    <div v-else class="text-center py-5">
      <svg viewBox="0 0 40 36" class="w-10 h-9 mx-auto mb-1.5">
        <ellipse cx="20" cy="14" rx="16" ry="12" fill="#F4A0C0"/>
        <ellipse cx="8" cy="1" rx="5" ry="9" fill="#F4A0C0" transform="rotate(-8 8 1)"/>
        <ellipse cx="31" cy="8" rx="5" ry="9" fill="#F4A0C0" transform="rotate(28 31 8)"/>
        <ellipse cx="19" cy="21" rx="13" ry="11" fill="white"/>
        <ellipse cx="14" cy="20" rx="1" ry="1.5" fill="#3A2530"/>
        <ellipse cx="24" cy="20" rx="1" ry="1.5" fill="#3A2530"/>
        <ellipse cx="19" cy="24" rx="1.4" ry="1" fill="#F8C840"/>
      </svg>
      <span class="text-xs text-fuchsia-400">{{ statusText }}</span>
    </div>
  </div>
</template>

<script setup>
import { ref } from "vue";
import { search } from "@/api/music";
import { useWsStore } from "@/stores/websocket";
import { useUserStore } from "@/stores/user";

const searchKey = ref("");
const songList = ref([]);
const statusText = ref("🎀 来搜一首 My Melody 喜欢的歌吧 ~");
const sparkleBtns = ref(new Set());

const handleSearch = async () => {
  if (!searchKey.value.trim()) return;
  try {
    statusText.value = "🔍 搜索中...";
    const response = await search({ key: searchKey.value, t: 0 });
    if (response.data) { songList.value = Array.isArray(response.data) ? response.data : (response.data.list || response.data.songs || response.data.records || []); statusText.value = songList.value.length > 0 ? "" : "🌸 没有找到相关歌曲 ~"; }
    else { songList.value = []; statusText.value = "服务器返回空数据"; }
  } catch (error) { songList.value = []; statusText.value = "搜索失败: " + (error.message || "未知错误"); }
};

const handleAdd = (song, event) => {
  const ws = useWsStore().getWsInstance("musicws");
  if (!ws) { statusText.value = "WebSocket 未连接，请重新登录"; return; }
  ws.sendMessage({ type: "add", timeStamp: Date.now(), sender: useUserStore().getUsername, music: { songid: song.songmid || song.songid, name: song.songName, singer: song.singerName } });

  const key = song.songmid || song.songid || (songList.value.indexOf(song));
  sparkleBtns.value = new Set([...sparkleBtns.value, key]);
  setTimeout(() => {
    const s = new Set(sparkleBtns.value);
    s.delete(key);
    sparkleBtns.value = s;
  }, 1000);
};
</script>

<style scoped>
.scrollbar-thin::-webkit-scrollbar { width: 5px; }
.scrollbar-thin::-webkit-scrollbar-track { background: transparent; }
.scrollbar-thin::-webkit-scrollbar-thumb { background: #F0B8D0; border-radius: 3px; }

.add-btn { position: relative; overflow: visible; }
.add-btn.sparkling { animation: btn-sparkle 1s ease-out; }
.sparkle-ring { position: absolute; inset: -4px; border-radius: 18px; border: 2px solid #FCD8E8; animation: ring-pop 1s ease-out forwards; pointer-events: none; }
@keyframes ring-pop { 0% { transform: scale(0.8); opacity: 1; } 50% { transform: scale(1.3); opacity: 0.5; } 100% { transform: scale(1.5); opacity: 0; } }
@keyframes btn-sparkle { 0% { transform: scale(1); } 30% { transform: scale(1.12); box-shadow: 0 0 20px rgba(244, 160, 192, 0.6); } 100% { transform: scale(1); box-shadow: 0 0 0 rgba(244, 160, 192, 0); } }
</style>
