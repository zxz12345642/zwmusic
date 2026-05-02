<template>
  <Teleport to="body">
    <div v-if="visible" class="modal-overlay" @click.self="$emit('close')">
      <div class="query-card w-full max-w-sm border-2 border-fuchsia-200">
        <div class="flex items-center justify-between px-5 py-3 border-b-2 border-fuchsia-100">
          <div class="flex items-center gap-2">
            <svg viewBox="0 0 24 20" class="w-5 h-4">
              <ellipse cx="12" cy="8" rx="10" ry="7.5" fill="#F4A0C0"/>
              <ellipse cx="5" cy="0" rx="4" ry="6" fill="#F4A0C0" transform="rotate(-8 5 0)"/>
              <ellipse cx="18" cy="4" rx="4" ry="6" fill="#F4A0C0" transform="rotate(28 18 4)"/>
              <ellipse cx="11.5" cy="12.5" rx="8.5" ry="7" fill="white"/>
              <ellipse cx="8.5" cy="11.5" rx="0.8" ry="1.2" fill="#3A2530"/>
              <ellipse cx="14.5" cy="11.5" rx="0.8" ry="1.2" fill="#3A2530"/>
              <ellipse cx="11.5" cy="14.5" rx="1" ry="0.7" fill="#F8C840"/>
            </svg>
            <h3 class="text-sm font-semibold text-fuchsia-500">消息查询</h3>
          </div>
          <button class="text-xl text-fuchsia-300 hover:text-fuchsia-500 transition-all" @click="$emit('close')">×</button>
        </div>

        <div class="p-4 space-y-3">
          <div class="flex gap-2 justify-center">
            <label v-for="opt in [{v:'all',l:'全部'},{v:'time',l:'按时间'},{v:'sender',l:'按发送者'}]" :key="opt.v" class="flex items-center gap-1 cursor-pointer px-3 py-1.5 rounded-2xl bg-fuchsia-50 hover:bg-fuchsia-100 transition-all border border-fuchsia-100">
              <input type="radio" v-model="queryType" :value="opt.v" class="accent-fuchsia-400" /><span class="text-xs text-fuchsia-500">{{ opt.l }}</span>
            </label>
          </div>

          <div v-if="queryType === 'sender'" class="relative">
            <span class="absolute left-3 top-1/2 -translate-y-1/2 text-xs select-none">🔍</span>
            <input v-model="queryParam" type="text" placeholder="输入用户名" class="w-full pl-9 pr-4 py-2.5 bg-fuchsia-50 border-2 border-fuchsia-200 rounded-2xl text-sm text-fuchsia-700 placeholder-fuchsia-300 focus:outline-none focus:border-fuchsia-400 focus:ring-2 focus:ring-fuchsia-300/50 transition-all" />
          </div>

          <div v-if="queryType === 'time'" class="flex gap-2 items-center">
            <select v-model="dateYear" class="flex-1 px-2 py-2.5 bg-fuchsia-50 border-2 border-fuchsia-200 rounded-2xl text-sm text-fuchsia-700 focus:outline-none focus:border-fuchsia-400 transition-all appearance-none text-center">
              <option v-for="y in years" :key="y" :value="y">{{ y }}年</option>
            </select>
            <select v-model="dateMonth" class="px-2 py-2.5 bg-fuchsia-50 border-2 border-fuchsia-200 rounded-2xl text-sm text-fuchsia-700 focus:outline-none focus:border-fuchsia-400 transition-all appearance-none text-center" style="width:70px">
              <option v-for="m in 12" :key="m" :value="m">{{ m }}月</option>
            </select>
            <select v-model="dateDay" class="px-2 py-2.5 bg-fuchsia-50 border-2 border-fuchsia-200 rounded-2xl text-sm text-fuchsia-700 focus:outline-none focus:border-fuchsia-400 transition-all appearance-none text-center" style="width:70px">
              <option v-for="d in daysInMonth" :key="d" :value="d">{{ d }}日</option>
            </select>
          </div>

          <button class="bunny-btn w-full py-2.5 bg-gradient-to-r from-fuchsia-400 to-pink-400 hover:from-fuchsia-500 hover:to-pink-500 text-white text-sm font-semibold rounded-2xl shadow-md shadow-fuchsia-300/40 transition-all duration-200 active:scale-[0.98] flex items-center justify-center gap-1" @click="handleQuery">🔍 查询</button>

          <div v-if="queryResult.length > 0" class="max-h-48 overflow-y-auto space-y-2 scrollbar-thin">
            <div v-for="msg in queryResult" :key="msg.timeStamp" class="bg-fuchsia-50 rounded-xl p-3 text-xs border border-fuchsia-100">
              <div class="flex items-center gap-1.5 mb-1.5">
                <span class="text-sm">🐰</span>
                <span class="text-fuchsia-500 font-semibold">{{ msg.sender }}</span>
                <span class="text-fuchsia-300">{{ formatTime(msg.timeStamp) }}</span>
              </div>
              <div class="text-fuchsia-600 pl-5">
                <template v-for="(seg, si) in parseEmojiSegments(msg.content)" :key="si">
                  <span v-if="seg.type === 'text'">{{ seg.value }}</span>
                  <span v-else-if="seg.type === 'emoji'" v-html="emojiMap[seg.value] || seg.value"></span>
                </template>
              </div>
            </div>
          </div>
          <div v-else-if="hasQueried" class="text-center py-4"><span class="text-2xl block mb-1.5">🐰</span><span class="text-xs text-fuchsia-400">没有找到相关消息 ~</span></div>
        </div>
      </div>
    </div>
  </Teleport>
</template>

<script setup>
import { ref, computed } from "vue";
import { getMessages, getMessageByTime, getMessageBySender } from "@/api/message";
import { emojiMap } from "@/config/emojiConfig";

defineProps({ visible: { type: Boolean, default: false } });
const emit = defineEmits(["close"]);
const queryType = ref("all");
const queryParam = ref("");
const queryResult = ref([]);
const hasQueried = ref(false);
const formatTime = (t) => new Date(t).toLocaleString("zh-CN");

const currentYear = new Date().getFullYear();
const years = Array.from({ length: 10 }, (_, i) => currentYear - i);
const dateYear = ref(currentYear);
const dateMonth = ref(new Date().getMonth() + 1);
const dateDay = ref(new Date().getDate());

const daysInMonth = computed(() => {
  return new Date(dateYear.value, dateMonth.value, 0).getDate();
});

const parseEmojiSegments = (content) => {
  if (!content) return [];
  const keys = Object.keys(emojiMap);
  const result = [];
  let remaining = content;
  while (remaining.length > 0) {
    let earliestIdx = -1;
    let earliestKey = "";
    for (const key of keys) {
      const idx = remaining.indexOf(key);
      if (idx !== -1 && (earliestIdx === -1 || idx < earliestIdx)) {
        earliestIdx = idx;
        earliestKey = key;
      }
    }
    if (earliestIdx === -1) {
      result.push({ type: "text", value: remaining });
      break;
    }
    if (earliestIdx > 0) {
      result.push({ type: "text", value: remaining.slice(0, earliestIdx) });
    }
    result.push({ type: "emoji", value: earliestKey });
    remaining = remaining.slice(earliestIdx + earliestKey.length);
  }
  return result;
};

const handleQuery = async () => {
  try {
    let r;
    switch (queryType.value) {
      case "all": r = await getMessages(); break;
      case "time": {
        const y = dateYear.value;
        const m = String(dateMonth.value).padStart(2, "0");
        const d = String(dateDay.value).padStart(2, "0");
        r = await getMessageByTime(`${y}-${m}-${d}`);
        break;
      }
      case "sender": if (!queryParam.value.trim()) return; r = await getMessageBySender(queryParam.value.trim()); break;
    }
    if (r && r.data) queryResult.value = Array.isArray(r.data) ? r.data : [];
    hasQueried.value = true;
  } catch (e) { console.error("查询失败:", e); }
};
</script>

<style scoped>
.modal-overlay { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: rgba(180, 100, 150, 0.15); backdrop-filter: blur(6px); display: flex; justify-content: center; align-items: center; z-index: 1000; padding: 16px; }
.query-card { background: white; border-radius: 2rem; box-shadow: 0 12px 40px rgba(232, 135, 168, 0.2); animation: bounce-in 0.25s ease-out; }
@keyframes bounce-in { 0% { opacity: 0; transform: scale(0.92) translateY(8px); } 100% { opacity: 1; transform: scale(1) translateY(0); } }
.scrollbar-thin::-webkit-scrollbar { width: 4px; }
.scrollbar-thin::-webkit-scrollbar-track { background: transparent; }
.scrollbar-thin::-webkit-scrollbar-thumb { background: #F0B8D0; border-radius: 2px; }
</style>
