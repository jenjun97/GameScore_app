// 明亮 / 黑暗模式切換
// 第一次打開時跟著系統設定；按過切換鈕後，記住使用者的選擇（存在這台裝置的瀏覽器裡）
import { computed } from 'vue';
import { useTheme } from 'vuetify';

/** 存在瀏覽器 localStorage 的 key */
const STORAGE_KEY = 'gamescore-theme';

// localStorage 在無痕模式等情況可能無法使用，所以讀寫都包 try/catch，失敗就當作沒存
function readSaved(): string | null {
  try {
    return localStorage.getItem(STORAGE_KEY);
  } catch {
    return null;
  }
}

function save(name: string) {
  try {
    localStorage.setItem(STORAGE_KEY, name);
  } catch {
    // 存不了也沒關係，只是下次打開又會跟著系統
  }
}

export function useThemeMode() {
  const theme = useTheme();

  // 目前是不是黑暗模式（不管是系統決定的還是使用者選的）
  const isDark = computed(() => theme.current.value.dark);

  // 套用之前存過的選擇；只接受 light / dark，其他值忽略
  function restore() {
    const saved = readSaved();
    if (saved === 'light' || saved === 'dark') {
      theme.change(saved);
    }
  }

  // 切換明亮 / 黑暗，並記住
  function toggle() {
    const next = isDark.value ? 'light' : 'dark';
    theme.change(next);
    save(next);
  }

  return { isDark, restore, toggle };
}
