# 用 Thymeleaf / Spring 的角度學 Vue

這份文件用「遊戲記分表」的前端當教材。你已經會 Spring Boot + Thymeleaf，所以每個 Vue 的概念都會先講「它在 Thymeleaf / Spring 裡對應什麼」。

建議閱讀方式：一邊看這份文件，一邊用 VS Code 打開 `frontend/src/` 裡對應的檔案。程式碼裡也有詳細的繁中註解。

---

## 目錄

1. [這個系統做什麼](#1-這個系統做什麼)
2. [最大的差別：畫面在哪裡產生](#2-最大的差別畫面在哪裡產生)
3. [檔案對照：舊專案的東西搬到哪裡了](#3-檔案對照舊專案的東西搬到哪裡了)
4. [一個 .vue 檔長什麼樣子](#4-一個-vue-檔長什麼樣子)
5. [語法對照表](#5-語法對照表)
6. [資料：ref 和 computed](#6-資料ref-和-computed)
7. [頁面一打開就查資料：onMounted](#7-頁面一打開就查資料onmounted)
8. [共用元件：props 和 v-model](#8-共用元件props-和-v-model)
9. [呼叫後端：axios、async / await](#9-呼叫後端axiosasync--await)
10. [TypeScript 速成（對照 Java）](#10-typescript-速成對照-java)
11. [完整走一遍：「新增一局」從按鈕到 DB](#11-完整走一遍新增一局從按鈕到-db)
12. [Vuetify 元件和響應式排版](#12-vuetify-元件和響應式排版)
13. [為什麼打包後看不到註解](#13-為什麼打包後看不到註解)
14. [練習題](#14-練習題)

---

## 1. 這個系統做什麼

大老二記分網站，以手機為主。

| 頁面 | 網址 | 檔案 | 功能 |
|---|---|---|---|
| 場次列表 | `/` | `views/SessionListView.vue` | 選人數（2～8）新增場次、歷史場次、按垃圾桶刪除 |
| 建立場次 | `/sessions/new?playerCount=4` | `views/SessionCreateView.vue` | 輸入場次名稱、玩家名稱（同名會紅字提示），按「開局」 |
| 記分表 | `/sessions/3` | `views/ScoreboardView.vue` | 總分、輸入本局輸分、歷史分數 |
| 修改某一局 | `/sessions/3/rounds/2/edit` | `views/RoundEditView.vue` | 原本的分數、輸入新輸分 |

> 實際在瀏覽器網址列看到的會多一個 `#`，例如 `http://localhost:5173/#/sessions/3`。因為前端放在 GitHub Pages，router 用的是 hash 網址（`createWebHashHistory`），原因寫在 `router/index.ts` 的註解。

**計分規則**：每局剛好一位贏家，贏家的輸分留空；其他人填輸分（正整數）。輸家記「負的輸分」，贏家拿到所有輸分的總和。分數由**後端**計算（`Big2ScoreCalculator`），前端只負責先檢查格式。

畫面上輸的分數是紅色、贏的是綠色。

---

## 2. 最大的差別：畫面在哪裡產生

### Thymeleaf（舊專案）：伺服器產生 HTML

```
瀏覽器 ──GET /score/3──> Controller 查 DB、model.addAttribute()
                         ↓
                        Thymeleaf 把資料填進模板，產生完整 HTML
瀏覽器 <──── 整頁 HTML ──┘
```
每換一頁、每送出一次表單，瀏覽器都會**重新載入整頁**。

### Vue（新專案）：瀏覽器自己產生畫面

```
第一次：瀏覽器 ──> Nginx ──> 拿到 index.html + JS（整個前端程式）

之後：  瀏覽器裡的 Vue ──GET /api/sessions/3──> Spring Boot
        瀏覽器裡的 Vue <──── JSON 資料 ────────────┘
        Vue 自己把 JSON 畫成畫面（不重新載入整頁）
```

所以：
- **後端只回 JSON**，不再回 HTML（這就是 `@RestController` 的角色）
- **「把資料放進畫面」這件事從 Thymeleaf 搬到了 Vue**，在瀏覽器裡做
- 換頁時不重新載入整頁，由 **vue-router** 換掉中間的內容（這種網站叫 SPA，單頁應用程式）

---

## 3. 檔案對照：舊專案的東西搬到哪裡了

| Spring + Thymeleaf | Vue 前端 | 說明 |
|---|---|---|
| `templates/*.html` | `views/*.vue` | 一個頁面一個檔案 |
| `th:fragment` / `th:replace` | `components/*.vue` | 可重複使用的片段，例如 `LossInputList.vue` |
| `layout.html`（版型） | `App.vue` | 最外層，`<router-view />` 就是放頁面的位置 |
| `@GetMapping("/sessions/{id}")` | `router/index.ts` | 網址對應到哪一頁 |
| `model.addAttribute("x", ...)` | `const x = ref(...)` | 畫面要用的資料 |
| Controller 方法裡先查資料 | `onMounted(...)` | 頁面打開時要做的事 |
| `RestTemplate` / `RestClient` | `api/*.ts`（axios） | 呼叫後端 |
| `@RestControllerAdvice` | `api/http.ts` 的攔截器 | 統一處理錯誤 |
| DTO（record） | `types/api.ts`（interface） | 資料的形狀 |
| 工具類別（static method） | `utils/*.ts` | 純函式 |
| `pom.xml` | `package.json` | 套件和指令 |
| `.m2` 資料夾 | `node_modules/` | 下載的套件 |
| `mvnw spring-boot:run` | `npm run dev` | 開發時啟動 |
| `mvnw package` → jar | `npm run build` → `dist/` | 打包 |
| `application.properties` | `vite.config.ts` | 開發伺服器、打包設定 |
| `GameScoreApplication.main()` | `main.ts` | 程式進入點 |

---

## 4. 一個 .vue 檔長什麼樣子

一個 `.vue` 檔有三個區塊，可以想成「把 Controller 的一小部分、Thymeleaf 模板、CSS 放進同一個檔案」：

```vue
<script setup lang="ts">
// ① 程式：資料、事件處理（類似 Controller 準備 model + 處理表單的部分）
import { ref } from 'vue';
const count = ref(0);
function add() {
  count.value++;
}
</script>

<template>
  <!-- ② 畫面：類似 Thymeleaf 模板 -->
  <p>目前：{{ count }}</p>
  <button @click="add">加 1</button>
</template>

<style scoped>
/* ③ 樣式：scoped 代表只套用在這個檔案，不會影響別頁 */
p { color: red; }
</style>
```

最重要的差別：**按下按鈕後，`count` 變了，畫面上的數字會自動更新**，不用重新載入頁面，也不用自己去改 DOM（這就是 jQuery 和 Vue 最大的不同）。

---

## 5. 語法對照表

| 做什麼 | Thymeleaf | Vue | 專案裡的例子 |
|---|---|---|---|
| 顯示文字 | `th:text="${session.name}"` | `{{ session.sessionName }}` | `ScoreboardView.vue` 的場次名稱 |
| 迴圈 | `th:each="p : ${players}"` | `v-for="p in players" :key="p.id"` | 總分清單 |
| 迴圈加索引 | `th:each="p, stat : ${players}"` → `stat.index` | `v-for="(p, index) in players"` | `LossInputList.vue` |
| 條件 | `th:if` / `th:unless` | `v-if` / `v-else-if` / `v-else` | 載入中 / 沒資料 / 有資料 |
| 動態屬性 | `th:attr="title=${x}"` | `:title="x"`（冒號開頭） | `:label="player.name"` |
| 動態 class | `th:classappend="${s<0}?'lose'"` | `:class="scoreClass(s)"` | 輸紅贏綠 |
| 表單綁定 | `th:field="*{name}"` | `v-model="name"` | 所有輸入框 |
| 點擊事件 | `<form th:action>` 送出 | `@click="onSubmit"` | 「記分」按鈕 |
| 連到別頁 | `th:href="@{/score/{id}(id=${s.id})}"` | `router.push({ name: 'scoreboard', params: { id } })` | 點場次 |
| 網址參數 `{id}` | `@PathVariable Long id` | `route.params.id` | `ScoreboardView.vue` |
| 網址參數 `?a=1` | `@RequestParam int playerCount` | `route.query.playerCount` | `SessionCreateView.vue` |
| 重導 | `return "redirect:/"` | `router.replace({ name: 'sessionList' })` | 場次不存在時回首頁 |
| 片段 | `th:replace="~{frag :: lossInput}"` | `<LossInputList v-model="inputs" :players="..." />` | 記分表、修改頁 |

**`:key` 是什麼？** `v-for` 要給每一列一個唯一值（通常是 id），讓 Vue 在資料變動時知道哪一列是哪一列，只更新有變的那一列。Thymeleaf 每次都重畫整頁，所以不需要這個。

**冒號 `:` 和 `@` 是什麼？**
- `title="總分"`：一般 HTML 屬性，值就是字串「總分」
- `:title="player.playerName"`：冒號開頭，值是一段**程式**（`v-bind:` 的簡寫）
- `@click="onSubmit"`：@ 開頭，是**事件**（`v-on:` 的簡寫）

---

## 6. 資料：ref 和 computed

### ref：會被畫面追蹤的變數

```ts
const sessions = ref<SessionItem[]>([]);   // 類似 model.addAttribute("sessions", ...)

sessions.value = await listSessions();     // 在 <script> 裡要用 .value
```
```vue
<v-list-item v-for="s in sessions" ...>  <!-- 在 <template> 裡不用寫 .value -->
```

一般的變數（`let x = 1`）改了，畫面不會更新；用 `ref()` 包起來的才會。

### computed：自動重算的值

類似一個「來源變了就自動重新計算」的 getter。

```ts
// SessionCreateView.vue：玩家名稱一變，就重新檢查有沒有重複
const duplicates = computed(() => findDuplicateNames(playerNames.value));
```

使用者每打一個字，`playerNames` 就變，`duplicates` 就自動重算，欄位下方的「名稱重複」紅字也跟著出現或消失。全部不用自己寫事件監聽。

---

## 7. 頁面一打開就查資料：onMounted

Thymeleaf 的時候，Controller 會先查好資料再回傳頁面：

```java
@GetMapping("/score/{id}")
public String score(@PathVariable Long id, Model model) {
    model.addAttribute("board", service.find(id));
    return "score";
}
```

Vue 是**先顯示頁面，再去查資料**，查到後畫面自動更新：

```ts
// ScoreboardView.vue
const scoreboard = ref<Scoreboard | null>(null);   // 一開始是 null → 畫面顯示「載入中…」

async function loadScoreboard() {
  scoreboard.value = await getScoreboard(sessionId); // 查到後 → 畫面自動換成記分表
}

onMounted(loadScoreboard);                          // 頁面顯示後執行
```

```vue
<v-progress-linear v-if="!scoreboard" indeterminate />   <!-- 載入中的進度條 -->
<template v-else> ...記分表... </template>
```

---

## 8. 共用元件：props 和 v-model

「記分表」和「修改某一局」都需要「每位玩家一個輸分輸入框」，所以抽成 `components/LossInputList.vue`，類似 `th:fragment`。

**使用的地方（父）：**
```vue
<LossInputList v-model="inputs" :players="inputPlayers" />
```

**元件本身（子）：**
```ts
defineProps<{ players: LossInputPlayer[] }>();          // 父傳進來的唯讀資料
const inputs = defineModel<string[]>({ required: true }); // 和父「雙向綁定」
```

- **props**（`:players`）：父 → 子，唯讀。類似呼叫方法時傳的參數
- **v-model**（`inputs`）：父 ⇄ 子，雙向。子元件裡的輸入框改了，父頁面的 `inputs` 也跟著變，所以父頁面按「記分」時直接讀 `inputs.value` 就好

---

## 9. 呼叫後端：axios、async / await

### 一支 API 一個函式（`api/round.ts`）

```ts
export async function addRound(sessionId: number, request: RoundRequest): Promise<number> {
  const res = await http.post<ApiResponse<AddRoundResponse>>(`/sessions/${sessionId}/rounds`, request);
  return res.data.data.roundNo;
}
```

- `res.data` 是後端回的整個 JSON `{ code, message, data }`，`res.data.data` 才是裡面的資料
- `` `/sessions/${sessionId}` `` 是字串樣板，類似 Java 的 `"/sessions/" + sessionId`

### async / await

呼叫 API 要等網路回應。`await` 會「等它回來再往下走」，寫起來就像 Java 的一般同步程式：

```ts
const roundNo = await addRound(...);   // 等後端回應
notifySuccess(`第 ${roundNo} 局已記分`);
```

有用到 `await` 的函式前面要加 `async`。失敗時會丟出例外，用 `try / catch` 接，和 Java 一樣。

### 統一錯誤處理（`api/http.ts`）

後端的 `GlobalExceptionHandler` 把錯誤轉成 `{ code: 400, message: "贏家（輸分留空）必須剛好一位" }`。前端的 axios **攔截器**在所有 API 失敗時，統一呼叫 `notifyError(message)`，`App.vue` 裡的 `<v-snackbar-queue>` 就會在畫面下方跳出紅色的提示條（`composables/useNotify.ts`），所以每個頁面不用自己寫錯誤提示，只要在 `catch` 裡解除按鈕鎖定就好。

### 為什麼不會跨域（CORS）

- 開發時：瀏覽器只連 `localhost:5173`（Vite），Vite 再把 `/api` 轉給 `localhost:8080`（`vite.config.ts` 的 `proxy`）
- 正式環境：瀏覽器只連 Nginx，Nginx 再把 `/api` 轉給 8081（`docs/nginx.conf.example`）

對瀏覽器來說前後端都是同一個網址，所以後端不需要 `CorsConfig`。

---

## 10. TypeScript 速成（對照 Java）

TypeScript = JavaScript + 型別。型別只在寫程式和打包時檢查，**打包後全部消失**。

| Java | TypeScript |
|---|---|
| `String name = "Amy";` | `const name: string = 'Amy';`（型別通常可以省略，會自動推斷） |
| `int`、`long`、`double` | 全部都是 `number` |
| `List<String>` | `string[]` |
| `Map<String, Integer>` | `Map<string, number>` |
| `record Player(Long id, String name)` | `interface Player { id: number; name: string; }` |
| `Integer loss`（可能 null） | `loss: number \| null` |
| `final` | `const`（不會再指定新值）；會變的用 `let` |
| `list.stream().map(x -> x.id).toList()` | `list.map((x) => x.id)` |
| `.filter(...)`、`.anyMatch(...)` | `.filter(...)`、`.some(...)` |
| `Optional.ofNullable(a).map(...).orElse(0)` | `a?.score ?? 0` |
| `String.valueOf(x)` / `Integer.parseInt(s)` | `String(x)` / `Number(s)` |
| `==`（物件比較用 `equals`） | 一律用 `===` |

`?.` 和 `??`：
- `scoreboard.value?.players`：`scoreboard.value` 是 null 的話直接回 `undefined`，不會丟 NullPointerException
- `x ?? 0`：x 是 null 或 undefined 時用 0

---

## 11. 完整走一遍：「新增一局」從按鈕到 DB

情境：記分表頁，4 位玩家，阿明留空（贏家），小華 5、Amy 3、amy 12，按「記分」。

### ① 輸入框 → 資料（`components/LossInputList.vue`）

每個 `<v-text-field v-model="inputs[index]" inputmode="numeric">` 綁定到 `inputs` 陣列。`inputmode="numeric"` 讓手機跳出數字鍵盤。打完後父頁面的 `inputs.value` 是：
```ts
['', '5', '3', '12']
```

### ② 按下「記分」（`views/ScoreboardView.vue` 的 `onSubmit`）

```ts
const error = validateLosses(inputs.value);   // 1. 前端先檢查（utils/score.ts）
if (error) { notifyError(error); return; }    //    兩個留空 → 直接提示，不送後端

submitting.value = true;                      // 2. 按鈕轉圈並鎖住，避免連按兩下多一局
const roundNo = await addRound(sessionId, {
  losses: toLossItems(playerIds, inputs.value),
});
```

`toLossItems` 把輸入轉成 API 格式（留空 → `null`）：
```json
{ "losses": [
  { "playerId": 17, "loss": null },
  { "playerId": 18, "loss": 5 },
  { "playerId": 19, "loss": 3 },
  { "playerId": 20, "loss": 12 }
]}
```

### ③ 送出請求（`api/round.ts` → `api/http.ts`）

axios 送出 `POST /api/sessions/5/rounds`。
- 開發時：Vite 轉給 `localhost:8080`
- 正式環境：Nginx 轉給 `127.0.0.1:8081`

### ④ 後端（你熟悉的部分）

1. `GameScoreController.addRound()`：`@Valid` 檢查 `RoundRequest`（`@Min(1)` 等）
2. `AddRoundService.execute()`：
   - `SessionRepository.findByIdForUpdate()`：用悲觀鎖鎖住場次，同時兩個請求也不會算出同一個局數
   - `Big2ScoreCalculator.validate()`：玩家要對、贏家剛好一位、輸分大於 0
   - `Big2ScoreCalculator.calculate()`：阿明 +20、小華 -5、Amy -3、amy -12
   - 寫入 `t_score` 4 筆，`round_no` 是目前最大局數 + 1
3. 回傳 `{ "code": 200, "message": "成功", "data": { "roundNo": 1 } }`

如果失敗（例如場次已被刪除），`GlobalExceptionHandler` 回 `{ "code": 404, "message": "場次不存在" }`，前端 `http.ts` 的攔截器自動顯示「場次不存在」。

### ⑤ 回到前端更新畫面

```ts
notifySuccess(`第 ${roundNo} 局已記分`);
await loadScoreboard();       // 重新查記分表（總分由後端算好），並清空輸入框
// finally：submitting.value = false → 按鈕解鎖
```

`scoreboard` 被換成新資料 → Vue 自動重畫總分和歷史分數。整個過程**頁面沒有重新載入**。

---

## 12. Vuetify 元件和響應式排版

Vuetify 是 Material Design 風格的 UI 元件庫，類似 Bootstrap，但每個元件都是 Vue 元件。用法是直接在 template 寫 `<v-xxx>`，不用 import（`vite.config.ts` 的 `vite-plugin-vuetify` 會自動引入，而且只打包有用到的元件）。

### 設定集中在一個檔案

`src/plugins/vuetify.ts` 類似 Spring 的 `@Configuration`：
- **主題**：主色是牌桌綠；`defaultTheme: 'system'` 讓手機或電腦切到深色模式時，畫面自動變深色
- **明暗切換鈕**：右上角的月亮 / 太陽按鈕（`composables/useThemeMode.ts`）。用 Vuetify 的 `useTheme().change('dark')` 切換，選擇存在瀏覽器的 localStorage（類似存在這台裝置的 cookie），下次打開還是同一個模式
- **輸紅贏綠**：用主題的 `error`（紅）、`success`（綠），畫面上寫 `class="text-error"` / `class="text-success"`，深色模式會自動換成比較亮的紅綠
- **預設值**（`defaults`）：例如所有輸入框都是外框樣式，不用每個地方都寫一次

### 用到的元件

| 元件 | 用在哪裡 |
|---|---|
| `v-app` / `v-app-bar` / `v-main` | 最外層、上方的綠色標題列、主要內容區（`App.vue`） |
| `v-container` | 內容區，加上 `page-narrow`（最寬 600px）或 `page-wide`（最寬 800px）讓寬螢幕置中 |
| `v-card` | 白色（深色模式是深灰）的區塊 |
| `v-list` / `v-list-item` | 場次列表（`:to` 點了直接換頁）、目前積分排名、本局輸分（一人一列） |
| `v-avatar` | 目前積分左邊的名次圓圈 |
| `v-text-field` | 輸入框；`inputmode="numeric"` 跳數字鍵盤；`:error-messages` 顯示紅字 |
| `v-number-input` | 人數的 −／+ |
| `v-btn` | 按鈕；`:loading="true"` 會轉圈且不能再按 |
| `v-table` | 歷史分數表格 |
| `v-dialog` | 刪除的確認視窗 |
| `v-snackbar-queue` | 畫面下方的提示訊息（`composables/useNotify.ts`） |
| `v-progress-linear` / `v-empty-state` | 載入中 / 沒資料 |
| `v-icon` | 圖示，來自 `@mdi/js`（例如 `mdiDeleteOutline` 是垃圾桶） |

### 響應式（RWD）：同一個畫面，手機和電腦排法不同

Vuetify 的格線把一列分成 **12 格**，用 `v-row` 包 `v-col`，再指定「在多寬的螢幕上占幾格」：

```vue
<v-row>
  <v-col cols="6" sm="3"> ... </v-col>
</v-row>
```

| 屬性 | 意思 |
|---|---|
| `cols="6"` | 預設（手機）占 6 格 → 一列 2 個 |
| `sm="3"` | 螢幕寬 600px 以上（平板、電腦）占 3 格 → 一列 4 個 |

如果用過 Bootstrap，這就是 `col-6 col-sm-3`。專案裡的例子：

| 地方 | 手機 | 寬螢幕 |
|---|---|---|
| 修改一局的「原本的分數」方塊 | 一列 2 個 | 一列 4 個 |
| 建立場次的玩家名稱 | 一列 1 個 | 一列 2 個 |
| 首頁的人數和「新增」按鈕 | 上下排 | 左右排 |
| 歷史分數表格 | 太寬時左右滑（`text-no-wrap`） | 全部顯示 |

文件：https://vuetifyjs.com/

---

## 13. 為什麼打包後看不到註解

原始碼裡有大量中文註解，但不希望打包後的網站看得到：

| 註解種類 | 怎麼消失的 |
|---|---|
| `<!-- -->`（template） | Vue 在正式打包時預設不保留 |
| `//`、`/* */`（script） | 打包時壓縮（minify）會移除 |
| `/** */`（型別上的說明） | TypeScript 的型別整個會被移除 |
| sourcemap（可以還原原始碼的檔案） | `vite.config.ts` 設定 `sourcemap: false` 不產生 |

唯一會被保留的是 `/*!` 開頭或含 `@license` 的註解，所以專案規定不要這樣寫。檢查方式見 `docs/佈版說明.md` 的「5-2 更新前端」A。

---

## 14. 練習題

照順序做，每題改完用 `npm run dev` 看結果。

1. **改文字**：把首頁的「新增」按鈕改成「開新場次」（`SessionListView.vue`）
2. **v-if**：記分表頁，局數是 0 時，在總分上方顯示一行「還沒開始，輸入第一局吧」
3. **computed**：記分表頁加一個 computed，算出「目前領先的玩家名稱」，顯示在場次名稱下方
4. **新元件**：把記分表頁的「歷史分數」表格抽成 `components/HistoryTable.vue`，用 props 傳入 `players` 和 `rounds`
5. **完整功能**：場次列表顯示每場的局數（要改後端 DTO、`types/api.ts`、畫面，走一遍第 11 節的流程）
