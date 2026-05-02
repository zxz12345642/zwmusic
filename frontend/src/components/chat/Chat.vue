<template>
  <div class="chat-wrapper h-full flex flex-col bg-white/85 backdrop-blur-sm rounded-[2rem] shadow-xl shadow-fuchsia-300/30 overflow-hidden border-2 border-fuchsia-200/50 relative">
    <!-- 顶部Sanrio丝带 -->
    <div class="absolute -top-0.5 left-4 right-4 h-1 bg-gradient-to-r from-fuchsia-300 via-pink-300 to-fuchsia-300 rounded-full opacity-60"></div>

    <!-- 头部 -->
    <div class="flex items-center gap-2 px-5 py-3 border-b-2 border-fuchsia-100">
      <!-- 小型美乐蒂头像 -->
      <div class="w-7 h-7 shrink-0">
        <svg viewBox="0 0 60 55" class="w-full h-full">
          <ellipse cx="30" cy="22" rx="24" ry="18" fill="#F4A0C0" stroke="#E887A8" stroke-width="0.6"/>
          <ellipse cx="14" cy="3" rx="7" ry="13" fill="#F4A0C0" stroke="#E887A8" stroke-width="0.4" transform="rotate(-8 14 3)"/>
          <ellipse cx="14" cy="3" rx="4" ry="10" fill="#FCD8E8" transform="rotate(-8 14 3)"/>
          <ellipse cx="46" cy="12" rx="7" ry="12" fill="#F4A0C0" stroke="#E887A8" stroke-width="0.4" transform="rotate(30 46 12)"/>
          <ellipse cx="46" cy="12" rx="4" ry="9" fill="#FCD8E8" transform="rotate(30 46 12)"/>
          <ellipse cx="29" cy="30" rx="18" ry="15" fill="white" stroke="#F0D0E0" stroke-width="0.4"/>
          <ellipse cx="23" cy="28" rx="1.5" ry="2.2" fill="#3A2530"/>
          <ellipse cx="35" cy="28" rx="1.5" ry="2.2" fill="#3A2530"/>
          <ellipse cx="29" cy="34" rx="2" ry="1.5" fill="#F8C840"/>
          <ellipse cx="18" cy="32" rx="3.5" ry="2" fill="#FCC8D8" opacity="0.5"/>
          <ellipse cx="40" cy="32" rx="3.5" ry="2" fill="#FCC8D8" opacity="0.5"/>
          <g transform="translate(40, 16)">
            <path d="M-5,2 Q-5,-6 0,0 Q5,-6 5,2 Q5,8 0,3.5 Q-5,8 -5,2Z" fill="#E887A8" stroke="#D87090" stroke-width="0.3"/>
            <circle cx="0" cy="1.5" r="1.8" fill="#D87090"/>
          </g>
        </svg>
      </div>
      <h2 class="text-sm font-semibold text-fuchsia-500 tracking-wider">聊天室</h2>
      <span class="text-xs text-purple-400 ml-1">♡ Sanrio 音乐客厅 ~</span>
      <div class="ml-auto flex gap-1.5 items-center">
        <div class="w-1.5 h-1.5 rounded-full bg-fuchsia-300"></div>
        <div class="w-1.5 h-1.5 rounded-full bg-pink-300"></div>
        <div class="w-1.5 h-1.5 rounded-full bg-purple-300"></div>
        <button
          class="bunny-btn ml-1 w-7 h-7 flex items-center justify-center rounded-full text-xs bg-fuchsia-100 text-fuchsia-400 hover:bg-fuchsia-200 transition-all"
          @click="showEmoji"
          title="表情"
        >😊</button>
        <button
          class="w-7 h-7 flex items-center justify-center rounded-full text-xs bg-fuchsia-100 text-fuchsia-400 hover:bg-fuchsia-200 transition-all"
          @click="showQuery = true"
          title="查询"
        >🔍</button>
      </div>
    </div>

    <!-- 消息列表 -->
    <div class="flex-1 overflow-y-auto px-4 py-3 scrollbar-thin" ref="chatMessagesRef">
      <div v-for="group in groupedMessages" :key="group.groupKey">
        <!-- 时间分隔 -->
        <div class="flex items-center justify-center gap-2 my-3">
          <span class="text-[10px] text-fuchsia-300">🎀</span>
          <span class="text-[11px] text-fuchsia-400 bg-fuchsia-100/60 px-3 py-0.5 rounded-full">{{ group.groupTimeText }}</span>
          <span class="text-[10px] text-fuchsia-300">🎀</span>
        </div>

        <div
          v-for="message in group.messages"
          :key="`${message.timeStamp}-${message.sender}`"
          :class="['message-row', message.sender === currentUsername ? 'self-row' : 'other-row']"
        >
          <!-- 他人消息 -->
          <template v-if="message.sender !== currentUsername">
            <div class="flex items-center gap-1 mb-0.5 ml-1">
              <!-- 迷你美乐蒂 -->
              <svg viewBox="0 0 20 18" class="w-4 h-4">
                <ellipse cx="10" cy="7" rx="9" ry="7" fill="#F4A0C0"/>
                <ellipse cx="4" cy="0" rx="4" ry="6" fill="#F4A0C0" transform="rotate(-10 4 0)"/>
                <ellipse cx="15" cy="4" rx="3.5" ry="5.5" fill="#F4A0C0" transform="rotate(25 15 4)"/>
                <ellipse cx="9.5" cy="10" rx="7" ry="6" fill="white"/>
                <circle cx="7" cy="9" r="0.7" fill="#3A2530"/>
                <circle cx="12" cy="9" r="0.7" fill="#3A2530"/>
                <ellipse cx="9.5" cy="12" rx="1.2" ry="0.8" fill="#F8C840"/>
              </svg>
              <span class="text-[11px] text-fuchsia-400 font-medium">{{ message.sender }}</span>
            </div>
            <div class="bubble-other">
              <template v-for="(seg, si) in parseEmojiSegments(message.content)" :key="si">
                <span v-if="seg.type === 'text'">{{ seg.value }}</span>
                <span v-else-if="seg.type === 'emoji'" v-html="emojiMap[seg.value] || seg.value"></span>
              </template>
            </div>
          </template>
          <!-- 自己消息 -->
          <template v-else>
            <div class="bubble-self">
              <template v-for="(seg, si) in parseEmojiSegments(message.content)" :key="si">
                <span v-if="seg.type === 'text'">{{ seg.value }}</span>
                <span v-else-if="seg.type === 'emoji'" v-html="emojiMap[seg.value] || seg.value"></span>
              </template>
            </div>
          </template>
        </div>
      </div>
      <div v-if="groupedMessages.length === 0" class="flex flex-col items-center justify-center h-full gap-2">
        <!-- 空状态美乐蒂 -->
        <svg viewBox="0 0 60 55" class="w-14 h-14">
          <ellipse cx="30" cy="22" rx="24" ry="18" fill="#F4A0C0" stroke="#E887A8" stroke-width="0.6"/>
          <ellipse cx="14" cy="3" rx="7" ry="13" fill="#F4A0C0" stroke="#E887A8" stroke-width="0.4" transform="rotate(-8 14 3)"/>
          <ellipse cx="14" cy="3" rx="4" ry="10" fill="#FCD8E8" transform="rotate(-8 14 3)"/>
          <ellipse cx="46" cy="12" rx="7" ry="12" fill="#F4A0C0" stroke="#E887A8" stroke-width="0.4" transform="rotate(30 46 12)"/>
          <ellipse cx="46" cy="12" rx="4" ry="9" fill="#FCD8E8" transform="rotate(30 46 12)"/>
          <ellipse cx="29" cy="30" rx="18" ry="15" fill="white" stroke="#F0D0E0" stroke-width="0.4"/>
          <ellipse cx="23" cy="28" rx="1.5" ry="2.2" fill="#3A2530"/>
          <ellipse cx="35" cy="28" rx="1.5" ry="2.2" fill="#3A2530"/>
          <ellipse cx="29" cy="34" rx="2" ry="1.5" fill="#F8C840"/>
          <ellipse cx="18" cy="32" rx="3.5" ry="2" fill="#FCC8D8" opacity="0.5"/>
          <ellipse cx="40" cy="32" rx="3.5" ry="2" fill="#FCC8D8" opacity="0.5"/>
          <g transform="translate(40, 14)">
            <path d="M-5,2 Q-5,-6 0,0 Q5,-6 5,2 Q5,8 0,3.5 Q-5,8 -5,2Z" fill="#E887A8" stroke="#D87090" stroke-width="0.3"/>
            <circle cx="0" cy="1.5" r="1.8" fill="#D87090"/>
          </g>
        </svg>
        <span class="text-sm text-fuchsia-400">♡ My Melody 在等你发消息呢 ~ ♡</span>
      </div>
    </div>

    <!-- 输入区域 -->
    <div class="flex items-center gap-2 px-4 py-3 border-t-2 border-fuchsia-100 bg-fuchsia-50/30">
      <input
        type="text"
        v-model="currentMessage"
        autocomplete="off"
        placeholder="和 My Melody 说点什么吧..."
        class="flex-1 px-4 py-2.5 bg-white border-2 border-fuchsia-200 rounded-2xl text-sm text-fuchsia-700 placeholder-fuchsia-300 focus:outline-none focus:border-fuchsia-400 focus:ring-2 focus:ring-fuchsia-300/50 transition-all"
        @keyup.enter="handleSendMessage(currentMessage)"
      />
      <button
        class="bunny-btn px-5 py-2.5 bg-gradient-to-r from-fuchsia-400 to-pink-400 hover:from-fuchsia-500 hover:to-pink-500 text-white text-sm font-semibold rounded-2xl shadow-md shadow-fuchsia-300/40 transition-all duration-200 hover:shadow-lg active:scale-[0.98] flex items-center gap-1"
        @click="handleSendMessage(currentMessage)"
      >💕 发送</button>
    </div>

    <!-- 表情面板 -->
    <div v-show="isShowEmoji" class="emoji-panel border-t-2 border-fuchsia-100 bg-fuchsia-50/50 px-4 py-2.5">
      <div class="flex flex-wrap gap-1.5">
        <span
          v-for="(emoji, key) in emojiMap"
          :key="key"
          class="w-9 h-9 flex items-center justify-center rounded-xl hover:bg-fuchsia-200 cursor-pointer text-base transition-all active:scale-75"
          @click="handleSendEmoji(key)"
          v-html="emoji"
        ></span>
      </div>
    </div>

    <Messgae :visible="showQuery" @close="showQuery = false"></Messgae>
  </div>
</template>

<script setup>
import { getMessages } from "@/api/message";
import { onMounted, ref, computed, nextTick, watch } from "vue";
import { useWsStore } from "@/stores/websocket";
import { useUserStore } from "@/stores/user";
import { emojiMap } from "@/config/emojiConfig";
import Messgae from "./Messgae.vue";

const currentMessage = ref("");
const isShowEmoji = ref(false);
const showQuery = ref(false);
const chatMessagesRef = ref(null);

const userStore = useUserStore();
const currentUsername = userStore.getUsername;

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

const formatMessageTime = (timestamp) => {
  const msgDate = new Date(timestamp);
  const now = new Date();
  const today = new Date(now.getFullYear(), now.getMonth(), now.getDate());
  const msgDay = new Date(msgDate.getFullYear(), msgDate.getMonth(), msgDate.getDate());
  const timeDiff = today - msgDay;
  const oneDay = 24 * 60 * 60 * 1000;
  const oneWeek = 7 * oneDay;
  const timeStr = msgDate.toLocaleTimeString("zh-CN", { hour: "2-digit", minute: "2-digit", hour12: false });
  if (timeDiff === 0) return timeStr;
  else if (timeDiff > 0 && timeDiff <= oneWeek) {
    const weekDays = ["周日", "周一", "周二", "周三", "周四", "周五", "周六"];
    return `${weekDays[msgDate.getDay()]} ${timeStr}`;
  } else {
    return `${msgDate.toLocaleDateString("zh-CN", { month: "2-digit", day: "2-digit" }).replace(/\//g, "-")} ${timeStr}`;
  }
};

const groupedMessages = computed(() => {
  const messages = useWsStore()
    .getMessagesByType("chatws")
    .sort((a, b) => a.timeStamp - b.timeStamp);
  if (messages.length === 0) return [];
  const groups = [];
  let currentGroup = { groupKey: "", groupTimeText: "", messages: [] };
  const FIVE_MINUTES = 5 * 60 * 1000;
  messages.forEach((msg, index) => {
    const groupKey = Math.floor(msg.timeStamp / FIVE_MINUTES);
    if (index === 0 || groupKey !== currentGroup.groupKey) {
      if (index !== 0) groups.push(currentGroup);
      currentGroup = { groupKey, groupTimeText: formatMessageTime(msg.timeStamp), messages: [msg] };
    } else { currentGroup.messages.push(msg); }
  });
  if (currentGroup.messages.length > 0) groups.push(currentGroup);
  return groups;
});

const handleSendMessage = (content) => {
  if (!content.trim()) return;
  useWsStore().getWsInstance("chatws").sendMessage({
    type: "add", timeStamp: Date.now(), sender: userStore.getUsername, content: content,
  });
  currentMessage.value = "";
};

const handleSendEmoji = (key) => {
  useWsStore().getWsInstance("chatws").sendMessage({
    type: "add", timeStamp: Date.now(), sender: userStore.getUsername, content: key,
  });
};

const showEmoji = () => { isShowEmoji.value = !isShowEmoji.value; };

const scrollToBottom = () => {
  nextTick(() => {
    if (chatMessagesRef.value) {
      chatMessagesRef.value.scrollTop = chatMessagesRef.value.scrollHeight;
    }
  });
};

onMounted(async () => {
  try {
    const response = await getMessages();
    useWsStore().initChatMessagesReceive(response.data);
    scrollToBottom();
  } catch (err) {
    console.error("获取消息失败：", err);
    useWsStore().initChatMessagesReceive([]);
  }
});

watch(
  () => useWsStore().chatMessagesReceive,
  () => {
    if (!chatMessagesRef.value) return;
    if (chatMessagesRef.value.scrollHeight - chatMessagesRef.value.scrollTop - chatMessagesRef.value.clientHeight > 100) return;
    scrollToBottom();
  },
  { deep: true },
);
</script>

<style scoped>
.message-row { display: flex; flex-direction: column; margin-bottom: 8px; }
.self-row { align-items: flex-end; }
.other-row { align-items: flex-start; }

.bubble-self {
  max-width: 72%; padding: 10px 16px;
  background: linear-gradient(135deg, #F0A8C8, #E887A8);
  color: white; border-radius: 20px 20px 6px 20px;
  font-size: 13px; line-height: 1.5; word-break: break-word;
  box-shadow: 0 3px 12px rgba(232, 121, 169, 0.25);
}
.bubble-other {
  max-width: 72%; padding: 10px 16px;
  background: white; color: #6D3A5E;
  border: 1.5px solid #F0B8D0;
  border-radius: 20px 20px 20px 6px;
  font-size: 13px; line-height: 1.5; word-break: break-word;
  box-shadow: 0 2px 8px rgba(200, 150, 170, 0.1);
}
.emoji-panel { max-height: 150px; overflow-y: auto; }
.scrollbar-thin::-webkit-scrollbar { width: 5px; }
.scrollbar-thin::-webkit-scrollbar-track { background: transparent; }
.scrollbar-thin::-webkit-scrollbar-thumb { background: #F0B8D0; border-radius: 3px; }
</style>
