// Vuetify 設定：主題顏色、明暗模式、語系、圖示
// 類似後端的 @Configuration：集中設定，main.ts 載入一次就全站生效
import 'vuetify/styles';
import { createVuetify } from 'vuetify';
import { aliases, mdi } from 'vuetify/iconsets/mdi-svg';
import { zhHant } from 'vuetify/locale';

export default createVuetify({
  theme: {
    // 'system'：跟著手機或電腦的設定，系統是深色模式時，畫面自動變深色
    defaultTheme: 'system',
    themes: {
      // 淺色：主色是牌桌綠
      light: {
        dark: false,
        colors: {
          primary: '#1B5E20',
          secondary: '#5D4037',
          // 贏的分數用 success（綠）、輸的用 error（紅）
          success: '#2E7D32',
          error: '#C62828',
          background: '#F4F6F4',
        },
      },
      // 深色：顏色調亮一點，在深色背景上才看得清楚
      dark: {
        dark: true,
        colors: {
          primary: '#2E7D32',
          secondary: '#BCAAA4',
          success: '#81C784',
          error: '#EF5350',
        },
      },
    },
  },
  // 圖示用 SVG 版的 Material Design Icons，只打包有用到的圖示
  icons: {
    defaultSet: 'mdi',
    aliases,
    sets: { mdi },
  },
  // Vuetify 內建文字（例如「沒有資料」）用繁體中文
  locale: {
    locale: 'zhHant',
    messages: { zhHant },
  },
  // 全站元件的預設值，不用每個地方都寫一次
  defaults: {
    // hide-details="auto"：只有出錯時才在欄位下方留空間顯示紅字，平常欄位比較緊湊
    VTextField: { variant: 'outlined', density: 'comfortable', hideDetails: 'auto' },
    VNumberInput: { variant: 'outlined', density: 'comfortable' },
    VBtn: { rounded: 'lg' },
    VCard: { rounded: 'lg' },
  },
});
