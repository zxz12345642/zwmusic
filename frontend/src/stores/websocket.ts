import { defineStore } from "pinia";
// 引入工具函数中定义的联合类型
import type { WsType, WsState, WsMessage, WsInstance } from "@/utils/websocket";

// 定义WS单连接状态类型
export interface WsSingleState {
  state: WsState;
  url: string;
  error: string;
}

// 定义仓库完整状态类型
export interface WsStoreState {
  // 存储chatws/musicws双连接状态
  wsStates: Record<WsType, WsSingleState>;
  // 直接分类型存储WS消息（无冗余封装）
  chatMessagesReceive: WsMessage[];
  musicMessagesReceive: WsMessage[];
  chatMessagesSend: WsMessage[];
  musicMessagesSend: WsMessage[];
  // 存储WS实例与操作方法，支持全局调用send/close
  wsInstances: Record<WsType, WsInstance | null>;
}

export const useWsStore = defineStore("websocket", {
  state: (): WsStoreState => ({
    // 初始化双WS连接状态
    wsStates: {
      chatws: { state: "closed", url: "", error: "" },
      musicws: { state: "closed", url: "", error: "" },
    },
    // 直接初始化消息数组（存储原始WsMessage）
    chatMessagesReceive: [],
    musicMessagesReceive: [],
    chatMessagesSend: [],
    musicMessagesSend: [],
    // 初始化WS实例对象
    wsInstances: {
      chatws: null,
      musicws: null,
    },
  }),

  getters: {
    /**
     * 判断聊天WebSocket是否处于连接成功状态
     */
    isChatWsOpen: (state): boolean => state.wsStates.chatws.state === "open",

    /**
     * 判断音乐WebSocket是否处于连接成功状态
     */
    isMusicWsOpen: (state): boolean => state.wsStates.musicws.state === "open",

    /**
     * 获取指定类型的WS连接状态
     * @param type 连接类型 chatws / musicws
     */
    getWsStateByType: (state) => (type: WsType) => state.wsStates[type].state,

    /**
     * 获取指定类型的消息记录（直接返回原始WsMessage数组）
     * @param type 连接类型 chatws / musicws
     */
    getMessagesByType: (state) => (type: WsType) => {
      return type === "chatws"
        ? state.chatMessagesReceive
        : state.musicMessagesReceive;
    },

    /**
     * 获取指定类型的WS实例，用于全局调用send/close
     * @param type 连接类型 chatws / musicws
     */
    getWsInstance: (state) => (type: WsType) => state.wsInstances[type],
  },

  actions: {
    /**
     * 更新指定WS的连接状态、地址、错误信息
     * @param data 状态更新参数
     */
    setWsState(data: {
      type: WsType;
      state: WsState;
      url: string;
      error?: string;
    }) {
      this.wsStates[data.type] = {
        state: data.state,
        url: data.url,
        error: data.error || "",
      };
    },

    /**
     * 保存WS实例到仓库，实现全局共享操作方法
     * @param type 连接类型
     * @param instance createWebSocket返回的实例对象
     */
    setWsInstance(type: WsType, instance: WsInstance) {
      this.wsInstances[type] = instance;
    },

    /**
     * 记录发送的WebSocket消息（直接存储原始WsMessage）
     * @param data 包含连接类型与消息体
     */
    sendWsMessage(data: { type: WsType; message: WsMessage }) {
      if (data.type === "chatws") {
        this.chatMessagesSend.push(data.message);
      } else if (data.type === "musicws") {
        this.musicMessagesSend.push(data.message);
      }
    },

    /**
     * 记录接收的WebSocket消息（直接存储原始WsMessage）
     * @param data 包含连接类型与消息体
     */
    receiveWsMessage(data: { type: WsType; message: WsMessage }) {
      if (data.type === "chatws") {
        this.chatMessagesReceive.push(data.message);
      } else if (data.type === "musicws") {
        this.musicMessagesReceive.push(data.message);
      }
    },

    /**
     * 清空指定类型/全部的消息记录
     * @param type 可选，指定chatws/musicws，不传则清空所有
     */
    clearWsMessages(type?: WsType) {
      if (type === "chatws") {
        this.chatMessagesReceive = [];
        this.chatMessagesSend = [];
      } else if (type === "musicws") {
        this.musicMessagesReceive = [];
        this.musicMessagesSend = [];
      } else {
        // 不传type则清空所有消息
        this.chatMessagesReceive = [];
        this.musicMessagesReceive = [];
        this.chatMessagesSend = [];
        this.musicMessagesSend = [];
      }
    },

    /**
     * 主动关闭指定类型的WebSocket连接
     * @param type 连接类型 chatws / musicws
     */
    closeTargetWs(type: WsType) {
      const instance = this.wsInstances[type];
      if (instance) {
        // 调用实例自带的关闭方法
        instance.closeWs();
        // 清空仓库中存储的该实例
        this.wsInstances[type] = null;
      }
    },

    /**
     * 统一关闭所有WebSocket连接，适用于登出、页面卸载场景
     */
    closeAllWs() {
      (Object.keys(this.wsInstances) as WsType[]).forEach((type) => {
        this.closeTargetWs(type);
      });
    },

    /**
     * 重置指定/全部WS状态（不含消息记录）
     * @param type 可选，指定连接类型
     */
    resetWsState(type?: WsType) {
      const defaultState: WsSingleState = {
        state: "closed",
        url: "",
        error: "",
      };

      if (type) {
        this.wsStates[type] = { ...defaultState };
      } else {
        this.wsStates.chatws = { ...defaultState };
        this.wsStates.musicws = { ...defaultState };
      }
    },
    initChatMessagesReceive(messages: WsMessage[]) {
      this.chatMessagesReceive = messages;
    },
    initMusicMessagesReceive(messages: WsMessage[]) {
      this.musicMessagesReceive = messages;
    },
  },
});
