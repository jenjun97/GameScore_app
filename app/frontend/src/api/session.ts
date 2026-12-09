// 場次相關的 API（對應 GameScoreController 的第 1～4 支）
// 每個函式只負責發出請求，回傳 data 的部分
import { http } from './http';
import type {
  ApiResponse,
  CreateSessionRequest,
  CreateSessionResponse,
  Scoreboard,
  SessionItem,
} from '@/types/api';

/** 1. 查詢場次列表 GET /sessions */
export async function listSessions(): Promise<SessionItem[]> {
  const res = await http.get<ApiResponse<SessionItem[]>>('/sessions');
  return res.data.data;
}

/** 2. 建立場次 POST /sessions，回傳新場次的 id */
export async function createSession(request: CreateSessionRequest): Promise<number> {
  const res = await http.post<ApiResponse<CreateSessionResponse>>('/sessions', request);
  return res.data.data.id;
}

/** 3. 刪除場次（軟刪除）DELETE /sessions/{id} */
export async function deleteSession(id: number): Promise<void> {
  await http.delete(`/sessions/${id}`);
}

/** 4. 查詢記分表 GET /sessions/{id} */
export async function getScoreboard(id: number): Promise<Scoreboard> {
  const res = await http.get<ApiResponse<Scoreboard>>(`/sessions/${id}`);
  return res.data.data;
}
