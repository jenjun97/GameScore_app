# 遊戲記分表（GameScore）

大老二記分網站，由 GameRecord_app 重構成前後端分離。

```
GameScore_ai_app/
├── backend/    後端：Spring Boot 4.0 + Java 25 + Maven  → 用 Spring Tool Suite 開啟
├── frontend/   前端：Vue 3 + TypeScript + Vuetify 4     → 用 VS Code 開啟
├── db/         ddl.sql（MySQL 8）、user.sql（後端專用帳號）
└── docs/       PLAN.md（規劃）、SWAGGER.md（Swagger 教學）、LEARN_VUE.md（Vue 學習）、nginx.conf.example
```

> **建立資料庫、本機測試、佈版和更新的完整步驟，請看 [docs/佈版說明.md](docs/佈版說明.md)**（寫給不懂程式的人也能照著操作）。

## 1. 建立資料庫

本機開發連的是 **Linode SIT 的 MySQL**（透過 SSH 通道）。

在 SIT 的 MySQL 用有管理權限的帳號依序執行：

1. **先確認**：執行 `SHOW DATABASES;`，確認 SIT 上還沒有 `game_score`。如果已經有了，先停下來確認裡面的資料能不能刪，不要直接執行 ddl.sql
2. `db/ddl.sql`：建立 `game_score` 資料庫和 3 張表
3. `db/user.sql`：建立後端專用帳號 `game_score_app`（只有 SELECT / INSERT / UPDATE 權限）。帳號密碼放在哪裡，檔案開頭有說明

### 用 DBeaver 執行

1. 在 SIT 的連線上按右鍵 → **SQL Editor → Open SQL script**（這個連線的帳號要有建立資料庫和帳號的權限，例如 root）
2. 把 `ddl.sql` 的內容貼進去，按 **Alt + X**（Execute SQL Script，執行整份腳本）。
   注意不要按 Ctrl + Enter，那只會執行游標所在的那一句
3. 用同樣的方式執行 `user.sql`，最後兩句 `SHOW GRANTS` 應該會列出兩個帳號，各有 `SELECT, INSERT, UPDATE`
4. 測試新帳號：在 DBeaver 新增一個連線，SSH 分頁的設定和原本的 SIT 連線一樣；Main 分頁的帳號填 `game_score_app`，密碼在 `backend/src/main/resources/application-dev.properties` 的 `spring.datasource.password=` 後面，Database 填 `game_score`。按 **Test Connection** 顯示 Connected 就成功了

### SSH 通道（啟動後端前要先開）

DBeaver、Workbench 裡設定的 SSH 通道只有那個工具自己能用，Spring Boot 用不到，所以要另外開一條。
在命令列執行（Windows 11 內建 ssh 指令），**視窗不要關**，關掉通道就斷了：

```bash
ssh -N -L 3307:127.0.0.1:3306 SSH帳號@Linode的IP
```

- `-L 3307:127.0.0.1:3306`：把本機的 3307 轉到 Linode 上的 127.0.0.1:3306
- `-N`：只開通道，不開啟遠端的命令列
- 用 3307 是因為本機自己的 MySQL 已經占用 3306
- SSH 帳號和 IP 跟你在 DBeaver / Workbench 的 SSH 設定一樣

通道開好後，後端（dev）就能用 `localhost:3307` 連到 SIT。

## 2. 後端（Spring Tool Suite）

### 需求

- JDK 25（本機在 `C:\Users\jun\Desktop\java\program\jdk25.0.5_0`）
- **STS 必須支援 Java 25**：STS 4.29.1 內建的編譯器只支援到 Java 24，需要升級到支援 Java 25 的版本（STS 4.32 以上，對應 Eclipse 2025-09 以上）
- Lombok：STS 要安裝 1.18.40 以上的 lombok（舊版不支援 Java 25）

### 匯入

1. **File → Import → Maven → Existing Maven Projects**
2. Root Directory 選 `GameScore_ai_app/backend`，按 Finish
3. 在專案上按右鍵 → **Properties → Java Build Path → Libraries**，確認 JRE 是 JDK 25
   （沒有的話先到 **Window → Preferences → Java → Installed JREs** 新增 JDK 25）

### 執行

- `GameScoreApplication.java` 按右鍵 → **Run As → Spring Boot App**
- 預設使用 dev 設定（port 8080，透過 SSH 通道連 SIT MySQL，帳號 game_score_app，密碼見 application-dev.properties）
- Swagger UI：http://localhost:8080/swagger-ui.html，使用方式見 [docs/SWAGGER.md](docs/SWAGGER.md)

### 不用 STS 的方式（命令列）

```bash
cd backend
mvnw test               # 執行單元測試
mvnw spring-boot:run    # 啟動（dev）
mvnw package            # 打包成 target/gamescore-backend-0.0.1-SNAPSHOT.jar
```
需要先把環境變數 `JAVA_HOME` 設成 JDK 25 的路徑。第一次執行會自動下載 Maven，不用另外安裝。

### 正式環境

1. 把 `application-prod.properties` 的資料庫連線改成正式環境的設定
2. `java -jar gamescore-backend-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod`（port 8081，Swagger 關閉）

## 3. 前端（VS Code）

Vue 3 + TypeScript + Vite + Vuetify 4（牌桌綠主題、跟著系統自動切換深色模式、手機和電腦都能用）。第一次接觸 Vue 的話，先看 [docs/LEARN_VUE.md](docs/LEARN_VUE.md)。

### 需求

- Node.js 24（含 npm）
- VS Code：用 VS Code 開啟 `frontend/` 資料夾，右下角會建議安裝推薦的擴充套件（Vue - Official、ESLint、Prettier），按「安裝」

### 第一次

```bash
cd frontend
npm install        # 下載套件到 node_modules/（類似 Maven 下載 jar 到 .m2）
```

### 本機開發

先照上面的步驟開 SSH 通道、啟動後端（8080），再：

```bash
cd frontend
npm run dev        # 開發伺服器，網址 http://localhost:5173
```

- 改了程式存檔，瀏覽器會自動更新，不用重新啟動
- `/api` 開頭的請求會由 Vite 轉給 `http://localhost:8080`（設定在 `vite.config.ts`）
- 用手機看效果：瀏覽器按 F12 → 左上角的手機圖示（裝置模擬）

### 其他指令

```bash
npm run build      # 檢查型別並打包到 dist/（正式環境用）
npm run preview    # 在本機預覽 dist/ 打包後的結果
npm run lint       # ESLint 檢查並自動修正
npm run format     # Prettier 排版（單引號、加分號、縮排 2 格）
```

### 目錄

```
frontend/src/
├── main.ts、App.vue     進入點、最外層元件
├── router/index.ts      網址對應哪一頁
├── api/                 呼叫後端（http.ts 是 axios 共用設定和統一錯誤處理）
├── types/api.ts         和後端 DTO 對應的型別
├── views/               4 個頁面
├── components/          共用元件（LossInputList：每位玩家的輸分輸入框）
├── composables/         共用邏輯（useNotify：提示訊息；useThemeMode：明暗切換；useJQuery：jQuery 的使用規則）
├── plugins/vuetify.ts   Vuetify 設定（主題顏色、深色模式、語系、圖示）
└── utils/               純函式工具（分數檢查、同名檢查）
```

### 正式環境

`npm run build` 後，把 `dist/` 裡的檔案交給 Nginx，設定範例見 [docs/nginx.conf.example](docs/nginx.conf.example)。打包後的檔案沒有註解，也沒有 sourcemap。
