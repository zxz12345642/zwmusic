import request from "@/utils/request";
import { Result } from "@/api/common";
import { LoginRequest, RegisterRequest, UserInfo } from "@/types/request";
import { useUserStore } from "@/stores/user";
// ✅ 移除顶层的 userStore 创建（错误点）

/**
 * 登录接口（修正后）
 * @param data 登录参数
 * @returns Promise<Result<UserInfo>>
 */
export function login(data: LoginRequest): Promise<Result<UserInfo>> {
  const userStore = useUserStore();
  return request.post("/user/login", data).then((res: Result<UserInfo>) => {
    if (res.code === 200 && res.data?.token) {
      userStore.loginSuccess(res.data.token, res.data);
    }
    return res;
  });
}

export function register(data: RegisterRequest): Promise<Result<null>> {
  return request.post("/user/register", data);
}
