/// <reference types="vite/client" />

// 声明Vue单文件组件类型（解决import .vue文件TS报错）
declare module "*.vue" {
  import type { DefineComponent } from "vue";
  const component: DefineComponent<{}, {}, any>;
  export default component;
}

// 声明环境变量类型（适配.env.development中的VITE_*变量，有代码提示）
interface ImportMetaEnv {
  readonly VITE_APP_BASE_URL: string; // 前端基础地址
  readonly VITE_APP_WS_URL: string; // WebSocket基础地址
}

// 扩展ImportMeta类型
interface ImportMeta {
  readonly env: ImportMetaEnv;
}

// 声明全局通用类型
declare type Nullable<T> = T | null;
declare type NonNullable<T> = T extends null | undefined ? never : T;
declare type Recordable<T = any> = Record<string, T>;
