import service from "@/utils/request";
import {Result,MessageItem} from "./common";
export function getMessages(): Promise<Result<MessageItem[]>> {
    return service.get("/msg/getMsg");
}
export function getMessageByTime(time:string): Promise<Result<MessageItem[]>> {
    return service.get("/msg/getMsgByTime",{params:{ time }});
}
export function getMessageBySender(username:string): Promise<Result<MessageItem[]>> {
    return service.get("/msg/getMsgBySender", { params: { username } });
}