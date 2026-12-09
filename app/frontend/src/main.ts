// 程式進入點：建立 Vue 應用程式、掛上路由和 Vuetify，然後顯示在 index.html 的 <div id="app">
// 角色類似 Spring Boot 的 GameScoreApplication.main()
import { createApp } from 'vue';
import App from './App.vue';
import router from './router';
import vuetify from './plugins/vuetify';
import './style.css';

createApp(App).use(router).use(vuetify).mount('#app');
