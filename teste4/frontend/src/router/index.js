import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'
import OperadoraDetailView from '../views/OperadoraDetailView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'home', component: HomeView },
    { path: '/operadoras/:cnpj', name: 'operadora-detail', component: OperadoraDetailView },
  ],
})

export default router
