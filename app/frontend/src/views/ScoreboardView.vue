<!--
  記分表：總分、輸入本局輸分、歷史分數、修改某一局
  網址：/sessions/:id
-->
<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { mdiCheck, mdiPencilOutline } from '@mdi/js';
import { getScoreboard } from '@/api/session';
import { addRound } from '@/api/round';
import { notifyError, notifySuccess } from '@/composables/useNotify';
import { rankByScore, scoreClass, sortById, toLossItems, validateLosses } from '@/utils/score';
import LossInputList from '@/components/LossInputList.vue';
import type { RoundScores, Scoreboard } from '@/types/api';

const route = useRoute();
const router = useRouter();

// 從網址取場次 id（類似 @PathVariable）
const sessionId = Number(route.params.id);

// 記分表資料，還沒載入前是 null
const scoreboard = ref<Scoreboard | null>(null);
// 本局每位玩家的輸分輸入框內容
const inputs = ref<string[]>([]);
// 送出中：鎖住「記分」按鈕，避免連按兩下多新增一局
const submitting = ref(false);

// 給 LossInputList 用的玩家清單（只要 id 和名稱），依 id 由小到大排
// 輸入框的內容 inputs 和這個清單的順序一一對應，送出時也用同一個順序
const inputPlayers = computed(() =>
  sortById(scoreboard.value?.players ?? [], (p) => p.id).map((p) => ({
    id: p.id,
    name: p.playerName,
  })),
);

// 目前積分：依總分由高到低排，並算出名次（同分同名次）
const rankedPlayers = computed(() =>
  rankByScore(scoreboard.value?.players ?? [], (p) => p.totalScore),
);

// 名次圓圈的顏色：第 1 名用主色，其他用灰色
function rankColor(rank: number): string {
  return rank === 1 ? 'primary' : 'grey';
}

// 歷史分數：新的局排在上面，方便看最近幾局
const roundsNewestFirst = computed(() => [...(scoreboard.value?.rounds ?? [])].reverse());

// 取某一局中某位玩家的分數（用 playerId 找，不依賴順序）
function scoreOf(round: RoundScores, playerId: number): number {
  return round.scores.find((s) => s.playerId === playerId)?.score ?? 0;
}

// 讀取記分表，並把輸入框清空
async function loadScoreboard() {
  try {
    scoreboard.value = await getScoreboard(sessionId);
    inputs.value = scoreboard.value.players.map(() => '');
  } catch {
    // 場次不存在等錯誤：訊息已在 http.ts 跳出，回首頁
    router.replace({ name: 'sessionList' });
  }
}

// 按「記分」
async function onSubmit() {
  // 1. 先在前端檢查，規則和後端相同，有錯就不送
  const error = validateLosses(inputs.value);
  if (error) {
    notifyError(error);
    return;
  }
  // 2. 呼叫 API 新增一局
  submitting.value = true;
  try {
    const playerIds = inputPlayers.value.map((p) => p.id);
    const roundNo = await addRound(sessionId, { losses: toLossItems(playerIds, inputs.value) });
    notifySuccess(`第 ${roundNo} 局已記分`);
    // 3. 重新讀取記分表（總分由後端算好）
    await loadScoreboard();
  } catch {
    // 失敗：訊息已在 http.ts 跳出；輸入的內容保留，讓使用者修改後再送
  } finally {
    submitting.value = false;
  }
}

onMounted(loadScoreboard);
</script>

<template>
  <!-- page-narrow：寬螢幕上最寬 600px 並置中（單欄） -->
  <v-container class="page-narrow">
    <v-progress-linear v-if="!scoreboard" indeterminate color="primary" />

    <!-- <template> 本身不會出現在畫面上，只用來把一群元素包起來一起判斷 v-else -->
    <template v-else>
      <div class="mb-4">
        <div class="text-h6">{{ scoreboard.sessionName }}</div>
        <div class="text-body-2 text-medium-emphasis">
          {{ scoreboard.createdAt }}・共 {{ scoreboard.roundCount }} 局
        </div>
      </div>

      <!--
        目前積分：列表，依總分由高到低，左邊圓圈是名次
        每一列底色深淺交錯（斑馬紋），比較容易看出名字和分數是同一列
      -->
      <v-card class="mb-4" title="目前積分">
        <v-list class="py-0">
          <v-list-item
            v-for="(player, index) in rankedPlayers"
            :key="player.id"
            :class="index % 2 === 0 ? 'rank-row-even' : 'rank-row-odd'"
          >
            <template #prepend>
              <v-avatar :color="rankColor(player.rank)" size="32" class="me-3">
                <span class="text-body-2 font-weight-bold">{{ player.rank }}</span>
              </v-avatar>
            </template>
            <v-list-item-title>{{ player.playerName }}</v-list-item-title>
            <!-- :class 依分數動態加 class：輸紅贏綠 -->
            <template #append>
              <span
                class="text-h6 font-weight-bold tabular-nums"
                :class="scoreClass(player.totalScore)"
              >
                {{ player.totalScore }}
              </span>
            </template>
          </v-list-item>
        </v-list>
      </v-card>

      <!-- 本局輸分 -->
      <v-card class="mb-4" title="本局輸分" subtitle="贏家留空，自動計算">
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
            :prepend-icon="mdiCheck"
            @click="onSubmit"
          >
            記分
          </v-btn>
        </v-card-actions>
      </v-card>

      <!-- 歷史分數：人多時表格可以左右滑 -->
      <v-card title="歷史分數">
        <v-empty-state
          v-if="scoreboard.rounds.length === 0"
          size="48"
          text="還沒有記分，輸入第一局吧"
        />
        <!-- text-no-wrap：文字不換行，人多時表格可以左右滑，不會把名字擠成直的 -->
        <v-table v-else density="comfortable" class="tabular-nums text-no-wrap">
          <thead>
            <tr>
              <th class="text-center">局</th>
              <th v-for="player in scoreboard.players" :key="player.id" class="text-center">
                {{ player.playerName }}
              </th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="round in roundsNewestFirst" :key="round.roundNo">
              <td class="text-center text-medium-emphasis">{{ round.roundNo }}</td>
              <td
                v-for="player in scoreboard.players"
                :key="player.id"
                class="text-center"
                :class="scoreClass(scoreOf(round, player.id))"
              >
                {{ scoreOf(round, player.id) }}
              </td>
              <td class="text-center">
                <v-btn
                  :icon="mdiPencilOutline"
                  size="small"
                  variant="text"
                  :aria-label="`修改第 ${round.roundNo} 局`"
                  :to="{ name: 'roundEdit', params: { id: sessionId, roundNo: round.roundNo } }"
                />
              </td>
            </tr>
          </tbody>
        </v-table>
      </v-card>
    </template>
  </v-container>
</template>

<style scoped>
/*
  目前積分的斑馬紋：深淺兩種底色交錯，每一列由左到右淡出（漸層）
  rgb(var(--v-theme-primary))：主題的主色（牌桌綠），明亮 / 黑暗模式會自動換成各自的綠
  最後一個數字是透明度，0.04 很淡、0.14 比較明顯
*/
.rank-row-even {
  background: linear-gradient(
    to right,
    rgba(var(--v-theme-primary), 0.04),
    rgba(var(--v-theme-primary), 0.01)
  );
}

.rank-row-odd {
  background: linear-gradient(
    to right,
    rgba(var(--v-theme-primary), 0.14),
    rgba(var(--v-theme-primary), 0.05)
  );
}

/* 黑暗模式：背景是深灰，綠色要濃一點才看得出深淺交錯 */
.v-theme--dark .rank-row-odd {
  background: linear-gradient(
    to right,
    rgba(var(--v-theme-primary), 0.32),
    rgba(var(--v-theme-primary), 0.12)
  );
}
</style>
