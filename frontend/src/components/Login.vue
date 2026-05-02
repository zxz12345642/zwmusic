<template>
  <div class="min-h-screen flex items-center justify-center bg-gradient-to-br from-fuchsia-200 via-pink-200 to-purple-200 p-4 relative overflow-hidden">
    <!-- Sanrio风格密集浮动装饰 -->
    <span class="absolute top-6 left-10 text-3xl opacity-25 select-none animate-pulse">💕</span>
    <span class="absolute top-14 right-14 text-2xl opacity-20 select-none" style="animation: float 6s ease-in-out infinite">🎀</span>
    <span class="absolute top-28 left-20 text-xl opacity-20 select-none" style="animation: float 5s ease-in-out 0.5s infinite">💝</span>
    <span class="absolute top-1/4 right-10 text-2xl opacity-20 select-none" style="animation: float 7s ease-in-out 1s infinite">🌸</span>
    <span class="absolute bottom-20 left-14 text-2xl opacity-20 select-none" style="animation: float 6s ease-in-out 1.5s infinite">💗</span>
    <span class="absolute bottom-28 right-16 text-3xl opacity-25 select-none" style="animation: float 8s ease-in-out 2s infinite">💖</span>
    <span class="absolute bottom-12 left-28 text-xl opacity-15 select-none" style="animation: float 5s ease-in-out 0.8s infinite">🩷</span>
    <span class="absolute top-1/3 left-6 text-lg opacity-15 select-none" style="animation: float 7s ease-in-out 1.2s infinite">✨</span>
    <span class="absolute top-2/3 right-6 text-lg opacity-15 select-none" style="animation: float 6s ease-in-out 0.3s infinite">🌟</span>
    <span class="absolute top-36 right-28 text-xl opacity-15 select-none" style="animation: float 8s ease-in-out 2.5s infinite">🪷</span>
    <span class="absolute bottom-40 left-10 text-lg opacity-15 select-none" style="animation: float 5s ease-in-out 1.8s infinite">🎕</span>
    <span class="absolute top-1/2 right-4 text-sm opacity-15 select-none" style="animation: float 7s ease-in-out 0.7s infinite">💜</span>
    <span class="absolute bottom-1/4 left-4 text-sm opacity-15 select-none" style="animation: float 6s ease-in-out 2.2s infinite">🩵</span>
    <span class="absolute top-10 right-40 text-xs opacity-10 select-none" style="animation: float 4s ease-in-out 0.4s infinite">♡</span>
    <span class="absolute bottom-10 right-32 text-xs opacity-10 select-none" style="animation: float 5s ease-in-out 1.1s infinite">♡</span>
    <span class="absolute top-3/4 left-20 text-xs opacity-10 select-none" style="animation: float 4s ease-in-out 2.1s infinite">♡</span>
    <!-- Sanrio波点装饰 -->
    <div class="absolute top-16 left-8 w-3 h-3 rounded-full bg-fuchsia-300/20"></div>
    <div class="absolute top-40 right-12 w-2 h-2 rounded-full bg-pink-300/25"></div>
    <div class="absolute bottom-32 left-16 w-2.5 h-2.5 rounded-full bg-fuchsia-300/20"></div>
    <div class="absolute bottom-16 right-20 w-2 h-2 rounded-full bg-purple-300/20"></div>
    <div class="absolute top-1/2 left-12 w-1.5 h-1.5 rounded-full bg-pink-300/25"></div>

    <!-- 主卡片 -->
    <div class="w-full max-w-sm bg-white/85 backdrop-blur-sm rounded-[2rem] shadow-xl shadow-fuchsia-300/50 p-8 relative border-2 border-fuchsia-200/60">
      <!-- 美乐蒂头像 - Sanrio风格 -->
      <div class="absolute -top-9 left-1/2 -translate-x-1/2">
        <svg viewBox="0 0 90 75" class="w-16 h-14 drop-shadow-lg">
          <!-- === 粉色头罩 === -->
          <ellipse cx="45" cy="32" rx="34" ry="26" fill="#F4A0C0" stroke="#E887A8" stroke-width="0.8"/>
          <!-- 头罩荷叶边底边 -->
          <path d="M15,36 Q19,42 23,36 Q27,42 31,36 Q35,42 39,36 Q43,42 47,36 Q51,42 55,36 Q59,42 63,36 Q67,42 71,36 Q75,41 77,35"
                fill="none" stroke="#E887A8" stroke-width="0.6" opacity="0.5"/>
          <!-- === 左耳 (竖立) === -->
          <ellipse cx="22" cy="6" rx="9" ry="18" fill="#F4A0C0" stroke="#E887A8" stroke-width="0.6" transform="rotate(-8 22 6)"/>
          <ellipse cx="22" cy="6" rx="5.5" ry="14" fill="#FCD8E8" transform="rotate(-8 22 6)"/>
          <!-- === 右耳 (垂耳 - 美乐蒂标志特征) === -->
          <ellipse cx="68" cy="20" rx="9" ry="16" fill="#F4A0C0" stroke="#E887A8" stroke-width="0.6" transform="rotate(30 68 20)"/>
          <ellipse cx="68" cy="20" rx="5.5" ry="12" fill="#FCD8E8" transform="rotate(30 68 20)"/>
          <!-- === 白色脸部 === -->
          <ellipse cx="44" cy="44" rx="24" ry="20" fill="white" stroke="#F0D0E0" stroke-width="0.5"/>
          <!-- === 眼睛 (黑色小椭圆) === -->
          <ellipse cx="35" cy="42" rx="2" ry="2.8" fill="#3A2530"/>
          <ellipse cx="51" cy="42" rx="2" ry="2.8" fill="#3A2530"/>
          <!-- 眼高光 -->
          <circle cx="35.8" cy="41" r="0.7" fill="white"/>
          <circle cx="51.8" cy="41" r="0.7" fill="white"/>
          <!-- === 鼻子 (黄色小椭圆 - 无嘴) === -->
          <ellipse cx="43" cy="49" rx="2.5" ry="2" fill="#F8C840"/>
          <!-- === 腮红 === -->
          <ellipse cx="27" cy="48" rx="5" ry="3" fill="#FCC8D8" opacity="0.55"/>
          <ellipse cx="59" cy="48" rx="5" ry="3" fill="#FCC8D8" opacity="0.55"/>
          <!-- === 右侧蝴蝶结 === -->
          <g transform="translate(58, 24)">
            <path d="M-7,3 Q-7,-8 0,0 Q7,-8 7,3 Q7,12 0,6 Q-7,12 -7,3Z" fill="#E887A8" stroke="#D87090" stroke-width="0.5"/>
            <circle cx="0" cy="2" r="2.5" fill="#D87090"/>
          </g>
        </svg>
      </div>

      <!-- Logo 区域 -->
      <div class="text-center mt-2 mb-5">
        <div class="flex items-center justify-center gap-1.5 mb-1">
          <span class="text-2xl">🐰</span>
          <span class="text-2xl">🎵</span>
        </div>
        <h1 class="text-xl font-bold text-fuchsia-500 tracking-wider">ZWMusic</h1>
        <p class="text-[11px] text-purple-400 mt-0.5 flex items-center justify-center gap-1">
          <span>♡</span> Sanrio My Melody 音乐空间 <span>♡</span>
        </p>
      </div>

      <!-- 切换标签 -->
      <div class="flex bg-fuchsia-100/80 rounded-2xl p-1 mb-5">
        <button
          :class="mode === 'login' ? 'bg-white text-fuchsia-500 shadow-sm' : 'text-purple-400'"
          class="flex-1 py-2 rounded-xl text-sm font-medium transition-all duration-200"
          @click="mode = 'login'"
        >🐰 登录</button>
        <button
          :class="mode === 'register' ? 'bg-white text-fuchsia-500 shadow-sm' : 'text-purple-400'"
          class="flex-1 py-2 rounded-xl text-sm font-medium transition-all duration-200"
          @click="mode = 'register'"
        >🎀 注册</button>
      </div>

      <!-- 登录表单 -->
      <form v-if="mode === 'login'" @submit.prevent="handleLogin" class="space-y-3">
        <div class="relative">
          <span class="absolute left-3 top-1/2 -translate-y-1/2 text-sm select-none">🐰</span>
          <input
            v-model="loginForm.username"
            type="text"
            placeholder="用户名"
            class="w-full pl-9 pr-4 py-2.5 bg-fuchsia-100/50 border-2 border-fuchsia-200 rounded-2xl text-sm text-fuchsia-700 placeholder-fuchsia-300 focus:outline-none focus:border-fuchsia-400 focus:ring-2 focus:ring-fuchsia-300/50 transition-all"
          />
        </div>
        <div class="relative">
          <span class="absolute left-3 top-1/2 -translate-y-1/2 text-sm select-none">🔐</span>
          <input
            v-model="loginForm.password"
            type="password"
            placeholder="密码"
            class="w-full pl-9 pr-4 py-2.5 bg-fuchsia-100/50 border-2 border-fuchsia-200 rounded-2xl text-sm text-fuchsia-700 placeholder-fuchsia-300 focus:outline-none focus:border-fuchsia-400 focus:ring-2 focus:ring-fuchsia-300/50 transition-all"
          />
        </div>
        <button
          type="submit"
          class="bunny-btn w-full py-2.5 bg-gradient-to-r from-fuchsia-400 to-pink-400 hover:from-fuchsia-500 hover:to-pink-500 text-white text-sm font-semibold rounded-2xl shadow-md shadow-fuchsia-300/50 transition-all duration-200 hover:shadow-lg active:scale-[0.98] tracking-wider"
        >♡ 登 录 ♡</button>
      </form>

      <!-- 注册表单 -->
      <form v-else @submit.prevent="handleRegister" class="space-y-3">
        <div class="relative">
          <span class="absolute left-3 top-1/2 -translate-y-1/2 text-sm select-none">🐰</span>
          <input
            v-model="registerForm.username"
            type="text"
            placeholder="用户名"
            class="w-full pl-9 pr-4 py-2.5 bg-fuchsia-100/50 border-2 border-fuchsia-200 rounded-2xl text-sm text-fuchsia-700 placeholder-fuchsia-300 focus:outline-none focus:border-fuchsia-400 focus:ring-2 focus:ring-fuchsia-300/50 transition-all"
          />
        </div>
        <div class="relative">
          <span class="absolute left-3 top-1/2 -translate-y-1/2 text-sm select-none">🔐</span>
          <input
            v-model="registerForm.password"
            type="password"
            placeholder="密码"
            class="w-full pl-9 pr-4 py-2.5 bg-fuchsia-100/50 border-2 border-fuchsia-200 rounded-2xl text-sm text-fuchsia-700 placeholder-fuchsia-300 focus:outline-none focus:border-fuchsia-400 focus:ring-2 focus:ring-fuchsia-300/50 transition-all"
          />
        </div>
        <div class="relative">
          <span class="absolute left-3 top-1/2 -translate-y-1/2 text-sm select-none">🎀</span>
          <input
            v-model="registerForm.nickname"
            type="text"
            placeholder="昵称（可选）"
            class="w-full pl-9 pr-4 py-2.5 bg-fuchsia-100/50 border-2 border-fuchsia-200 rounded-2xl text-sm text-fuchsia-700 placeholder-fuchsia-300 focus:outline-none focus:border-fuchsia-400 focus:ring-2 focus:ring-fuchsia-300/50 transition-all"
          />
        </div>
        <div class="relative">
          <span class="absolute left-3 top-1/2 -translate-y-1/2 text-sm select-none">📧</span>
          <input
            v-model="registerForm.email"
            type="text"
            placeholder="邮箱（可选）"
            class="w-full pl-9 pr-4 py-2.5 bg-fuchsia-100/50 border-2 border-fuchsia-200 rounded-2xl text-sm text-fuchsia-700 placeholder-fuchsia-300 focus:outline-none focus:border-fuchsia-400 focus:ring-2 focus:ring-fuchsia-300/50 transition-all"
          />
        </div>
        <div class="relative">
          <span class="absolute left-3 top-1/2 -translate-y-1/2 text-sm select-none">🐧</span>
          <input
            v-model="registerForm.qq"
            type="text"
            placeholder="QQ号（可选）"
            class="w-full pl-9 pr-4 py-2.5 bg-fuchsia-100/50 border-2 border-fuchsia-200 rounded-2xl text-sm text-fuchsia-700 placeholder-fuchsia-300 focus:outline-none focus:border-fuchsia-400 focus:ring-2 focus:ring-fuchsia-300/50 transition-all"
          />
        </div>
        <button
          type="submit"
          class="bunny-btn w-full py-2.5 bg-gradient-to-r from-fuchsia-400 to-pink-400 hover:from-fuchsia-500 hover:to-pink-500 text-white text-sm font-semibold rounded-2xl shadow-md shadow-fuchsia-300/50 transition-all duration-200 hover:shadow-lg active:scale-[0.98] tracking-wider"
        >♡ 注 册 ♡</button>
      </form>

      <!-- 底部Sanrio风格装饰条 -->
      <div class="flex justify-center gap-2 mt-5 text-xs select-none">
        <span class="w-1.5 h-1.5 rounded-full bg-fuchsia-300 inline-block mt-1"></span>
        <span>💕</span>
        <span>🐰</span>
        <span>🎀</span>
        <span>🌸</span>
        <span>🩷</span>
        <span class="w-1.5 h-1.5 rounded-full bg-pink-300 inline-block mt-1"></span>
      </div>
    </div>

    <!-- Cookie 弹窗 -->
    <Teleport to="body">
      <div
        v-if="showCookieDialog"
        class="fixed inset-0 z-50 flex items-center justify-center bg-fuchsia-900/20 backdrop-blur-sm p-4"
        @click.self="handleCookieSkip"
      >
        <div class="w-full max-w-xs bg-white rounded-[2rem] shadow-xl shadow-fuchsia-300/50 p-6 border-2 border-fuchsia-200/60" style="animation: bounce-in 0.3s ease-out">
          <div class="flex justify-center -mt-10 mb-3">
            <!-- 小蝴蝶结 -->
            <svg viewBox="0 0 50 38" class="w-12 h-9 drop-shadow-md">
              <path d="M3 14 Q3 3 25 10 Q47 3 47 14 Q47 25 25 18 Q3 25 3 14Z" fill="#F4A0C0" stroke="#E887A8" stroke-width="0.8"/>
              <circle cx="18" cy="12" r="3.5" fill="#FCD8E8" opacity="0.6"/>
              <circle cx="32" cy="12" r="3.5" fill="#FCD8E8" opacity="0.6"/>
              <circle cx="25" cy="7" r="2.5" fill="#E887A8"/>
            </svg>
          </div>
          <div class="text-center mb-4">
            <span class="text-3xl">🍪</span>
            <h3 class="text-base font-semibold text-fuchsia-500 mt-1">设置 Cookie</h3>
            <p class="text-xs text-purple-400 mt-0.5">粘贴QQ音乐Cookie以使用完整功能</p>
          </div>
          <textarea
            v-model="cookieInput"
            placeholder="请输入 Cookie 字符串..."
            rows="3"
            class="w-full px-3 py-2 bg-fuchsia-100/50 border-2 border-fuchsia-200 rounded-2xl text-xs text-fuchsia-700 placeholder-fuchsia-300 focus:outline-none focus:border-fuchsia-400 resize-none transition-all"
          ></textarea>
          <div class="flex gap-2 mt-3">
            <button
              @click="handleCookieSkip"
              class="bunny-btn flex-1 py-2 text-sm text-purple-400 hover:text-purple-500 bg-fuchsia-100 hover:bg-fuchsia-200 rounded-2xl transition-all"
            >跳过</button>
            <button
              @click="handleCookieSubmit"
              class="bunny-btn flex-1 py-2 text-sm text-white bg-gradient-to-r from-fuchsia-400 to-pink-400 hover:from-fuchsia-500 hover:to-pink-500 rounded-2xl shadow-sm shadow-fuchsia-300/50 transition-all active:scale-[0.98]"
            >确认</button>
          </div>
        </div>
      </div>
    </Teleport>
  </div>
</template>

<script setup>
import { ref, reactive } from "vue";
import { login, register } from "@/api/user";
import { setCookie } from "@/api/cookie";
import { useRouter } from "vue-router";
import { createWebSocket } from "@/utils/websocket";
import { useWsStore } from "@/stores/websocket";

const router = useRouter();
const mode = ref("login");

const loginForm = reactive({ username: "", password: "" });
const registerForm = reactive({ username: "", password: "", nickname: "", email: "", qq: "" });
const showCookieDialog = ref(false);
const cookieInput = ref("");

const handleLogin = async () => {
  if (!loginForm.username || !loginForm.password) return;
  try {
    await login({ username: loginForm.username, password: loginForm.password });
    showCookieDialog.value = true;
  } catch (error) {
    console.error("登录失败:", error);
  }
};

const handleCookieSubmit = async () => {
  try {
    if (cookieInput.value.trim()) {
      await setCookie({ username: loginForm.username, cookie: cookieInput.value.trim() });
      // cookie 更新后清除歌单缓存，确保下次请求拿到最新数据
      clearPlaylistCache(loginForm.username);
    }
  } catch (error) {
    console.error("Cookie 设置失败:", error);
  }
  enterHome();
};

const clearPlaylistCache = (username) => {
  const prefix = "zwmusic_";
  const keysToRemove = [];
  for (let i = 0; i < localStorage.length; i++) {
    const key = localStorage.key(i);
    if (key && key.startsWith(`${prefix}playlists_${username}`)) keysToRemove.push(key);
    if (key && key.startsWith(`${prefix}plsongs_${username}`)) keysToRemove.push(key);
  }
  keysToRemove.forEach((k) => localStorage.removeItem(k));
};

const handleCookieSkip = () => enterHome();

const enterHome = () => {
  const chatWs = createWebSocket("chatws", loginForm.username);
  const musicWs = createWebSocket("musicws", loginForm.username);
  useWsStore().setWsInstance("chatws", chatWs);
  useWsStore().setWsInstance("musicws", musicWs);
  router.push("/home");
};

const handleRegister = async () => {
  if (!registerForm.username || !registerForm.password) return;
  try {
    const params = { username: registerForm.username, password: registerForm.password };
    if (registerForm.nickname) params.nickname = registerForm.nickname;
    if (registerForm.email) params.email = registerForm.email;
    if (registerForm.qq) params.qq = registerForm.qq;
    await register(params);
    loginForm.username = registerForm.username;
    loginForm.password = registerForm.password;
    Object.assign(registerForm, { username: "", password: "", nickname: "", email: "", qq: "" });
    mode.value = "login";
  } catch (error) {
    console.error("注册失败:", error);
  }
};
</script>

<style scoped>
@keyframes bounce-in {
  0% { opacity: 0; transform: scale(0.9) translateY(10px); }
  100% { opacity: 1; transform: scale(1) translateY(0); }
}
@keyframes float {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-10px) rotate(5deg); }
}
</style>
