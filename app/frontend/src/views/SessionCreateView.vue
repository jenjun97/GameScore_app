<!--
  建立場次：輸入場次名稱和每位玩家的名稱，按「開局」建立
  網址：/sessions/new?playerCount=N
-->
<script setup lang="ts">
import { computed, ref } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { mdiPlay } from '@mdi/js';
import { createSession } from '@/api/session';
import { notifyError } from '@/composables/useNotify';
import { findDuplicateNames } from '@/utils/name';

const route = useRoute();
const router = useRouter();

// 從網址取人數（類似 @RequestParam），不是 2～8 的話就用 4
const rawCount = Number(route.query.playerCount);
const playerCount = Number.isInteger(rawCount) && rawCount >= 2 && rawCount <= 8 ? rawCount : 4;

// 表單資料
const sessionName = ref('');
// 每位玩家一格，Array(n).fill('') 會產生 n 個空字串
const playerNames = ref<string[]>(Array(playerCount).fill(''));
// 送出中：按鈕顯示轉圈並鎖住，避免連按兩下建立兩個場次
const submitting = ref(false);
// 按過「開局」之後才顯示必填的紅字，避免一進頁面就滿版紅字
const submitted = ref(false);

// computed：由其他變數算出來的值，來源變了會自動重算（類似一個會自動更新的 getter）
// 每一格是否和別格同名
const duplicates = computed(() => findDuplicateNames(playerNames.value));

// 場次名稱的錯誤訊息
const sessionNameError = computed(() =>
  submitted.value && sessionName.value.trim() === '' ? '請輸入場次名稱' : '',
);

// 第 index 位玩家的錯誤訊息（同名的錯誤不用等按開局，打完就提示）
function playerNameError(index: number): string {
  if (duplicates.value[index]) {
    return '名稱重複';
  }
  if (submitted.value && playerNames.value[index]!.trim() === '') {
    return '請輸入玩家名稱';
  }
  return '';
}

// 按輸入框右邊的 ✕（clearable）清除時，Vuetify 傳來的是 null 不是 ''，統一轉成 ''，
// 否則上面的 .trim() 會出錯（TypeError: Cannot read properties of null）
function onSessionNameInput(value: string | null) {
  sessionName.value = value ?? '';
}

function onPlayerNameInput(index: number, value: string | null) {
  playerNames.value[index] = value ?? '';
}

// 整張表單有沒有錯
function hasError(): boolean {
  return (
    sessionNameError.value !== '' ||
    playerNames.value.some((_, index) => playerNameError(index) !== '')
  );
}

// 按「開局」
async function onSubmit() {
  // 1. 檢查表單，有錯就停下來，已輸入的內容都保留在欄位裡
  submitted.value = true;
  if (hasError()) {
    notifyError('請修正紅字的欄位');
    return;
  }
  // 2. 呼叫 API 建立場次，名稱去掉頭尾空白再送
  submitting.value = true;
  try {
    const id = await createSession({
      sessionName: sessionName.value.trim(),
      playerNames: playerNames.value.map((name) => name.trim()),
    });
    // 3. 成功就換到記分表；用 replace 讓「上一頁」不會回到這個表單
    router.replace({ name: 'scoreboard', params: { id } });
  } catch {
    // 失敗的訊息已經在 http.ts 統一跳出來了，這裡只要解除按鈕鎖定
    submitting.value = false;
  }
}
</script>

<template>
  <v-container class="page-narrow">
    <v-card class="mb-4" title="場次">
      <v-card-text>
        <!--
          :error-messages 有內容時，欄位變紅並在下方顯示紅字
          不用 v-model，改成 :model-value（顯示）+ @update:model-value（改值），才能把 null 轉成 ''
        -->
        <v-text-field
          :model-value="sessionName"
          label="場次名稱"
          placeholder="例如：小p家，13支"
          maxlength="50"
          counter
          :error-messages="sessionNameError"
          clearable
          @update:model-value="onSessionNameInput"
        />
      </v-card-text>
    </v-card>

    <v-card class="mb-4" :title="`玩家（${playerCount} 位）`" subtitle="依座位順序">
      <v-card-text>
        <!-- 響應式：手機一列 1 個（cols="12"），寬螢幕一列 2 個（sm="6"） -->
        <v-row>
          <v-col v-for="(_, index) in playerNames" :key="index" cols="12" sm="6">
            <v-text-field
              :model-value="playerNames[index]"
              :label="`玩家 ${index + 1}`"
              maxlength="20"
              :error-messages="playerNameError(index)"
              clearable
              @update:model-value="(value: string | null) => onPlayerNameInput(index, value)"
            />
          </v-col>
        </v-row>
      </v-card-text>
    </v-card>

    <!-- :loading 為 true 時按鈕會轉圈，而且不能再按 -->
    <v-btn
      color="primary"
      size="x-large"
      block
      :loading="submitting"
      :prepend-icon="mdiPlay"
      @click="onSubmit"
    >
      開局
    </v-btn>
  </v-container>
</template>
