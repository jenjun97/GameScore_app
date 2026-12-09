// 每一局相關的 API（對應 GameScoreController 的第 5～7 支）
import { http } from './http';
import type { AddRoundResponse, ApiResponse, Round, RoundRequest } from '@/types/api';

/** 5. 新增一局 POST /sessions/{id}/rounds，回傳新增的局數 */
export async function addRound(sessionId: number, request: RoundRequest): Promise<number> {
  const res = await http.post<ApiResponse<AddRoundResponse>>(
    `/sessions/${sessionId}/rounds`,
    request,
  );
  return res.data.data.roundNo;
}

/** 6. 查詢某一局 GET /sessions/{id}/rounds/{roundNo} */
export async function getRound(sessionId: number, roundNo: number): Promise<Round> {
  const res = await http.get<ApiResponse<Round>>(`/sessions/${sessionId}/rounds/${roundNo}`);
  return res.data.data;
}

/** 7. 修改某一局 PUT /sessions/{id}/rounds/{roundNo} */
export async function updateRound(
  sessionId: number,
  roundNo: number,
  request: RoundRequest,
): Promise<void> {
  await http.put(`/sessions/${sessionId}/rounds/${roundNo}`, request);
}
