// ESLint 設定：檢查程式寫法（類似 Java 的 Checkstyle）
// 排版（引號、分號、縮排）交給 Prettier，所以最後加 eslint-config-prettier 關掉衝突的規則
import js from '@eslint/js';
import tseslint from 'typescript-eslint';
import pluginVue from 'eslint-plugin-vue';
import prettier from 'eslint-config-prettier';

export default tseslint.config(
  { ignores: ['dist/**', 'node_modules/**'] },
  js.configs.recommended,
  ...tseslint.configs.recommended,
  ...pluginVue.configs['flat/recommended'],
  {
    files: ['**/*.vue'],
    languageOptions: {
      parserOptions: { parser: tseslint.parser },
    },
  },
  {
    rules: {
      // 頁面元件名稱是單一字也允許（例如 App.vue）
      'vue/multi-word-component-names': 'off',
    },
  },
  prettier,
);
