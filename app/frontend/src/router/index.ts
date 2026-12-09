// 路由設定：網址對應到哪個頁面
// 類似 Spring 的 @GetMapping("/sessions/{id}") 對應到某個 Controller 方法，
// 只是這裡對應到的是 views/ 裡的 .vue 頁面，而且換頁不會重新載入整個網頁
import {
  createRouter,
  createWebHashHistory,
  type RouteLocationNormalizedLoaded,
  type RouteLocationRaw,
} from 'vue-router';

// 擴充每個路由可以帶的額外資訊（meta），App.vue 的標題列會讀這些資訊
declare module 'vue-router' {
  interface RouteMeta {
    /** 標題列的文字；可以依網址動態產生（例如「修改第 2 局」） */
    title?: string | ((route: RouteLocationNormalizedLoaded) => string);
    /** 左上角「返回」要回到哪裡；沒有設定就不顯示返回按鈕 */
    back?: (route: RouteLocationNormalizedLoaded) => RouteLocationRaw;
  }
}

const router = createRouter({
  // 使用 hash 網址：.../#/sessions/3（# 後面才是頁面路徑）
  // 原因：前端放在 GitHub Pages，它不能像 Nginx 設定 try_files「找不到就回 index.html」；
  // 用一般網址的話，在記分表頁按重新整理，GitHub Pages 找不到 /sessions/3 這個檔案就會 404。
  // # 後面的部分瀏覽器不會送給伺服器，所以不管哪一頁，伺服器都只會收到 index.html 的請求
  history: createWebHashHistory(),
  routes: [
    {
      path: '/',
      name: 'sessionList',
      // 用到這頁才下載它的程式（延遲載入），首頁會比較快
      component: () => import('@/views/SessionListView.vue'),
      meta: { title: '遊戲記分表' },
    },
    {
      // 人數用 query 傳：/sessions/new?playerCount=4
      path: '/sessions/new',
      name: 'sessionCreate',
      component: () => import('@/views/SessionCreateView.vue'),
      meta: { title: '建立場次', back: () => ({ name: 'sessionList' }) },
    },
    {
      // :id 類似 Spring 的 {id}（@PathVariable）
      path: '/sessions/:id',
      name: 'scoreboard',
      component: () => import('@/views/ScoreboardView.vue'),
      meta: { title: '遊戲記分表', back: () => ({ name: 'sessionList' }) },
    },
    {
      path: '/sessions/:id/rounds/:roundNo/edit',
      name: 'roundEdit',
      component: () => import('@/views/RoundEditView.vue'),
      meta: {
        title: (route) => `修改第 ${route.params.roundNo} 局`,
        back: (route) => ({ name: 'scoreboard', params: { id: route.params.id } }),
      },
    },
    {
      // 其他找不到的網址一律回首頁
      path: '/:pathMatch(.*)*',
      redirect: '/',
    },
  ],
});

export default router;
