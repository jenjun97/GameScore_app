// 全站共用的提示訊息（畫面下方跳出的小訊息條）
// 任何頁面或 api/http.ts 呼叫 notifyError('...')，App.vue 裡的 <v-snackbar-queue> 就會顯示出來
import { ref } from 'vue';

/** 一則提示訊息 */
export interface NotifyMessage {
  text: string;
  color: 'success' | 'error';
}

// 放在函式外面：整個網站只有一份，所有頁面共用（類似 Spring 的 singleton bean）
const messages = ref<NotifyMessage[]>([]);

/** 顯示成功訊息（綠色） */
export function notifySuccess(text: string) {
  messages.value.push({ text, color: 'success' });
}

/** 顯示錯誤訊息（紅色） */
export function notifyError(text: string) {
  messages.value.push({ text, color: 'error' });
}

/** 給 App.vue 用：取得訊息佇列 */
export function useNotify() {
  return { messages };
}
