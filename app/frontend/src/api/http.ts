// axios 共用設定：所有 API 都從這裡發出
// 角色類似後端的 RestTemplate / RestClient 加上一個統一的錯誤處理
import axios, { AxiosError } from 'axios';
import { notifyError } from '@/composables/useNotify';
import type { ApiResponse } from '@/types/api';

/**
 * 共用的 axios 實例，網址前面自動加上 API 網址
 * API 網址寫在設定檔（類似後端的 application-dev / application-prod.properties）：
 * - 本機開發（npm run dev）讀 .env.development：/api，由 Vite proxy 轉給本機後端
 * - 正式打包（npm run build）讀 .env.production：Linode 的 https 網址 + /gamescore/api
 */
export const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  // 10 秒沒回應就當作失敗
  timeout: 10000,
});

// 回應攔截器：只處理「失敗」的情況（類似後端的 GlobalExceptionHandler，但在前端）
// 後端回傳 400 / 404 / 500 時，把後端的 message 跳出來給使用者看
http.interceptors.response.use(
  (response) => response,
  (error: AxiosError<ApiResponse<null>>) => {
    // 有收到後端回應：顯示後端的訊息；沒收到（後端沒開、網路斷了）：顯示通用訊息
    const message = error.response?.data?.message ?? '無法連線到伺服器，請稍後再試';
    notifyError(message);
    // 繼續往外丟，讓呼叫的頁面知道失敗了（例如解除按鈕的 loading）
    return Promise.reject(error);
  },
);
