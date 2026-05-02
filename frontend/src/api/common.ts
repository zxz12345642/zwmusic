export interface Result<T = any> {
    code: number;
    message: string;
    data: T;
    timeStamp: number;
}
export interface MessageItem {
    timeStamp: number; // 注意字段名是 timeStamp（首字母小写）
    sender: string | null; // 可以是字符串或 null
    recipient: string | null; // 可以是字符串或 null
    content: string; // 必传的字符串
}
export interface MusicItem {
    songid: string;
    name: string;
    singer: string;
}