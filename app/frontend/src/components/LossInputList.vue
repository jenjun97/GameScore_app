<!--
  每位玩家一列的輸分輸入（新增一局、修改一局共用）
  用法：<LossInputList v-model="inputs" :players="players" />
  類似 Thymeleaf 的 th:fragment，可以在多個頁面重複使用
  玩家的順序由父頁面決定（目前兩個頁面都依 id 排序後才傳進來）
-->
<script setup lang="ts">
/** 這個元件需要的玩家資料（只要 id 和名稱） */
export interface LossInputPlayer {
  id: number;
  name: string;
}

// props：父頁面傳進來的資料（唯讀），類似呼叫 method 時傳的參數
defineProps<{
  players: LossInputPlayer[];
}>();

// v-model：和父頁面「雙向綁定」的輸入內容，每位玩家一個字串，順序和 players 相同
// 子元件改了，父頁面的變數也會跟著變（類似 th:field 綁定到同一個物件）
const inputs = defineModel<string[]>({ required: true });

// 輸入框內容改變時呼叫
// 按輸入框右邊的 ✕（clearable）清除時，Vuetify 傳來的是 null 不是 ''，
// 這裡統一轉成 ''，後面檢查時才能安全呼叫 .trim()
function onInput(index: number, value: string | null) {
  inputs.value[index] = value ?? '';
}
</script>

<template>
  <!-- 列表：每位玩家一列，左邊是名字，右邊是輸入框 -->
  <v-list class="py-0" bg-color="transparent">
    <!-- v-for 類似 th:each：每位玩家產生一列；:key 讓 Vue 分辨每一列 -->
    <v-list-item v-for="(player, index) in players" :key="player.id" class="px-0">
      <div class="d-flex align-center ga-3">
        <!-- text-truncate：名字太長時用 … 截斷，不會把輸入框擠掉 -->
        <div class="loss-name text-body-1 text-truncate">{{ player.name }}</div>
        <!--
          inputmode="numeric"：手機上跳出數字鍵盤
          type 用 text 不用 number，是為了避免桌機出現上下箭頭、滾輪會改到數字
          不用 v-model，改成 :model-value（顯示）+ @update:model-value（改值），才能把 null 轉成 ''
        -->
        <v-text-field
          :model-value="inputs[index]"
          :aria-label="`${player.name} 的輸分`"
          placeholder="贏家留空"
          type="text"
          inputmode="numeric"
          pattern="[0-9]*"
          maxlength="6"
          density="compact"
          hide-details
          clearable
          @update:model-value="(value: string | null) => onInput(index, value)"
        />
      </div>
    </v-list-item>
  </v-list>
</template>

<style scoped>
/* 名字欄固定寬度，讓每一列的輸入框對齊 */
.loss-name {
  flex: 0 0 7em;
}
</style>
