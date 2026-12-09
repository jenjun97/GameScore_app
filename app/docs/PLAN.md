# GameScore 重構規劃（已確認版）

把 GameRecord_app（Spring Boot + Thymeleaf）重構成前後端分離。
功能和舊版完全相同：建立場次（2～8 人）、記輸分（贏家留空，自動計算）、修改某局、刪除場次。不需要登入，舊資料不搬。

## 1. 整體架構

```
GameScore_ai_app/
├── backend/    Spring Boot 4.0.x + Java 25 + Maven（mvnw）
├── frontend/   Vue 3 + TypeScript + Vite + Vuetify 4（2026-11-12 由 Vant 改為 Vuetify）
├── db/         ddl.sql（已定稿）
└── docs/       PLAN.md、專案說明與 Vue 學習文件、Swagger 使用教學
```

部署：Nginx 提供前端靜態檔，並把 `/api` 轉送到 Spring Boot jar。

## 2. 資料庫（MySQL 8，db/ddl.sql）

| 表 | 說明 | 重點 |
|---|---|---|
| t_session | 場次 | session_name(50)、is_deleted、created_at、updated_at |
| t_player | 玩家 | fk_session_id、seat_no、player_name(20)；UNIQUE(fk_session_id, seat_no) |
| t_score | 每局每人分數 | fk_session_id、fk_player_id、round_no、score；UNIQUE(fk_player_id, round_no) |

- 主鍵是 BIGINT 自增 id，對外也用 id
- 建立實體 FK，DATETIME 存台灣時間，DDL 有繁中 COMMENT
- 新增一局時用 `SELECT ... FOR UPDATE` 鎖住場次，避免局數重複

## 3. API（RESTful，前綴 /api（2026-11-19 拿掉 v1），JSON 用 camelCase）

統一回傳 `{ code, message, data }`，code 和 HTTP status 相同（200 / 400 / 404 / 500）。

| # | Method | URL | Service |
|---|---|---|---|
| 1 | GET | /sessions | ListSessionService |
| 2 | POST | /sessions | CreateSessionService |
| 3 | DELETE | /sessions/{id} | DeleteSessionService |
| 4 | GET | /sessions/{id} | GetScoreboardService |
| 5 | POST | /sessions/{id}/rounds | AddRoundService |
| 6 | GET | /sessions/{id}/rounds/{roundNo} | GetRoundService |
| 7 | PUT | /sessions/{id}/rounds/{roundNo} | UpdateRoundService |

- 計分在後端：losses 中剛好一位是 null（贏家），其他人 ≥ 1；輸家記 -loss，贏家拿到總和
- Swagger UI（springdoc）只在 dev 開啟

## 4. 後端 coding style

```
com.gamescore
├── GameScoreApplication.java
├── controller/   GameScoreController（7 支 API 都在這裡）
├── service/      一個 API 一個 Service
├── component/    Big2ScoreCalculator（共用的計分規則）
├── repository/   SessionRepository、PlayerRepository、ScoreRepository
├── entity/       Session、Player、Score
├── dto/          所有 request / response record（不分子資料夾）
├── exception/    BusinessException、GlobalExceptionHandler
└── config/       SwaggerConfig
```

> 實作時的調整：
> - 不需要 CorsConfig：開發時由 Vite proxy、正式環境由 Nginx 轉送 /api，前後端是同一個來源，不會有跨域問題
> - 本機 dev 的 port 是 8080，正式環境是 8081（2026-11-12 使用者指定）

- Service：一個 Service 只有一個 public method，名稱是 `execute`；主要流程寫在 execute，每個 private method 只做一件事
- Service 直接寫 class，不拆 interface；DI 用欄位 `@Autowired`
- DTO 用 Java record，搭配 Bean Validation（@NotBlank、@Size 等）
- 資料存取只用 Spring Data JPA；有寫入的 Service 加 `@Transactional`
- 註解用繁中：class 和 public method 寫 Javadoc，execute 內用「// 1. // 2.」標出步驟，private method 寫一行說明
- 設定檔：application.properties + dev/prod profile，和舊專案相同

## 5. 前端 coding style

```
frontend/src/
├── main.ts、App.vue
├── router/index.ts
├── api/          http.ts（axios、統一處理錯誤）、session.ts、round.ts
├── types/        和後端 DTO 對應的型別
├── views/        SessionListView、SessionCreateView、ScoreboardView、RoundEditView
├── components/   共用元件
├── composables/  共用邏輯（jQuery 只能放在這裡）
└── utils/
```

| 路由 | 頁面 |
|---|---|
| / | SessionListView：歷史場次、選人數、新增 |
| /sessions/new?playerCount=N | SessionCreateView：場名、玩家名稱 |
| /sessions/:id | ScoreboardView：總分、輸入輸分、歷史分數 |
| /sessions/:id/rounds/:roundNo/edit | RoundEditView：原輸分和新輸分 |

- Composition API + `<script setup lang="ts">`，不用 Pinia
- ESLint + Prettier：單引號、加分號、縮排 2 格
- jQuery 預先引入備用：只用在 Vue 沒有管理的 DOM，Vue 或 Vuetify 有做法時優先用它們
- 輸分用 Vuetify `v-text-field` 加 `inputmode="numeric"`（手機內建數字鍵盤）
- 畫面：Vuetify，牌桌綠主題、跟著系統自動切換深色模式、響應式（單欄置中）；標題是「遊戲記分表」，輸的分數用紅色、贏的用綠色
- 繁中註解只留在原始碼：正式 build 會移除註解、不輸出 sourcemap，build 完會檢查 dist/ 裡沒有註解

## 6. 文件

- `docs/LEARN_VUE.md`：專案功能說明和 Vue 學習文件，用 Thymeleaf / Spring 對照 Vue，並帶「新增一局」從前端走到 DB
- `docs/SWAGGER.md`：Swagger 介紹、怎麼開啟和使用、dev 和 prod 怎麼開關

## 7. 實作順序

1. 後端專案骨架（pom、設定檔、共用回傳格式、例外處理、Swagger）
2. Entity、Repository
3. 7 個 Service、Big2ScoreCalculator 和單元測試
4. Controller，用 Swagger 測試
5. 前端專案骨架（Vite、Vant、ESLint/Prettier、axios、路由）
6. 4 個頁面
7. 前後端整合測試，檢查 build 產物裡沒有註解
8. 文件（LEARN_VUE.md、SWAGGER.md）、Nginx 設定範例
