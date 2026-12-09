# Swagger UI 使用教學

## 1. Swagger 是什麼？

Swagger UI 是一個**自動產生的 API 說明網頁**，可以直接在網頁上測試 API。

舊專案（Thymeleaf）要測試功能，一定要打開頁面、填表單、按送出。
前後端分離之後，後端只提供 API（回傳 JSON），沒有畫面。Swagger UI 就是後端的「測試畫面」：

- 列出所有 API：網址、HTTP method、要傳什麼參數、會回傳什麼
- 每支 API 都有「Try it out」按鈕，填好參數就能直接送出，看到實際回傳的 JSON
- 文件是**從程式碼自動產生**的，改程式後文件就跟著更新，不用另外維護

本專案使用的套件是 **springdoc-openapi**（`pom.xml` 裡的 `springdoc-openapi-starter-webmvc-ui`）。

## 2. 怎麼打開

1. 確認本機 MySQL 已經執行過 `db/ddl.sql`（會建立 `game_score` 資料庫）
2. 啟動後端（以下兩種方式擇一）
   - STS：在 `GameScoreApplication.java` 按右鍵 → **Run As → Spring Boot App**
   - 命令列：在 `backend/` 目錄執行 `mvnw spring-boot:run`
3. 看到 log 出現 `Started GameScoreApplication` 之後，用瀏覽器開啟：

   **http://localhost:8080/swagger-ui.html**


## 3. 怎麼測試 API（以「建立場次」為例）

1. 點開 **POST /api/sessions　建立場次**
2. 按右上角的 **Try it out**
3. 在 **Request body** 輸入：
   ```json
   {
     "sessionName": "小p家，13支",
     "playerNames": ["阿明", "小華", "大雄", "胖虎"]
   }
   ```
4. 按 **Execute**
5. 下方 **Responses** 會顯示：
   - **Curl**：等同的 curl 指令
   - **Request URL**：實際呼叫的網址
   - **Server response**：HTTP status 和回傳的 JSON，例如
     ```json
     { "code": 200, "message": "成功", "data": { "id": 1 } }
     ```

### 建議的測試順序

| 步驟 | API | 要填的內容 |
|---|---|---|
| 1 | POST /sessions | 上面的範例，記下回傳的 `id` |
| 2 | GET /sessions/{id} | id 填步驟 1 的值，記下每位玩家的 `id` |
| 3 | POST /sessions/{id}/rounds | 見下方範例，贏家的 `loss` 給 `null` |
| 4 | GET /sessions/{id} | 看總分和每一局 |
| 5 | GET /sessions/{id}/rounds/{roundNo} | roundNo 填 1 |
| 6 | PUT /sessions/{id}/rounds/{roundNo} | 格式和步驟 3 相同 |
| 7 | DELETE /sessions/{id} | 刪除後再查詢會得到 404 |

步驟 3 的範例（假設玩家 id 是 1、2、3、4，阿明贏）：
```json
{
  "losses": [
    { "playerId": 1, "loss": null },
    { "playerId": 2, "loss": 12 },
    { "playerId": 3, "loss": 8 },
    { "playerId": 4, "loss": 5 }
  ]
}
```
阿明會得到 +25，其他人分別是 -12、-8、-5。

### 故意送錯看看

- 兩位玩家的 `loss` 都給 `null` → `400 贏家（輸分留空）必須剛好一位`
- `playerNames` 只給一個名字 → `400 玩家人數必須是 2～8 位`
- 查詢不存在的 id → `404 場次不存在`

## 4. 畫面上的資訊從哪裡來？

Swagger 上看到的說明文字，都寫在程式碼的 annotation 裡：

| 畫面上的內容 | 程式碼位置 | Annotation |
|---|---|---|
| 頁面標題「遊戲記分表 API」 | `config/SwaggerConfig.java` | `new Info().title(...)` |
| API 分組名稱 | `controller/GameScoreController.java` | `@Tag` |
| 每支 API 的標題和說明 | `GameScoreController` 的每個 method | `@Operation(summary, description)` |
| 網址參數說明（場次 id、局數） | method 的參數 | `@Parameter(description)` |
| JSON 欄位說明和範例值 | `dto/` 裡的 record | `@Schema(description, example)` |
| 欄位限制（必填、長度） | `dto/` 裡的 record | `@NotBlank`、`@Size` 等，springdoc 會自動讀取 |

新增 API 時，只要加上這些 annotation，Swagger 頁面就會自動出現。

## 5. 開關設定

開關寫在各環境的設定檔：

**application-dev.properties（本機開發：開啟）**
```properties
springdoc.api-docs.enabled=true
springdoc.swagger-ui.enabled=true
```

**application-prod.properties（正式環境：2026-11-20 起暫時開啟，上線穩定後改回 false）**
```properties
springdoc.api-docs.enabled=true
springdoc.swagger-ui.enabled=true
```

正式環境的 Swagger 網址：`https://172-233-76-34.ip.linodeusercontent.com/gamescore/swagger-ui.html`（要讓它經過 Nginx 也能正常開啟，需要的設定見 docs/佈版說明.md 6-5）

| 設定 | 作用 |
|---|---|
| `springdoc.api-docs.enabled` | 是否產生 API 規格的 JSON（`/v3/api-docs`），Swagger UI 的資料來源 |
| `springdoc.swagger-ui.enabled` | 是否提供 Swagger UI 網頁（`/swagger-ui.html`） |

- 啟動時沒有指定 profile，會使用 `application.properties` 裡的 `spring.profiles.active=dev`，也就是 Swagger **開啟**
- 正式環境啟動時加上 `--spring.profiles.active=prod`，Swagger 開或關看 `application-prod.properties`（改成 false 時，開啟 `/swagger-ui.html` 會得到 404）

**為什麼正式環境最後要關閉？** 系統沒有登入機制，開著的話，任何人都能從 Swagger 看到所有 API，並直接新增或刪除資料。

改回關閉後，如果臨時要開，不用改檔案，啟動時多加參數即可（用完記得拿掉）：
```
java -jar gamescore-backend.jar --spring.profiles.active=prod --springdoc.swagger-ui.enabled=true --springdoc.api-docs.enabled=true
```
