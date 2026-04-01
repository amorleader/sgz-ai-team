import { createRouter, createWebHistory } from 'vue-router';
import LoginRegisterPage from '../pages/auth/LoginRegisterPage.vue';
import UploadPage from '../pages/upload/UploadPage.vue';
import RecognitionResultPage from '../pages/recognition/RecognitionResultPage.vue';
import RecommendationPage from '../pages/recommendation/RecommendationPage.vue';
import HistoryPage from '../pages/history/HistoryPage.vue';
import { useAuthStore } from '../stores/auth';

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/upload' },
    { path: '/auth', component: LoginRegisterPage },
    { path: '/upload', component: UploadPage },
    { path: '/recognition', redirect: '/assets' },
    { path: '/assets', component: RecognitionResultPage },
    { path: '/recommendation', component: RecommendationPage },
    { path: '/history', component: HistoryPage },
  ],
});

router.beforeEach((to) => {
  const auth = useAuthStore();
  if (to.path !== '/auth' && !auth.token) {
    return '/auth';
  }
  return true;
});

export default router;
