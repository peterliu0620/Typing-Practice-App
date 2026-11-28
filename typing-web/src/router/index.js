import { createRouter, createWebHashHistory } from 'vue-router'
import { api } from '../api'

const routes = [
  { path: '/login', name: 'login', component: () => import('../views/LoginView.vue'), meta: { public: true } },
  {
    path: '/',
    component: () => import('../components/AppLayout.vue'),
    children: [
      { path: '', name: 'home', component: () => import('../views/HomeView.vue') },
      { path: 'code', name: 'code', component: () => import('../views/CodePracticeView.vue') },
      { path: 'word', name: 'word', component: () => import('../views/WordPracticeView.vue') },
      { path: 'chinese', name: 'chinese', component: () => import('../views/ChinesePracticeView.vue') },
      { path: 'typing/code/:id', name: 'typing-code', component: () => import('../views/TypingView.vue') },
      { path: 'typing/symbol', name: 'typing-symbol', component: () => import('../views/TypingView.vue') },
      { path: 'typing/word', name: 'typing-word', component: () => import('../views/TypingView.vue') },
      { path: 'typing/chinese/:id', name: 'typing-chinese', component: () => import('../views/TypingView.vue') },
      { path: 'typing/char', name: 'typing-char', component: () => import('../views/TypingView.vue') },
      { path: 'typing/mistake/:id', name: 'typing-mistake', component: () => import('../views/TypingView.vue') },
      { path: 'history', name: 'history', component: () => import('../views/HistoryView.vue') },
      { path: 'mistakes', name: 'mistakes', component: () => import('../views/MistakesView.vue') },
      { path: 'rank', name: 'rank', component: () => import('../views/RankView.vue') },
      { path: 'profile', name: 'profile', component: () => import('../views/ProfileView.vue') }
    ]
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

// 全局前置守卫：未登录跳登录页
router.beforeEach((to, from, next) => {
  if (!to.meta.public && !api.getToken()) {
    next({ path: '/login' })
  } else if (to.path === '/login' && api.getToken()) {
    next({ path: '/' })
  } else {
    next()
  }
})

export default router
