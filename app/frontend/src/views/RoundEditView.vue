<!--
  修改某一局：上面顯示原本的分數，下面輸入新的輸分
  網址：/sessions/:id/rounds/:roundNo/edit
-->
<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { mdiContentSave } from '@mdi/js';
import { getRound, updateRound } from '@/api/round';
import { notifyError, notifySuccess } from '@/composables/useNotify';
import { scoreClass, sortById, toLossItems, validateLosses } from '@/utils/score';
import LossInputList from '@/components/LossInputList.vue';
import type { Round } from '@/types/api';

const route = useRoute();
const router = useRouter();

// 從網址取場次 id 和局數
const sessionId = Number(route.params.id);
const roundNo = Number(route.params.roundNo);

// 這一局原本的資料，還沒載入前是 null
const round = ref<Round | null>(null);
// 新的輸分
const inputs = ref<string[]>([]);
// 送出中：鎖住「儲存」按鈕
const submitting = ref(false);

// 這一局每位玩家的分數，依玩家 id 由小到大排（輸入框也照這個順序）
const sortedScores = computed(() => sortById(round.value?.scores ?? [], (s) => s.playerId));

// 給 LossInputList 用的玩家清單
const inputPlayers = computed(() =>
  sortedScores.value.map((s) => ({ id: s.playerId, name: s.playerName })),
);

// 回記分表
function goBack() {
  router.replace({ name: 'scoreboard', params: { id: sessionId } });
}

// 讀取這一局，並把原本的輸分先填進輸入框（輸家：-12 → 12；贏家：留空）
async function loadRound() {
  try {
    round.value = await getRound(sessionId, roundNo);
    inputs.value = sortedScores.value.map((s) => (s.score < 0 ? String(-s.score) : ''));
  } catch {
    // 這一局不存在等錯誤：訊息已在 http.ts 跳出，回記分表
    goBack();
  }
}

// 按「儲存」
async function onSubmit() {
  // 1. 前端檢查，規則和後端相同
  const error = validateLosses(inputs.value);
  if (error) {
    notifyError(error);
    return;
  }
  // 2. 呼叫 API 修改這一局
  submitting.value = true;
  try {
    const playerIds = inputPlayers.value.map((p) => p.id);
    await updateRound(sessionId, roundNo, { losses: toLossItems(playerIds, inputs.value) });
    notifySuccess(`第 ${roundNo} 局已修改`);
    // 3. 回記分表
    goBack();
  } catch {
    // 失敗：解除按鈕鎖定，輸入的內容保留
    submitting.value = false;
  }
}

onMounted(loadRound);
</script>

<template>
  <v-container class="page-narrow">
    <v-progress-linear v-if="!round" indeterminate color="primary" />

    <template v-else>
      <!-- 原本的分數：手機一列 2 個，寬螢幕一列 4 個；順序和下面的輸入框一樣（依 id） -->
      <div class="text-subtitle-1 text-medium-emphasis mb-2">原本的分數</div>
      <v-row density="compact" class="mb-4">
        <v-col v-for="item in sortedScores" :key="item.playerId" cols="6" sm="3">
          <v-card variant="tonal" class="text-center pa-3">
            <div class="text-body-2 text-truncate">{{ item.playerName }}</div>
            <div class="text-h6 font-weight-bold tabular-nums" :class="scoreClass(item.score)">
              {{ item.score }}
            </div>
          </v-card>
        </v-col>
      </v-row>

      <!-- 新的輸分 -->
      <v-card title="新的輸分" subtitle="贏家留空，自動計算">
        <v-card-text>
          <LossInputList v-model="inputs" :players="inputPlayers" />
        </v-card-text>
        <v-card-actions class="px-4 pb-4">
          <v-btn
            color="primary"
            variant="flat"
            size="large"
            block
            :loading="submitting"
            :prepend-icon="mdiContentSave"
            @click="onSubmit"
          >
            儲存
          </v-btn>
        </v-card-actions>
      </v-card>
    </template>
  </v-container>
</template>
