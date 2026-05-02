import { defineConfig } from "vite";
import vue from "@vitejs/plugin-vue";
import tailwindcss from "@tailwindcss/vite";
import { resolve } from "path";

export default defineConfig({
  plugins: [vue(), tailwindcss()],
  resolve: {
    alias: {
      "@": resolve(__dirname, "src"),
    },
  },
  server: {
    open: true,
    port: 3000,
    host: "0.0.0.0",
    // 新增：跨域代理配置
    proxy: {
      // 匹配所有以 /api 开头的请求
      "/api": {
        target: "http://localhost:8080", // 后端服务的真实地址（端口改你后端的实际端口）
        changeOrigin: true, // 开启跨域（必须）
        rewrite: (path) => path.replace(/^\/api/, ""), // 去掉 /api 前缀（关键！）
      },
    },
  },
});
