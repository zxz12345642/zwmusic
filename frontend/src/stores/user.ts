import { defineStore } from "pinia";
import type { UserInfo } from "@/types/request"; // 引入UserInfo接口

// 定义仓库状态类型
interface UserState {
  token: string;
  userInfo: UserInfo; // 约束为严格的UserInfo类型（必含username）
  isLogin: boolean;
}

export const useUserStore = defineStore("user", {
  state: (): UserState => ({
    token: "",
    // 初始化必含username: ''，符合UserInfo接口约束（核心基础）
    userInfo: { username: "", token: "" },
    isLogin: false,
  }),
  getters: {
    // 若有getter可保留，无则删除
    getUsername: (state) => state.userInfo.username,
    getToken: (state) => state.token,
    getNickname: (state) => state.userInfo.nickname||state.userInfo.username
  },
  actions: {
    setUserState(data: { token?: string; userInfo?: Partial<UserInfo> }) {
      this.token = data.token || "";
      // 核心修复：解构原有userInfo（含username: ''）+ 合并新数据，保证username始终存在
      this.userInfo = { ...this.userInfo, ...data.userInfo };
      // 登录状态由token是否存在决定，符合业务逻辑
      this.isLogin = !!this.token;
      // 持久化到本地（保留原有逻辑）
      localStorage.setItem(
        "zwmusic-user",
        JSON.stringify({
          token: this.token,
          userInfo: this.userInfo,
        }),
      );
    },
    initUserFromLocal() {
      // 1. 读取本地缓存的用户数据
      const localUserStr = localStorage.getItem("zwmusic-user");
      if (!localUserStr) return; // 无缓存直接返回，不更新状态

      // 2. 解析缓存数据（做异常兜底，避免缓存损坏）
      let localUser: { token?: string; userInfo?: Partial<UserInfo> };
      try {
        localUser = JSON.parse(localUserStr);
      } catch (err) {
        localStorage.removeItem("zwmusic-user"); // 缓存损坏则清除
        return;
      }

      // 3. 复用已有的setUserState更新状态（保证逻辑一致性，无需重复写状态更新）
      this.setUserState(localUser);
    },
    // 示例：登录成功后设置用户信息（符合类型约束）
    loginSuccess(token: string, userInfo: Partial<UserInfo>) {
      this.setUserState({ token, userInfo });
    },
    // 示例：退出登录（重置为初始状态，仍符合约束）
    logout() {
      this.token = "";
      this.userInfo = { username: "", token: "" }; // 重置仍保留username: ''
      this.isLogin = false;
      localStorage.removeItem("zwmusic-user");
    },
    // 修复第29行：从本地加载用户信息（保证赋值的是合法UserInfo类型）
    loadUserFromLocal() {
      const localData = localStorage.getItem("zwmusic-user");
      if (localData) {
        const { token, userInfo } = JSON.parse(localData);
        // 核心修复：通过类型断言+默认值，确保赋值的userInfo含username
        this.token = token || "";
        this.userInfo = { username: "", ...(userInfo || {}) }; // 合并默认值，避免空对象
        this.isLogin = !!this.token;
      }
    },
  },
});
