<template>
  <div class="lyric-card bg-white/85 rounded-2xl border-2 border-fuchsia-200 overflow-hidden mt-4">
    <div class="px-4 py-2.5 border-b-2 border-fuchsia-100 text-center flex items-center justify-center gap-2" v-if="songName">
      <span class="text-xs">🎀</span>
      <span class="text-xs text-fuchsia-500 font-semibold">{{ songName }} — {{ singer }}</span>
      <span class="text-xs">🎀</span>
    </div>
    <div class="overflow-y-auto scrollbar-thin" :style="{ maxHeight: lyricLines.length > 0 ? '180px' : '65px' }" ref="lyricRef">
      <div class="px-4 py-3">
        <div v-for="(line, index) in lyricLines" :key="index" :class="['lyric-line', { active: currentLineIndex === index }]">
          <span class="lyric-text">{{ line.text }}</span>
          <span v-if="line.trans" class="lyric-trans">{{ line.trans }}</span>
        </div>
        <div v-if="lyricLines.length === 0" class="text-center py-4">
          <span class="text-sm text-fuchsia-400">🐰 My Melody 为你播放中...</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, nextTick } from "vue";

const props = defineProps({
  lyricMap: { type: Object, default: () => ({}) }, transMap: { type: Object, default: () => ({}) },
  currentTime: { type: Number, default: 0 }, songName: { type: String, default: "" }, singer: { type: String, default: "" },
});

const lyricRef = ref(null);
const lrcToSeconds = (t) => { const p = t.split(":"); return parseFloat(p[0]) * 60 + parseFloat(p[1]); };
const lyricLines = computed(() => {
  return Object.keys(props.lyricMap).sort((a, b) => lrcToSeconds(a) - lrcToSeconds(b)).map((time) => ({ time: lrcToSeconds(time), text: props.lyricMap[time] || "", trans: props.transMap?.[time] || "" }));
});

const currentLineIndex = computed(() => {
  let ai = -1;
  for (let i = 0; i < lyricLines.value.length; i++) { if (lyricLines.value[i].time <= props.currentTime) ai = i; else break; }
  return ai;
});

watch(currentLineIndex, async (ni) => {
  if (ni >= 0 && lyricRef.value) { await nextTick(); const el = lyricRef.value.querySelector(".lyric-line.active"); if (el) el.scrollIntoView({ behavior: "smooth", block: "center" }); }
});
</script>

<style scoped>
.lyric-card { display: flex; flex-direction: column; }
.lyric-line { display: flex; flex-direction: column; align-items: center; padding: 7px 0; transition: all 0.3s ease; border-radius: 12px; margin: 0 -4px; }
.lyric-line.active { transform: scale(1.06); background: linear-gradient(90deg, transparent, #FCE4EC, transparent); }
.lyric-line.active .lyric-text { color: #E887A8; font-weight: 700; text-shadow: 0 1px 4px rgba(232, 135, 168, 0.2); }
.lyric-text { font-size: 13px; color: #8B6B8A; text-align: center; transition: all 0.3s; }
.lyric-trans { font-size: 11px; color: #C8A0C8; text-align: center; margin-top: 2px; }
.scrollbar-thin::-webkit-scrollbar { width: 4px; }
.scrollbar-thin::-webkit-scrollbar-track { background: transparent; }
.scrollbar-thin::-webkit-scrollbar-thumb { background: #F0B8D0; border-radius: 2px; }
</style>
