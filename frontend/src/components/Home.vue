<template>
  <div class="min-h-screen bg-gradient-to-br from-fuchsia-200 via-pink-200 to-purple-200 relative overflow-hidden">
    <!-- Sanrio风格密集装饰 -->
    <span class="absolute top-4 left-8 text-2xl opacity-25 select-none animate-pulse">🐰</span>
    <span class="absolute top-8 right-12 text-xl opacity-20 select-none" style="animation: float 6s ease-in-out infinite">🎀</span>
    <span class="absolute top-16 left-16 text-lg opacity-15 select-none" style="animation: float 5s ease-in-out 0.5s infinite">💝</span>
    <span class="absolute top-5 right-28 text-2xl opacity-20 select-none" style="animation: float 7s ease-in-out 1s infinite">💕</span>
    <span class="absolute top-1/4 left-5 text-xl opacity-15 select-none" style="animation: float 8s ease-in-out 0.3s infinite">🌸</span>
    <span class="absolute top-1/4 right-5 text-lg opacity-15 select-none" style="animation: float 6s ease-in-out 1.2s infinite">✨</span>
    <span class="absolute top-1/3 right-10 text-xl opacity-20 select-none" style="animation: float 7s ease-in-out 2s infinite">💖</span>
    <span class="absolute top-1/2 left-4 text-sm opacity-12 select-none" style="animation: float 6s ease-in-out 0.7s infinite">🩷</span>
    <span class="absolute top-2/3 right-4 text-lg opacity-15 select-none" style="animation: float 8s ease-in-out 1.8s infinite">🪷</span>
    <span class="absolute bottom-20 left-12 text-xl opacity-20 select-none" style="animation: float 5s ease-in-out 1.5s infinite">💗</span>
    <span class="absolute bottom-12 right-14 text-2xl opacity-20 select-none" style="animation: float 7s ease-in-out 0.4s infinite">🌟</span>
    <span class="absolute bottom-8 left-24 text-lg opacity-15 select-none" style="animation: float 6s ease-in-out 2.2s infinite">💜</span>
    <span class="absolute bottom-4 right-6 text-xl opacity-20 select-none" style="animation: float 5s ease-in-out 1s infinite">🐰</span>
    <span class="absolute top-2 left-1/4 text-xs opacity-10 select-none" style="animation: float 4s ease-in-out 0.2s infinite">♡</span>
    <span class="absolute top-10 left-1/3 text-xs opacity-10 select-none" style="animation: float 4.5s ease-in-out 1.3s infinite">♡</span>
    <span class="absolute bottom-10 right-1/4 text-xs opacity-10 select-none" style="animation: float 3.5s ease-in-out 0.9s infinite">♡</span>
    <span class="absolute top-1/2 right-1/3 text-xs opacity-10 select-none" style="animation: float 4s ease-in-out 2s infinite">♡</span>
    <!-- Sanrio圆点 -->
    <div class="absolute top-12 left-12 w-2 h-2 rounded-full bg-fuchsia-300/20"></div>
    <div class="absolute top-24 right-10 w-3 h-3 rounded-full bg-pink-300/20"></div>
    <div class="absolute bottom-24 left-8 w-2 h-2 rounded-full bg-fuchsia-300/20"></div>
    <div class="absolute bottom-10 right-10 w-2.5 h-2.5 rounded-full bg-purple-300/20"></div>

    <!-- 左右排版主体 -->
    <div class="flex h-screen p-2.5 gap-2.5">
      <!-- 左侧：聊天板块 -->
      <div class="flex-[5] flex flex-col min-w-0">
        <Chat />
      </div>

      <!-- 右侧：音乐板块 -->
      <div class="flex-[4] flex flex-col min-w-0 overflow-y-auto scrollbar-thin">
        <MusicHome />
      </div>
    </div>
  </div>
</template>

<script setup>
import Chat from "./chat/Chat.vue";
import MusicHome from "./music/MusicHome.vue";
</script>

<style scoped>
@keyframes float {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-10px) rotate(5deg); }
}
.scrollbar-thin::-webkit-scrollbar { width: 5px; }
.scrollbar-thin::-webkit-scrollbar-track { background: transparent; }
.scrollbar-thin::-webkit-scrollbar-thumb { background: #F0B8D0; border-radius: 3px; }
</style>
