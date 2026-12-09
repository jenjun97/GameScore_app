// 和後端 DTO 一一對應的型別
// TypeScript 的 interface 就像 Java 的 record：只描述「資料長什麼樣子」，編譯後會完全消失

/** 所有 API 統一的回傳格式（對應 ApiResponse.java） */
export interface ApiResponse<T> {
  /** 狀態碼，和 HTTP status 相同 */
  code: number;
  /** 訊息 */
  message: string;
  /** 回傳資料，沒有資料時為 null */
  data: T;
}

/** 場次列表的單筆資料（對應 SessionItemResponse.java） */
export interface SessionItem {
  id: number;
  sessionName: string;
  /** 建立時間，格式 yyyy-MM-dd HH:mm:ss */
  createdAt: string;
}

/** 建立場次的請求（對應 CreateSessionRequest.java） */
export interface CreateSessionRequest {
  sessionName: string;
  /** 玩家名稱，依座位順序 */
  playerNames: string[];
}

/** 建立場次的回應（對應 CreateSessionResponse.java） */
export interface CreateSessionResponse {
  id: number;
}

/** 記分表中的玩家與總分（對應 PlayerTotalResponse.java） */
export interface PlayerTotal {
  id: number;
  seatNo: number;
  playerName: string;
  totalScore: number;
}

/** 某位玩家在某一局的分數（對應 ScoreItemResponse.java） */
export interface ScoreItem {
  playerId: number;
  /** 贏為正、輸為負 */
  score: number;
}

/** 記分表中的某一局（對應 RoundScoresResponse.java） */
export interface RoundScores {
  roundNo: number;
  scores: ScoreItem[];
}

/** 記分表（對應 ScoreboardResponse.java） */
export interface Scoreboard {
  id: number;
  sessionName: string;
  createdAt: string;
  roundCount: number;
  players: PlayerTotal[];
  rounds: RoundScores[];
}

/** 某位玩家這一局的輸分（對應 LossItemRequest.java） */
export interface LossItem {
  playerId: number;
  /** 輸分（正整數）；贏家給 null */
  loss: number | null;
}

/** 新增或修改一局的請求（對應 RoundRequest.java） */
export interface RoundRequest {
  losses: LossItem[];
}

/** 新增一局的回應（對應 AddRoundResponse.java） */
export interface AddRoundResponse {
  roundNo: number;
}

/** 查詢某一局時，某位玩家的分數（對應 RoundScoreItemResponse.java） */
export interface RoundScoreItem {
  playerId: number;
  playerName: string;
  score: number;
}

/** 查詢某一局的回應（對應 RoundResponse.java） */
export interface Round {
  roundNo: number;
  scores: RoundScoreItem[];
}
