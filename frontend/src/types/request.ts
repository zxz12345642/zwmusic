import { MusicItem } from "@/api/common";

// ************************ 用户模块 ************************
// 登录请求参数（匹配后端LoginRequest）
export interface LoginRequest {
  username: string;
  password: string;
}

// 注册请求参数（匹配后端RegisterRequest，可选参数加?）
export interface RegisterRequest {
  username: string;
  password: string;
  qq?: Nullable<string>;
  email?: Nullable<string>;
  nickname?: Nullable<string>;
}

// 用户信息响应
export interface UserInfo {
  token: string;
  username: string; // 必选（核心，用户唯一标识）
  nickname?: string; // 可选
  qq?: string; // 可选
}

// ************************ Cookie模块 ************************
// Cookie请求参数（匹配后端CookieRequest）
export interface CookieRequest {
  username: string;
  cookie: string;
}

// 歌单请求参数
export interface PlayListRequest {
  playListId: string;
  username: string;
}

// 搜索请求参数
export interface SearchRequest {
  key: string;
  t: number; // 搜索类型
}

// 歌曲链接请求参数
export interface SongUrlRequest {
  songId: string;
  songName: string;
  singer: string;
}

// ************************ WebSocket模块 ************************
// 聊天WS消息请求（匹配后端ChatMessageRequest）
export interface ChatMessageRequest {
  type: string;
  timeStamp: number;
  sender: string;
  recipient?: string;
  content: string;
}

// 音乐WS消息请求（匹配后端MusicMessageRequest，前端发送的消息）
export interface MusicMessageRequest {
  type: string;
  timeStamp: number;
  sender: string;
  recipient?: string;
  music: MusicItem;
  time?: Nullable<number>;
  index?: Nullable<number>;
}
export interface LyricResponse {
  songmid: string;
  rawLyric: string;
  lyricMap: Recordable<string>;
  transMap?: Recordable<string>;
}

export interface SongUrlResult {
  songId: string; // 对应后端的songId
  playUrl: string; // 对应后端的playUrl（核心：歌曲播放URL）
  songName: string; // 对应后端的songName
  singer: string; // 对应后端的singer
}