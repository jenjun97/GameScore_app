# 開發進度紀錄

> 最後更新：2026-11-12
> 開新對話時，請先讓 Claude 讀這份檔案、`docs/PLAN.md` 和 `docs/佈版說明.md`，再繼續下一步。

## ▶ 新對話從這裡開始（2026-11-12 暫停時的狀態）

**目前停在**：**使用者要求的 3 項畫面調整已完成（2026-11-12），等使用者用真的後端試用後回饋**。試用步驟在 `docs/佈版說明.md` 的 4-5、4-6（步驟 1～10）。

**2026-11-12 後端 log 檔（使用者要求）**：只寫在 `application-prod.properties`（SIT 目前也用 prod）：`logging.file.name=/logs/gamescore-backend.log`、10MB 換檔、保留 7 天自動刪除；dev 不寫檔。Linode 上 `/logs` 是否存在 Claude 查不到，要使用者自己確認並建立（步驟在佈版說明 5-4）

**2026-11-12 畫面調整（使用者要求的 3 項）**：
1. 明暗切換：`App.vue` 右上角按鈕（月亮 / 太陽），`composables/useThemeMode.ts`。沒選過時跟著系統，按過後存在 localStorage（key `gamescore-theme`）
2. 目前積分改成列表：依總分由高到低，左邊圓圈顯示名次（第 1 名綠色），同分同名次、下一名跳號（1、1、3），同分時 id 小的在前。`utils/score.ts` 的 `rankByScore`
3. 輸分改成一人一列（`LossInputList.vue` 用 `v-list`，左名字右輸入框），依玩家 id 排序（`sortById`）；送出時 playerIds 用同一個排序後的清單，避免順序對錯。修改頁的「原本的分數」也改依 id 排
- **打包問題（重要）**：vue-router 5.5 + rolldown 1.2 打包後，`useApi` 模組的一部分（routerKey、routeLocationKey、useRoute）被複製兩份，lazy 載入的頁面呼叫 `useRoute()` 拿到 undefined，記分表整頁空白（首頁沒用 useRoute 所以正常）。解法：`vite.config.ts` 用 alias 把 `vue-router` 指到 `dist/vue-router.esm-browser.prod.js`（單一檔案版）。dev 和 build 都驗證過。之後升級 vue-router / vite 時可以試著拿掉 alias，build 後打開記分表確認
- 另外把 `v-row dense` 改成 `density="compact"`（Vuetify 4 的警告）
- 測試：lint、vue-tsc、build 通過，dist 沒有註解；假 API + Playwright 截圖（手機淺色 / 深色、電腦），切換後重新整理仍保持；名次 1,2,3,4,5,5 正確；沒有 console 錯誤。**還沒有連真的後端測過**

**2026-11-12 改用 Vuetify（使用者要求，取代 Vant）**：
- 套件：移除 vant、@vant/auto-import-resolver、unplugin-vue-components；加入 vuetify 4.3、@mdi/js（SVG 圖示）、vite-plugin-vuetify（自動引入）
- 新增 `src/plugins/vuetify.ts`（主題、`defaultTheme: 'system'`、zhHant 語系、元件預設值）、`composables/useNotify.ts`（取代 Vant Toast，App.vue 用 `v-snackbar-queue` 顯示）
- `App.vue` 統一放 `v-app-bar`，各頁的標題和返回目的地寫在 `router/index.ts` 的 `meta.title` / `meta.back`
- 使用者確認的畫面決定：牌桌綠 + 自動深色模式、寬螢幕單欄置中、首頁清單 + 垃圾桶；其他要等看了畫面再說
- Claude 自己決定的細節：深色模式主色用 `#2E7D32`（較淺的綠配白字看不清楚）；歷史分數的「修改」改成鉛筆圖示，手機上表格太寬時要左右滑才看得到
- 測試：ESLint、vue-tsc、build 通過；dist 沒有註解和 sourcemap。SSH 通道當時沒開，所以改用 scratchpad 裡的假 API 伺服器 + Playwright（用本機 Edge）截圖：手機 375px、平板 768px、電腦 1280px，淺色和深色，同名紅字、刪除視窗都正常，沒有 console 錯誤。**還沒有連真的後端測過 Vuetify 版本**

**2026-11-12 前端第一版（Vant）完成的內容**：
- `frontend/`：Vite 8 + Vue 3.5 + TypeScript 6 + vue-router 5 + axios + jQuery 4（備用）+ ESLint 10 + Prettier（UI 原本是 Vant 4.10，已改 Vuetify）
- 4 個頁面、共用元件 `LossInputList.vue`、`utils/score.ts`（輸分檢查，規則同 `Big2ScoreCalculator`）、`utils/name.ts`（同名檢查）、`composables/useJQuery.ts`（只寫規則，目前沒用到）
- 決定細節（使用者可再改）：記分表的歷史分數**新的局排在上面**；修改頁會把原本的輸分先填進輸入框；新增一局失敗時保留輸入內容；同名的紅字打完就顯示，「必填」紅字按「開局」後才顯示
- 測試：ESLint、vue-tsc、build 都通過；透過 Vite proxy 對 SIT 跑過 7 支 API（建立、記 2 局、2 位贏家回 400、查詢、修改、總分正確、404），測試場次（id 5）已軟刪除；用 headless Edge 截圖確認 4 頁的畫面
- `dist/` 檢查：沒有 `.map`，沒有中文註解、`/*!`、`@license`
- 文件：`docs/LEARN_VUE.md`、`docs/nginx.conf.example`、README 第 3 節、`docs/佈版說明.md`（4-5～4-7、第七節、更新前端、前端常見問題）
- 注意：`backend/` 裡有使用者自己加的 `BaseController`（`@GetMapping("/")`），`GameScoreController` 也多了建構子注入 `GlobalExceptionHandler`（看起來是 STS 自動產生），Claude 沒有動，已提醒使用者

**2026-11-12 使用者已完成並確認（後端）**：
1. 在 SIT 執行 `db/ddl.sql` 和 `db/user.sql`。SIT 的 MySQL 有開密碼強度檢查（Error 1819），所以 `game_score_app` 改用強密碼，密碼只寫在 `db/user.sql` 和 `application-dev.properties`，其他文件不寫出密碼
2. 用 `ssh -N -L 3307:127.0.0.1:3306 root@Linode的IP` 開通道，後端（port 8080）啟動成功
3. 瀏覽器和 Swagger 都能呼叫 API，資料也確實寫進 SIT 的資料庫

**還沒做、之後要處理的事**：
- 後端同名檢查（見「📋 後端同名檢查」，回傳格式要先和使用者確認）。原本排在前端之前，使用者選擇先做前端；前端本身也要做同名檢查
- 補 `docs/佈版說明.md` 第十節的待確認資訊
- Git 還沒 commit，使用者要求時才 commit

**已經說明過、使用者已理解的事**：
- 後端不存 Linode 的 SSH 帳密，只存 DB 帳密；SSH 帳密是使用者開通道時在命令列當場輸入
- DBeaver 的 SSH 通道只有 DBeaver 能用，後端要另外開通道
- 通道指令的 3307 是本機這一端的 port（本機 MySQL 占用 3306），Linode 上的 MySQL 還是 3306；DBeaver 用內建 SSH 通道，所以填 3306
- 後端放到 SIT 上時，後端和 DB 在同一台主機，直接連 `localhost:3306`，不用 SSH
- 確認後端正常的 4 關：看啟動 log → 瀏覽器開 `/api/sessions` → Swagger 跑一遍 → DBeaver 查資料

**溝通提醒**：使用者反映過看不懂太技術的回覆，要用簡單的說法和具體步驟，一次講一件事。使用者沒學過 Vue，前端要用 Thymeleaf / Spring 對照說明。

## 一、專案目標

把 `GameRecord_app`（Spring Boot + Thymeleaf 的大老二記分網站）重構成前後端分離，放在 `GameScore_ai_app`：

- 前端：Vue 3 + TypeScript + Vuetify 4（以手機為主，也支援電腦；2026-11-12 由 Vant 改為 Vuetify）
- 後端：Spring Boot，提供 REST API
- 資料庫：重新設計，產出 DDL
- 設計風格和 coding style 都要逐項和使用者確認

**溝通規則**
- 一律使用繁體中文
- 需要使用者決定的事，用點選方式詢問；要確認的內容（清單、範例）要寫在問題或預覽裡，因為對話框會遮住前面的訊息
- 使用者熟悉 Java、Spring 和 Thymeleaf，**沒學過 Vue，也沒用過 Swagger**，說明時用 Thymeleaf / Spring 對照

## 二、已確認的決策

### 範圍
- 功能照舊版 1:1 搬過去：建立場次（2～8 人）、記輸分（贏家留空，自動計算）、修改某局、軟刪除場次
- 舊專案的 `sample/`（big2）是廢棄程式，不搬
- 不需要登入；舊資料不搬
- 部署：Nginx 提供前端靜態檔，並把 `/api` 轉送到 Spring Boot jar
- 前後端分成兩個獨立專案：`backend/` 用 Spring Tool Suite 開，`frontend/` 用 VS Code 開

### 資料庫（已定稿，`db/ddl.sql`）
- MySQL 8，資料庫名稱 `game_score`
- 3 張表：`t_session`（場次）、`t_player`（玩家）、`t_score`（每局每人分數，`round_no` 記在這裡）
- 表名用 `t_` 加一個單字；外鍵欄位用 `fk_<表>_id`；建立實體 FK
- 主鍵是 BIGINT 自增 id，對外也用 id（使用者知道 id 可以被猜到，仍選擇這個做法）
- `is_deleted` 只放在 `t_session`；每張表都有 `created_at` 和 `updated_at`
- DATETIME 存台灣時間；DDL 有繁中 COMMENT；場次名稱最多 50 字、玩家名稱最多 20 字
- 索引和約束命名：`idx_表_欄位`、`uk_表_欄位`、`fk_表_參照表`
- （2026-11-11 重新討論）**不建唯一索引，只保留主鍵 id**；原本的 `uk_player_session_seat`、`uk_score_player_round` 已拿掉，外鍵欄位改用一般索引 `idx_player_session`、`idx_score_player`。理由：一場只有一個人記分；連按兩下由後端悲觀鎖和前端鎖按鈕處理
- （2026-11-11）**不加 CHECK 限制**，規則都由程式檢查
- （2026-11-11）後端改用專用帳號 `game_score_app`（`db/user.sql`），只有 SELECT / INSERT / UPDATE；密碼寫在 `db/user.sql` 和 `application-dev.properties`（2026-11-12 因 SIT MySQL 有密碼強度檢查改為強密碼），文件不寫出密碼；帳號建 `@localhost` 和 `@127.0.0.1` 兩個，只接受從資料庫主機自己連入（2026-11-12）
- （2026-11-11）同一場**玩家名稱不可重複**，DB 不擋，由前端和後端檢查：
  - 比對規則：先去掉頭尾空白，**分大小寫**（`Amy` 和 `amy` 是不同人）；存進 DB 的是去掉空白後的名字
  - 後端：重複時回 400，並告訴前端是哪些名字重複
  - 前端：送出前先檢查；重複的欄位下方用 v-text-field 的 `error-messages` 顯示紅字，已輸入的資料保留在欄位
- （2026-11-11）前端所有送出按鈕在等待 API 回應時要鎖住（v-btn 的 `loading`），避免連按兩下多新增一局

### API（已定稿）
- RESTful，前綴 `/api`（2026-11-19 拿掉 v1），JSON 用 camelCase
- 統一回傳 `{ code, message, data }`，**code 和 HTTP status 相同**（200 / 400 / 404 / 405 / 500）
- 計分在後端算；文件只用 Swagger（springdoc），只在 dev 開啟

| # | Method | URL | Service |
|---|---|---|---|
| 1 | GET | /sessions | ListSessionService |
| 2 | POST | /sessions | CreateSessionService |
| 3 | DELETE | /sessions/{id} | DeleteSessionService |
| 4 | GET | /sessions/{id} | GetScoreboardService |
| 5 | POST | /sessions/{id}/rounds | AddRoundService |
| 6 | GET | /sessions/{id}/rounds/{roundNo} | GetRoundService |
| 7 | PUT | /sessions/{id}/rounds/{roundNo} | UpdateRoundService |

新增和修改一局時傳 `{"losses":[{"playerId":1,"loss":null},{"playerId":2,"loss":12}]}`，贏家的 loss 給 null。

### 後端 coding style
- Java 25 + Spring Boot 4.0.x + Maven（mvnw），資料存取只用 Spring Data JPA
- 依分層分套件，`com.gamescore` 底下有：`controller/`、`service/`、`component/`、`repository/`、`entity/`、`dto/`（不分子資料夾）、`exception/`、`config/`
- **Service 規則（使用者指定）：**
  1. 一個 Service 只有一個 public method，名稱是 `execute`；其他 method 都是 private
  2. 每個 method 只做一件事
  3. 主要流程寫在 `execute`
- 多個 Service 共用的邏輯放在 `@Component`（例如 `Big2ScoreCalculator`，可以有多個 public method）
- 只有一支 Controller（`GameScoreController`），放全部 7 支 API
- Service 直接寫 class，不拆 interface；DI 用**欄位 `@Autowired`**；DTO 用 **Java record**
- 註解用繁中：class 和 public method 寫 Javadoc，`execute` 裡用「// 1. // 2.」標出步驟，private method 寫一行說明
- 設定檔用 `.properties`，dev 和 prod 分開；prod 設定檔一起進 git（使用者選擇）

### 前端 coding style（已確認，尚未實作）
- Vue 3 + **TypeScript** + Vite + **Vuetify 4**（2026-11-12 使用者要求由 Vant 改為 Vuetify），寫法是 Composition API + `<script setup lang="ts">`
- 不用 Pinia；呼叫 API 用 axios
- jQuery 預先引入備用（使用者選擇），規則是只用在 Vue 沒有管理的 DOM，包在 `composables/` 裡；Vue 或 Vuetify 有對應做法時優先用它們
- ESLint + Prettier：**單引號、加分號、縮排 2 格**
- 目錄：
  ```
  frontend/src/
  ├── main.ts、App.vue
  ├── router/index.ts
  ├── api/          http.ts（axios、統一處理錯誤）、session.ts、round.ts
  ├── types/        和後端 DTO 對應的型別
  ├── views/        SessionListView、SessionCreateView、ScoreboardView、RoundEditView
  ├── components/
  ├── composables/
  └── utils/
  ```
- 頁面（和舊版一樣 4 頁）：

  | 路由 | 頁面 |
  |---|---|
  | `/` | SessionListView：歷史場次、選人數（2～8）、新增 |
  | `/sessions/new?playerCount=N` | SessionCreateView：場名、玩家名稱 → 開局 |
  | `/sessions/:id` | ScoreboardView：總分、輸入本局輸分、歷史分數、修改按鈕 |
  | `/sessions/:id/rounds/:roundNo/edit` | RoundEditView：原輸分和新輸分 |

- 輸分用 `v-text-field` 加 `inputmode="numeric"`（手機內建數字鍵盤；不用 type="number"，避免桌機滾輪改到數字）
- 畫面（2026-11-12 使用者確認）：Vuetify，**牌桌綠主題 + 跟著系統自動切換深色模式**；寬螢幕**單欄置中**（記分表、建立場次、修改最寬 600px，首頁最寬 800px）；首頁是**清單 + 垃圾桶圖示**刪除（取代向左滑）；標題「遊戲記分表」，輸紅贏綠（主題的 error / success）
- 響應式：總分方塊手機一列 2 個、寬螢幕 4 個；玩家名稱手機 1 個、寬螢幕 2 個；歷史分數表格太寬時左右滑
- **Vue 程式要有詳細的繁中註解，但只能出現在原始碼裡，編譯後要看不到**：
  - 正式 build 不輸出 sourcemap
  - 不使用 `/*!` 或 `@license` 這類壓縮時會保留的註解
  - build 完要搜尋 `dist/`，確認沒有中文註解
- 開發時用 Vite proxy 把 `/api` 轉到 `http://localhost:8080`
- 要另外寫 `docs/LEARN_VUE.md`：專案功能說明和 Vue 學習文件，用 Thymeleaf / Spring 對照 Vue（例如 `th:each` 對照 `v-for`），並帶「新增一局」從前端走到 DB

## 三、目前進度

### ✅ 已完成
1. 訪談和規劃（`docs/PLAN.md`）
2. DDL（`db/ddl.sql`），已在本機 MySQL 8.0.42 建立 `game_score` 資料庫
3. **第 1 階段：後端**（`backend/`）
   - Spring Boot 4.0.9、springdoc 3.0.3、Lombok、mvnw（Maven 3.9.16）
   - Entity 3 個、Repository 3 個、Service 7 個、`Big2ScoreCalculator`、`GameScoreController`、`GlobalExceptionHandler`、`SwaggerConfig`
   - 局數不重複的做法：`SessionRepository.findByIdForUpdate`（悲觀鎖）
   - 時區：`GameScoreApplication` 啟動時設成 `Asia/Taipei`，時間由 Hibernate 的 `@CreationTimestamp` 和 `@UpdateTimestamp` 寫入
   - 單元測試 8 個全部通過（`Big2ScoreCalculatorTest`、`AddRoundServiceTest`）
   - 用本機 MySQL 實際跑過 7 支 API，包含錯誤情況和同時新增 5 局，全部正常
4. 文件：`README.md`（STS 匯入和執行方式）、`docs/SWAGGER.md`（Swagger 教學和開關方式）

### 實作時和規劃不同的地方
- 沒有建立 `CorsConfig`：開發時由 Vite proxy、正式環境由 Nginx 轉送，不會跨域
- port：本機 dev 是 **8080**、正式環境是 **8081**（2026-11-12 使用者指定，取代原本的 9090 / 8083）
- `application-prod.properties` 的資料庫連線是「請填入…」，沒有複製舊專案的正式密碼，部署前要使用者自己填

### ⏳ 等使用者處理
- [ ] **升級 STS**：目前的 STS 4.29.1 不支援 Java 25，要升級到 4.32 以上，STS 裡的 Lombok 也要 1.18.40 以上（另一個做法是把 pom.xml 改成 Java 21）
- [ ] 在 STS 匯入 `backend/`，確認程式風格
- [ ] 用 Swagger（http://localhost:8080/swagger-ui.html）試用 API
- [ ] 回覆後端有沒有要調整的地方

### ✅ 2026-11-11 DB 重新建置與檢查
- 刪除舊的本機 `game_score` 後，用新版 `ddl.sql` 和 `user.sql` 重建，目前是空的資料庫
- 用專用帳號測試：新增、修改、軟刪除都可以；DELETE 和 DROP 會被拒絕（ERROR 1142）；外鍵會擋住不存在的場次和玩家（ERROR 1216）
- MySQL 時區是 `SYSTEM`（Windows 台北時間），和後端的 `Asia/Taipei` 一致
- 後端改用專用帳號後，8 個單元測試通過，7 支 API 也都測過。同時送兩次「新增一局」會變成第 1、2 局，資料正確，但多了一局（要靠前端鎖按鈕）
- port 已確認：本機 8080、正式 8081，設定檔已更新

### 2026-11-12 改連 Linode SIT
- 使用者本機開發是透過 **SSH 通道**連 Linode SIT 的 MySQL，dev 設定改成 `localhost:3307`（本機 3307 → Linode 的 3306；本機 MySQL 占用 3306）
- 啟動後端前要先執行 `ssh -N -L 3307:127.0.0.1:3306 SSH帳號@Linode的IP`（寫在 README）
- [x] 在 SIT 上執行 `ddl.sql` 和 `user.sql`（2026-11-12 完成，`game_score_app` 改用強密碼）
- [x] 開通道啟動後端，Swagger 測試和資料寫入都正常（2026-11-12）
- 本機 MySQL 的 `game_score` 和 `game_score_app` 帳號還在，可以當備用

### 2026-11-12 佈版文件
- 建立 `docs/佈版說明.md`，寫給不懂程式的人：之後資料庫、後端、前端的佈版和更新方式都要寫進去，並在文件最後記「更新紀錄」
- 文件第十節列了 7 項待確認資訊（SIT 設定檔和 port、Linode 的 Java、上傳方式、背景執行、Nginx、正式環境、DB 異動做法）

### 📋 下一步：後端同名檢查（DB 完成後再討論細節）
- `CreateSessionService`：玩家名稱去掉頭尾空白後，分大小寫比對是否重複；重複時回 400，告訴前端是哪些名字（回傳格式要先和使用者確認）

### ✅ 第 2 階段前端（2026-11-12 完成，等使用者試用）
以下 6 步都已完成：
1. 建立 `frontend/`：Vite + Vue 3 + TS、Vant 4（之後改 Vuetify）、axios、vue-router、jQuery、ESLint + Prettier、`.vscode`（推薦擴充套件）
2. 設定 `vite.config.ts`：`/api` proxy 到 `localhost:8080`、正式 build 移除註解、不輸出 sourcemap
3. `api/`、`types/`、`router/`
4. 4 個頁面
5. 前後端整合測試，檢查 `dist/` 裡沒有註解
6. `docs/LEARN_VUE.md`、Nginx 設定範例、補完 README 的前端段落

之後：
- Git 尚未 commit，使用者要求時才 commit

## 四、環境資訊

| 項目 | 位置 / 設定 |
|---|---|
| JDK 25 | `C:\Users\jun\Desktop\java\program\jdk25.0.5_0`（系統的 JAVA_HOME 目前指向 jdk-18，用 mvnw 前要另外設定） |
| STS | `C:\Users\jun\Desktop\java\program\sts-4.29.1.RELEASE`（要升級） |
| Node.js | v24.13.0、npm 11.6.2 |
| MySQL | 本機 8.0.42，root / root；`mysql.exe` 在 `C:\Program Files\MySQL\MySQL Server 8.0\bin` |
| 開發用 DB | Linode SIT 的 MySQL，透過 SSH 通道 `localhost:3307` 連線，帳號 `game_score_app` |
| 本機 DB | `game_score`（2026-11-11 重建，沒有資料，目前沒在用）；舊的 `games_score` 沒有動 |
| 後端 port | dev 8080 / prod 8081 |

**命令列執行後端（Git Bash）：**
```bash
cd backend
export JAVA_HOME="C:/Users/jun/Desktop/java/program/jdk25.0.5_0"
./mvnw test
./mvnw spring-boot:run
```

**注意：** 在 Windows 上用 curl 測試 API 時，命令列參數裡的中文會被轉成 Big5，造成 400「請求格式錯誤」。要先把 JSON 寫進檔案，再用 `--data-binary @檔案` 送出。瀏覽器和前端不會有這個問題。
