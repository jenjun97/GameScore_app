// jQuery 預先引入備用，目前沒有頁面用到
//
// 使用規則：
// 1. 只用在 Vue 沒有管理的 DOM（例如第三方套件產生的元素）
// 2. Vue 或 Vant 有對應做法時，優先用它們（例如顯示/隱藏用 v-if、事件用 @click）
// 3. 一律透過這個檔案取用，不要在頁面裡直接 import 'jquery'
//
// 為什麼要這樣限制：Vue 會依資料自動重畫畫面，如果用 jQuery 直接改 Vue 管理的 DOM，
// 下次 Vue 重畫時，jQuery 改的東西可能會被蓋掉，或和 Vue 的資料對不上。
import $ from 'jquery';

/** 取得 jQuery，用法：const { $ } = useJQuery(); */
export function useJQuery() {
  return { $ };
}
