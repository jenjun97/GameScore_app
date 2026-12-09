// Vite 設定檔：開發伺服器、打包方式都在這裡設定
// （角色類似後端的 application.properties + pom.xml 的 build 設定）
import { fileURLToPath, URL } from 'node:url';
import { defineConfig } from 'vite';
import vue from '@vitejs/plugin-vue';
// Vuetify 元件自動引入：template 裡用到 <v-btn> 時，自動 import 元件和它的 CSS，
// 不用每個頁面都手動 import，而且只會打包有用到的元件
import vuetify from 'vite-plugin-vuetify';

export default defineConfig({
  // 打包後 index.html 用「相對路徑」載入 JS、CSS（./assets/...）
  // 原因：GitHub Pages 的網址是 https://jenjun97.github.io/GameScore_web/，網站不在網域的最上層；
  // 用預設的 '/' 會去找 https://jenjun97.github.io/assets/...，找不到檔案，畫面全白。
  // 用 './' 不管放在哪個資料夾、repo 改名都能用（搭配 router 的 hash 網址，頁面永遠是同一個 index.html）
  base: './',
  plugins: [vue(), vuetify({ autoImport: true })],
  resolve: {
    alias: [
      // 讓 import 可以寫 '@/api/session'，代表 src/api/session
      { find: '@', replacement: fileURLToPath(new URL('./src', import.meta.url)) },
      // vue-router 改用官方的「單一檔案版」
      // 原因：vue-router 5.5 預設版拆成好幾個小檔，打包工具（rolldown）會把其中一段複製兩份，
      // 頁面拿到的 useRoute() 是 undefined，記分表整頁打不開；單一檔案版沒有這個問題
      {
        find: /^vue-router$/,
        replacement: fileURLToPath(
          new URL('./node_modules/vue-router/dist/vue-router.esm-browser.prod.js', import.meta.url),
        ),
      },
    ],
  },
  server: {
    // 開發時的網址：http://localhost:5173
    port: 5173,
    proxy: {
      // 開發時把 /api 開頭的請求轉給本機的 Spring Boot（port 8080）
      // 瀏覽器只看到 5173 一個來源，所以不會有跨域（CORS）問題
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
  build: {
    // 正式打包不輸出 sourcemap，瀏覽器就看不到原始碼和註解
    sourcemap: false,
    // 壓縮 JS 時會移除所有註解
    minify: true,
  },
});
