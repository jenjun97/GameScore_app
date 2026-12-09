/// <reference types="vite/client" />

// 告訴 TypeScript：.env 設定檔裡有哪些變數、是什麼型別
interface ImportMetaEnv {
  /** API 網址的開頭，例如 /api 或 https://…/gamescore/api */
  readonly VITE_API_BASE_URL: string;
}

interface ImportMeta {
  readonly env: ImportMetaEnv;
}
