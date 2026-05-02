import service from "@/utils/request";
import { Result } from "./common";
import { LyricResponse,SearchRequest } from "@/types/request";
export function getLyric(songId: string): Promise<Result<LyricResponse>> {
  return service.get("/music/lyric", { params: { songId } });
}
export function search(searchRequest: SearchRequest): Promise<Result<any>> {
  return service.get("/music/search", { params: searchRequest });
}
export function userDetail(username: string): Promise<Result<any>> {
  return service.get("/music/userDetail", { params: { username } });
}
export function playList(username: string, playListId: string): Promise<Result<any>> {
  return service.get("/music/playlist", { params: { username, playListId } });
}