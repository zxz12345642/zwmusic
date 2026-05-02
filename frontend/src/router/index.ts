// 1. 从 vue-router 中导入所需方法
import { createRouter, createWebHistory } from "vue-router";

import Login from "@/components/Login.vue";

// 3. 定义路由规则：路径与组件的映射关系
const routes = [
  {
    path: "/", // 访问路径
    name: "Login", // 路由名称（可选，用于命名路由跳转）
    component: Login, // 对应的页面组件
  },
  {
    path: "/home",
    name: "Home",
    component: () => import("@/components/Home.vue"), // 使用动态导入实现路由懒加载
  }
];

// 4. 创建路由实例
const router = createRouter({
  history: createWebHistory(),
  routes, // 传入路由规则
});

// 5. 导出路由实例，供 main.js 挂载
export default router;
