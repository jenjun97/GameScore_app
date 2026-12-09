<!--
  首頁：選人數新增場次、歷史場次列表、刪除場次
  網址：/
-->
<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { useRouter } from 'vue-router';
import { mdiAccountGroup, mdiDeleteOutline, mdiPlus } from '@mdi/js';
import { deleteSession, listSessions } from '@/api/session';
import { notifySuccess } from '@/composables/useNotify';
import type { SessionItem } from '@/types/api';

// useRouter() 拿到路由器，用來換頁（類似 Controller 回傳 "redirect:/xxx"）
const router = useRouter();

// ref() 建立「會被畫面追蹤」的變數：值一改，畫面上用到它的地方會自動更新
// 在 <script> 裡要用 .value 取值；在 <template> 裡直接寫名字就好
const sessions = ref<SessionItem[]>([]);
const loading = ref(true);
// 新場次的人數，預設 4 人
const playerCount = ref(4);

// 刪除確認視窗：要刪哪一場（null 代表視窗關著）
const deleteTarget = ref<SessionItem | null>(null);
// 刪除中：鎖住「刪除」按鈕
const deleting = ref(false);

// 讀取場次列表
async function loadSessions() {
  loading.value = true;
  try {
    sessions.value = await listSessions();
  } finally {
    loading.value = false;
  }
}

// 到建立場次頁，人數放在網址的 query：/sessions/new?playerCount=4
function goCreate() {
  router.push({ name: 'sessionCreate', query: { playerCount: playerCount.value } });
}

// 確認視窗按「刪除」
async function confirmDelete() {
  if (!deleteTarget.value) {
    return;
  }
  deleting.value = true;
  try {
    await deleteSession(deleteTarget.value.id);
    notifySuccess('已刪除');
    deleteTarget.value = null;
    await loadSessions();
  } catch {
    // 失敗的訊息已經在 http.ts 統一跳出來了
  } finally {
    deleting.value = false;
  }
}

// onMounted：頁面顯示出來後執行一次（類似 Controller 在 return 頁面前先查資料）
onMounted(loadSessions);
</script>

<template>
  <!-- v-container：內容區；page-wide 讓寬螢幕上最寬 800px 並置中 -->
  <v-container class="page-wide">
    <!-- 新增場次 -->
    <v-card class="mb-6">
      <v-card-title class="d-flex align-center ga-2">
        <v-icon :icon="mdiAccountGroup" color="primary" />
        新增場次
      </v-card-title>
      <v-card-text>
        <!--
          響應式：手機上（cols="12"）人數和按鈕上下排；
          寬螢幕（sm 以上）左右排，人數占 8 格、按鈕占 4 格
        -->
        <v-row align="center" density="compact">
          <v-col cols="12" sm="8">
            <v-number-input
              v-model="playerCount"
              label="玩家人數"
              :min="2"
              :max="8"
              control-variant="split"
              hide-details
            />
          </v-col>
          <v-col cols="12" sm="4">
            <v-btn color="primary" size="large" block :prepend-icon="mdiPlus" @click="goCreate">
              新增
            </v-btn>
          </v-col>
        </v-row>
      </v-card-text>
    </v-card>

    <!-- 歷史場次 -->
    <div class="text-subtitle-1 text-medium-emphasis mb-2">歷史場次</div>
    <v-card>
      <v-progress-linear v-if="loading" indeterminate color="primary" />
      <v-empty-state
        v-else-if="sessions.length === 0"
        title="還沒有場次"
        text="選好人數，按「新增」開始第一場"
      />
      <v-list v-else lines="two">
        <!-- :to 點了直接換到記分表頁（類似 th:href） -->
        <v-list-item
          v-for="session in sessions"
          :key="session.id"
          :title="session.sessionName"
          :subtitle="session.createdAt"
          :to="{ name: 'scoreboard', params: { id: session.id } }"
        >
          <template #append>
            <!-- @click.prevent.stop：只開刪除視窗，不要觸發外層的換頁 -->
            <v-btn
              :icon="mdiDeleteOutline"
              variant="text"
              color="error"
              :aria-label="`刪除 ${session.sessionName}`"
              @click.prevent.stop="deleteTarget = session"
            />
          </template>
        </v-list-item>
      </v-list>
    </v-card>
  </v-container>

  <!-- 刪除確認視窗：deleteTarget 有值就打開 -->
  <v-dialog
    :model-value="deleteTarget !== null"
    max-width="400"
    @update:model-value="deleteTarget = null"
  >
    <v-card title="刪除場次">
      <v-card-text>確定要刪除「{{ deleteTarget?.sessionName }}」嗎？</v-card-text>
      <v-card-actions>
        <v-spacer />
        <v-btn :disabled="deleting" @click="deleteTarget = null">取消</v-btn>
        <v-btn color="error" variant="flat" :loading="deleting" @click="confirmDelete">刪除</v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>
</template>
