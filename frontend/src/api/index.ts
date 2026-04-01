import http from './http';

export const api = {
  register: (data: { username: string; email?: string; password: string }) => http.post('/auth/register', data),
  login: (data: { username: string; password: string }) => http.post('/auth/login', data),
  uploadImages: (form: FormData) => http.post('/assets/upload', form),
  startRecognition: (payload: { category: 'HERO' | 'TACTIC'; screenshotIds: number[] }) =>
    http.post('/recognition/tasks', payload),
  listHeroes: (params: { keyword?: string; faction?: string } = {}) => http.get('/roster/heroes', { params }),
  listTactics: (params: { keyword?: string; tacticType?: string } = {}) => http.get('/roster/tactics', { params }),
  upsertHeroes: (items: any[]) => http.put('/roster/heroes', { items }),
  upsertTactics: (items: any[]) => http.put('/roster/tactics', { items }),
  listScripts: () => http.get('/scripts'),
  createRecommendation: (payload: { scriptCode: string; scenarioType: 'OPENING' | 'PVP'; enemyHints?: Record<string, any> }) =>
    http.post('/recommendations', payload),
  listHistory: (params: Record<string, any>) => http.get('/history/recommendations', { params }),
};
