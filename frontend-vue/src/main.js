import { createApp } from 'vue';
import App from './App.vue';
import router from './router';
import './assets/css/main.css';
import { fetchMe } from './lib/auth';

const app = createApp(App);
app.use(router);
fetchMe();
app.mount('#app');
