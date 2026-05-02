<template>
  <div class="playlist-card w-full max-w-sm border-2 border-fuchsia-200">
    <div class="flex items-center justify-between px-5 py-3 border-b-2 border-fuchsia-100">
      <div class="flex items-center gap-2">
        <!-- 小美乐蒂 -->
        <svg viewBox="0 0 28 24" class="w-5 h-5">
          <ellipse cx="14" cy="10" rx="12" ry="9" fill="#F4A0C0" stroke="#E887A8" stroke-width="0.4"/>
          <ellipse cx="6" cy="0" rx="5" ry="7" fill="#F4A0C0" transform="rotate(-8 6 0)"/>
          <ellipse cx="21" cy="5" rx="4.5" ry="7" fill="#F4A0C0" transform="rotate(28 21 5)"/>
          <ellipse cx="13.5" cy="15" rx="10" ry="8.5" fill="white" stroke="#F0D0E0" stroke-width="0.3"/>
          <ellipse cx="10" cy="14" r="1" ry="1.4" fill="#3A2530"/>
          <ellipse cx="17" cy="14" r="1" ry="1.4" fill="#3A2530"/>
          <ellipse cx="13.5" cy="17" rx="1.2" ry="0.9" fill="#F8C840"/>
          <ellipse cx="7.5" cy="16" rx="2.5" ry="1.5" fill="#FCC8D8" opacity="0.4"/>
          <ellipse cx="19.5" cy="16" rx="2.5" ry="1.5" fill="#FCC8D8" opacity="0.4"/>
          <g transform="translate(20, 7)"><path d="M-3.5,1.2 Q-3.5,-4 0,0 Q3.5,-4 3.5,1.2 Q3.5,5 0,2.5 Q-3.5,5 -3.5,1.2Z" fill="#E887A8"/><circle cx="0" cy="1" r="1.2" fill="#D87090"/></g>
        </svg>
        <h3 class="text-sm font-semibold text-fuchsia-500">播放列表</h3>
        <span class="text-xs text-fuchsia-300">🎀</span>
      </div>
      <button class="text-xl text-fuchsia-300 hover:text-fuchsia-500 transition-all" @click="$emit('close')">×</button>
    </div>

    <div class="overflow-y-auto max-h-72 p-2 scrollbar-thin">
      <div v-for="(song, index) in playList" :key="index" :class="['flex items-center gap-2 px-3 py-2.5 rounded-2xl transition-all group', currentIndex === index ? 'bg-fuchsia-200/70 border border-fuchsia-300' : 'hover:bg-fuchsia-100 border border-transparent']">
        <span :class="['text-sm w-7 h-7 flex items-center justify-center rounded-full shrink-0 font-medium', currentIndex === index ? 'bg-fuchsia-400 text-white' : 'bg-fuchsia-100 text-fuchsia-400']">{{ currentIndex === index ? '♫' : index + 1 }}</span>
        <div class="flex-1 min-w-0 cursor-pointer" @click="$emit('play', song, index)">
          <p :class="['text-sm truncate', currentIndex === index ? 'text-fuchsia-600 font-semibold' : 'text-fuchsia-600']">{{ song.name }}</p>
          <p class="text-xs text-fuchsia-400 truncate">{{ song.singer }}</p>
        </div>
        <div class="flex gap-1 opacity-0 group-hover:opacity-100 transition-all shrink-0">
          <button class="bunny-btn px-2.5 py-1 text-[10px] font-medium text-amber-500 bg-amber-50 border border-amber-200 rounded-xl hover:bg-amber-100 transition-all" @click.stop="$emit('top', song, index)">⬆ 置顶</button>
          <button class="bunny-btn px-2.5 py-1 text-[10px] font-medium text-red-400 bg-red-50 border border-red-200 rounded-xl hover:bg-red-100 transition-all" @click.stop="$emit('delete', song, index)">✕ 删除</button>
        </div>
      </div>
      <div v-if="playList.length === 0" class="text-center py-10">
        <svg viewBox="0 0 40 36" class="w-11 h-10 mx-auto mb-2">
          <ellipse cx="20" cy="14" rx="16" ry="12" fill="#F4A0C0" stroke="#E887A8" stroke-width="0.4"/>
          <ellipse cx="8" cy="1" rx="5" ry="9" fill="#F4A0C0" transform="rotate(-8 8 1)"/>
          <ellipse cx="31" cy="8" rx="5" ry="9" fill="#F4A0C0" transform="rotate(28 31 8)"/>
          <ellipse cx="19" cy="21" rx="13" ry="11" fill="white" stroke="#F0D0E0" stroke-width="0.3"/>
          <ellipse cx="14" cy="20" rx="1" ry="1.5" fill="#3A2530"/>
          <ellipse cx="24" cy="20" rx="1" ry="1.5" fill="#3A2530"/>
          <ellipse cx="19" cy="24" rx="1.4" ry="1" fill="#F8C840"/>
        </svg>
        <span class="text-sm text-fuchsia-400">My Melody 在等你点歌呢 🎀</span>
      </div>
    </div>

    <div v-if="playList.length > 0" class="px-5 py-3 border-t-2 border-fuchsia-100">
      <button class="bunny-btn w-full py-3 bg-gradient-to-r from-fuchsia-400 to-pink-400 hover:from-fuchsia-500 hover:to-pink-500 text-white text-sm font-semibold rounded-2xl shadow-md shadow-fuchsia-300/40 transition-all duration-200 active:scale-[0.98] flex items-center justify-center gap-2" @click="$emit('next')">⏭ 切歌</button>
    </div>
  </div>
</template>

<script setup>
defineProps({ playList: { type: Array, default: () => [] }, currentIndex: { type: Number, default: -1 } });
defineEmits(["play", "close", "top", "delete", "next"]);
</script>

<style scoped>
.playlist-card { background: white; border-radius: 2rem; box-shadow: 0 12px 40px rgba(232, 135, 168, 0.2); display: flex; flex-direction: column; animation: bounce-in 0.25s ease-out; }
@keyframes bounce-in { 0% { opacity: 0; transform: scale(0.92) translateY(8px); } 100% { opacity: 1; transform: scale(1) translateY(0); } }
.scrollbar-thin::-webkit-scrollbar { width: 5px; }
.scrollbar-thin::-webkit-scrollbar-track { background: transparent; }
.scrollbar-thin::-webkit-scrollbar-thumb { background: #F0B8D0; border-radius: 3px; }
</style>
