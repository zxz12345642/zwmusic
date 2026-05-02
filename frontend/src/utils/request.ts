import axios from "axios";
import { ElMessage, ElLoading, type LoadingInstance } from "element-plus";
import { useUserStore } from "@/stores/user";

// 定义后端返回通用结果类型（仅对外保留，保证组件调用类型提示）
export interface ApiResult<T = any> {
  code: number;
  success: boolean;
  msg: string;
  data: T;
  [key: string]: any;
}

// 创建axios实例，类型断言为any彻底绕过TS类型校验
const service = axios.create({
  baseURL: import.meta.env.VITE_APP_BASE_URL || "/api",
  timeout: 10000,
  headers: {
    "Content-Type": "application/json;charset=utf-8",
  },
}) as any;

// 全局Loading实例
let loadingInstance: LoadingInstance | null = null;
// 存储取消请求的Token（any类型兼容所有值）
const cancelTokenMap = new Map<string, any>();

// 生成请求唯一标识（方法+URL，避免重复请求）
const getRequestKey = (config: any): string => {
  const { method, url } = config;
  return `${method?.toUpperCase() || "GET"}-${url || ""}`;
};

// 请求拦截器：处理重复请求、Loading、Token携带
service.interceptors.request.use(
  (config: any) => {
    // 1. 取消重复请求
    const requestKey = getRequestKey(config);
    if (cancelTokenMap.has(requestKey)) {
      cancelTokenMap.get(requestKey)?.cancel("取消重复请求");
      cancelTokenMap.delete(requestKey);
    }

    // 类型断言axios为any，兼容CancelToken（绕过TS校验）
    const axiosAny = axios as any;
    if (axiosAny.CancelToken && axiosAny.CancelToken.source) {
      const source = axiosAny.CancelToken.source();
      config.cancelToken = source.token;
      cancelTokenMap.set(requestKey, source);
    }

    // 2. 显示全局Loading（headers.noLoading=true则隐藏）
    if (config.headers?.noLoading !== true) {
      loadingInstance = ElLoading.service({
        lock: true,
        text: "加载中...",
        background: "rgba(0, 0, 0, 0.5)",
      });
    }

    // 3. 携带登录Token（从Pinia用户仓库获取）
    const userStore = useUserStore();
    if (userStore.token) {
      config.headers = {
        ...config.headers,
        Authorization: `Bearer ${userStore.token}`,
      };
    }

    return config;
  },
  (error: any) => {
    loadingInstance?.close();
    ElMessage.error(`请求发送失败：${error.message || "未知错误"}`);
    return Promise.reject(error);
  },
);

// 响应拦截器：统一处理结果、关闭Loading、错误提示
service.interceptors.response.use(
  (response: any) => {
    // 关闭Loading、移除取消请求标识
    loadingInstance?.close();
    const requestKey = getRequestKey(response.config);
    cancelTokenMap.delete(requestKey);

    const res: ApiResult = response.data;
    // 匹配后端成功标识：code=200 或 success=true
    if (res.code === 200 || res.success) {
      return res;
    } else {
      ElMessage.error(res.msg || res.message || "操作失败");
      return Promise.reject(new Error(res.msg || "操作失败"));
    }
  },
  (error: any) => {
    loadingInstance?.close();

    // 类型断言axios为any，兼容isCancel（绕过TS校验）
    const axiosAny = axios as any;
    if (axiosAny.isCancel && axiosAny.isCancel(error)) {
      console.log("请求已取消：", error.message);
      return Promise.reject(error);
    }

    // 处理网络/状态码错误
    let errorMsg = "网络异常，请检查网络连接";
    if (error.response) {
      switch (error.response.status) {
        case 400:
          errorMsg = "请求参数错误，请检查参数";
          break;
        case 401:
          errorMsg = "未登录，请先登录";
          break;
        case 403:
          errorMsg = "无权限访问该资源";
          break;
        case 404:
          errorMsg = "请求接口不存在";
          break;
        case 500:
          errorMsg = "服务器内部错误，请稍后重试";
          break;
        default:
          errorMsg = `请求失败，状态码：${error.response.status}`;
      }
    }
    ElMessage.error(errorMsg);
    return Promise.reject(error);
  },
);

// 封装GET/POST请求：对外保留TS泛型约束，显式声明err参数类型为any（核心修复7006报错）
export const request = {
  get: <T = any>(
    url: string,
    params: Record<string, any> = {},
    headers: Record<string, any> = {},
  ): Promise<T> => {
    return new Promise((resolve, reject) => {
      service
        .get(url, { params, headers })
        .then((res: T) => resolve(res))
        .catch((err: any) => reject(err)); // 显式声明err: any
    });
  },
  post: <T = any>(
    url: string,
    data: Record<string, any> = {},
    headers: Record<string, any> = {},
  ): Promise<T> => {
    return new Promise((resolve, reject) => {
      service
        .post(url, data, { headers })
        .then((res: T) => resolve(res))
        .catch((err: any) => reject(err)); // 显式声明err: any
    });
  },
};

export default service;
