import { createApp } from "vue";
import { createPinia } from "pinia";
import ElementPlus from "element-plus";
import "element-plus/dist/index.css";
import "./style.css";
// 引入Element Plus图标（可选，后续开发用）
import * as ElementPlusIconsVue from "@element-plus/icons-vue";

import App from "./App.vue";
import { useUserStore } from "@/stores/user";
import router from "./router/index";
// 创建Vue应用
const app = createApp(App);

// 注册Pinia（状态管理）
app.use(createPinia());

// 注册Element Plus
app.use(ElementPlus);

// 全局注册Element Plus图标（按需使用，如<el-icon><Search /></el-icon>）
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component);
}

// 初始化用户状态（页面刷新恢复登录状态）
const userStore = useUserStore();
userStore.initUserFromLocal();
app.use(router)
// 挂载应用
app.mount("#app");

console.log("ZWMusic Vue3+TS项目启动成功！");
