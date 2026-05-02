import service from "@/utils/request";
import { Result } from "./common";
import { CookieRequest } from "@/types/request";
export function getCookie(username:string): Promise<Result<{ cookie: string }>> {
  return service
    .get("/cookie", { params: { username } })
    .then((response: Result<Record<string, string>>) => {
      const { code, message, data: rawCookieData, timeStamp } = response;
      const cookieStr = Object.entries(rawCookieData)
        .map(([key, value]) => `${key}=${value}`) // 每个字段转成 key=value
        .join("; "); // 用分号分隔，符合 cookie 格式
      return {
        code,
        message,
        data: {
          cookie: cookieStr, // 只对外暴露整合后的 cookie 字符串
        },
        timeStamp
      };
    });
}
export function setCookie(cookieRequest: CookieRequest): Promise<Result<null>> {
  return service.post("/cookie",  cookieRequest );
}