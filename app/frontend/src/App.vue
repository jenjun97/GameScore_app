<!--
  最外層的元件：每一頁都會共用這個外框（類似 Thymeleaf 的 layout 模板）
  上面是標題列，中間 <router-view> 依網址換成對應頁面，下方是提示訊息
-->
<script setup lang="ts">
import { computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import {
  mdiArrowLeft,
  mdiCardsPlayingOutline,
  mdiWeatherNight,
  mdiWhiteBalanceSunny,
} from '@mdi/js';
import { useNotify } from '@/composables/useNotify';
import { useThemeMode } from '@/composables/useThemeMode';

const route = useRoute();
const router = useRouter();
const { messages } = useNotify();

// 明亮 / 黑暗模式：一打開就套用上次的選擇
const { isDark, restore, toggle } = useThemeMode();
restore();

// 標題列文字：從路由的 meta.title 取（見 router/index.ts）
const title = computed(() => {
  const metaTitle = route.meta.title;
  return typeof metaTitle === 'function' ? metaTitle(route) : (metaTitle ?? '遊戲記分表');
});

// 按左上角的返回
function goBack() {
  if (route.meta.back) {
    router.push(route.meta.back(route));
  }
}
</script>

<template>
  <!-- v-app 是 Vuetify 的最外層，一定要有，主題顏色和版面都靠它 -->
  <v-app>
    <v-app-bar color="primary" density="comfortable" flat>
      <!-- 有設定返回目的地的頁面才顯示返回按鈕，首頁顯示撲克牌圖示 -->
      <template #prepend>
        <v-btn v-if="route.meta.back" :icon="mdiArrowLeft" aria-label="返回" @click="goBack" />
        <v-icon v-else :icon="mdiCardsPlayingOutline" class="ms-3" />
      </template>
      <v-app-bar-title>{{ title }}</v-app-bar-title>
      <!-- 右上角的明暗切換鈕：現在是黑暗就顯示太陽（按了變明亮），反之顯示月亮 -->
      <template #append>
        <v-btn
          :icon="isDark ? mdiWhiteBalanceSunny : mdiWeatherNight"
          :aria-label="isDark ? '切換成明亮模式' : '切換成黑暗模式'"
          @click="toggle"
        />
      </template>
    </v-app-bar>

    <!-- v-main：主要內容區，會自動避開上面的標題列 -->
    <v-main>
      <router-view />
    </v-main>

    <!-- 全站的提示訊息，由 composables/useNotify.ts 控制 -->
    <v-snackbar-queue v-model="messages" location="bottom" timeout="2500" />
  </v-app>
</template>
