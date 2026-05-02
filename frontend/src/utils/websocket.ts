import { ElMessage } from "element-plus";
import { useWsStore } from "@/stores/websocket";
import type { ChatMessageRequest, MusicMessageRequest } from "@/types/request";

// 定义WS类型（仅支持chat/music，严格约束）
export type WsType = "chatws" | "musicws";
// 定义WS连接状态
export type WsState = "open" | "closed" | "error" | "connecting";
// 定义WS消息类型（聊天/音乐）
export type WsMessage = ChatMessageRequest | MusicMessageRequest;
// 定义WS实例返回结果
export interface WsInstance {
  ws: WebSocket | null;
  sendMessage: (data: WsMessage) => boolean;
  closeWs: () => void;
}

/**
 * WebSocket通用封装（适配聊天/音乐双服务）
 * @param type WS类型：chat / music
 * @param username 用户名（拼接在WS路径后，必填）
 * @returns WsInstance WS实例和操作方法
 */
export function createWebSocket(type: WsType, username: string): WsInstance {
  // 校验用户名
  if (!username || username.trim() === "") {
    ElMessage.error("请先登录，获取有效用户名！");
    return { ws: null, sendMessage: () => false, closeWs: () => {} };
  }

  // WS基础地址：开发环境从 .env 读取直连后端，生产环境走当前域名（由 nginx 代理）
  const wsBaseUrl = import.meta.env.VITE_APP_WS_URL
    || `${location.protocol === "https:" ? "wss:" : "ws:"}//${location.host}`;
  // WS完整路径：/chat/{username} 或 /music/{username}
  const wsUrl = `${wsBaseUrl}/${type}/${username.trim()}`;
  // 获取Pinia WS状态仓库
  const wsStore = useWsStore();

  // 初始化WS实例
  let ws: WebSocket | null = new WebSocket(wsUrl);
  // 重连定时器
  let reconnectTimer: NodeJS.Timeout | null = null;
  // 重连次数
  let reconnectCount = 0;
  // 最大重连次数
  const MAX_RECONNECT_COUNT = 5;

  // 更新WS状态到Pinia
  const updateWsState = (state: WsState, error = "") => {
    wsStore.setWsState({
      type,
      state,
      url: wsUrl,
      error,
    });
  };

  // 断线重连方法
  const reconnect = (): void => {
    if (reconnectCount >= MAX_RECONNECT_COUNT) {
      ElMessage.error(`【${type}】WebSocket重连失败，已达最大次数`);
      updateWsState("closed");
      ws = null;
      return;
    }
    reconnectCount++;
    ElMessage.warning(
      `【${type}】WebSocket断开，正在重连（${reconnectCount}/${MAX_RECONNECT_COUNT}）`,
    );
    // 3秒后重连
    reconnectTimer = setTimeout(() => {
      const newInstance = createWebSocket(type, username);
      ws = newInstance.ws;
    }, 3000);
  };

  // 连接成功回调
  ws.onopen = (): void => {
    reconnectCount = 0;
    reconnectTimer && clearTimeout(reconnectTimer);
    ElMessage.success(`【${type}】WebSocket连接成功：${wsUrl}`);
    updateWsState("open");
  };

  // 接收消息回调（统一解析JSON，分发到Pinia）
  ws.onmessage = (e: MessageEvent): void => {
    try {
      const message = JSON.parse(e.data);
      // 过滤非对象消息（如服务器发来的 false/true/数字/字符串等）
      if (typeof message !== "object" || message === null) {
        console.log(`【${type}】忽略非对象消息：`, message);
        return;
      }
      wsStore.receiveWsMessage({ type, message });
      console.log(`【${type}】收到WS消息：`, message);
    } catch (err) {
      const errorMsg = err instanceof Error ? err.message : "未知错误";
      ElMessage.error(`【${type}】WebSocket消息解析失败：${errorMsg}`);
      console.error(`【${type}】WS原始消息：`, e.data);
    }
  };

  // 连接关闭回调（非主动关闭则重连）
  ws.onclose = (e: CloseEvent): void => {
    reconnectTimer && clearTimeout(reconnectTimer);
    if (e.code !== 1000) {
      // 1000为正常关闭状态码
      updateWsState("error", `连接关闭：${e.reason || "未知原因"}`);
      reconnect();
    } else {
      ElMessage.info(`【${type}】WebSocket已主动关闭`);
      updateWsState("closed");
    }
  };

  // 连接错误回调
  ws.onerror = (e: Event): void => {
    const errorMsg = e instanceof ErrorEvent ? e.message : "连接错误";
    ElMessage.error(`【${type}】WebSocket连接错误：${errorMsg}`);
    updateWsState("error", errorMsg);
    // 错误时关闭连接，触发重连
    if (ws && ws.readyState === WebSocket.OPEN) {
      ws.close();
    }
  };

  // 发送消息方法（添加类型约束，判断连接状态）
  const sendMessage = (data: WsMessage): boolean => {
    if (!ws) {
      ElMessage.error(`【${type}】WebSocket未初始化`);
      return false;
    }
    if (ws.readyState !== WebSocket.OPEN) {
      ElMessage.warning(`【${type}】WebSocket未连接，无法发送消息`);
      return false;
    }
    try {
      const sendData = JSON.stringify(data);
      ws.send(sendData);
      wsStore.sendWsMessage({ type, message: data });
      console.log(`【${type}】发送WS消息：`, data);
      return true;
    } catch (err) {
      const errorMsg = err instanceof Error ? err.message : "发送失败";
      ElMessage.error(`【${type}】WebSocket发送消息失败：${errorMsg}`);
      return false;
    }
  };

  // 主动关闭WS方法
  const closeWs = (): void => {
    if (ws) {
      ws.close(1000, "用户主动关闭连接"); // 正常关闭，状态码1000
      ws = null;
    }
    reconnectTimer && clearTimeout(reconnectTimer);
    updateWsState("closed");
  };

  return { ws, sendMessage, closeWs };
}
