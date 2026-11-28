<template>
  <div class="layout">
    <aside class="sidebar">
      <div class="logo">⌨️ 打字练习场</div>
      <nav>
        <div
          v-for="item in navs"
          :key="item.path"
          class="nav-item"
          :class="{ active: isActive(item.path) }"
          @click="go(item.path)"
        >
          <span class="icon">{{ item.icon }}</span>
          <span>{{ item.label }}</span>
        </div>
      </nav>
      <div class="footer">
        <div v-if="user" style="margin-bottom:8px">
          👤 {{ user.nickname || user.username }}
        </div>
        <a href="javascript:void(0)" @click="logout" style="font-size:12px">退出登录</a>
      </div>
    </aside>
    <main class="main">
      <!-- key 绑定 fullPath：路由参数/查询变化时强制重建组件，避免复用实例导致 onMounted 不重跑 -->
      <router-view :key="route.fullPath" />
    </main>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const user = computed(() => userStore.user)

const navs = [
  { path: '/', icon: '🏠', label: '首页' },
  { path: '/code', icon: '☕', label: '编程语言练习' },
  { path: '/word', icon: '📖', label: '英文词汇练习' },
  { path: '/chinese', icon: '📜', label: '中文练习' },
  { path: '/history', icon: '📈', label: '练习历史' },
  { path: '/mistakes', icon: '📕', label: '错题本' },
  { path: '/rank', icon: '🏆', label: '排行榜' },
  { path: '/profile', icon: '🎖️', label: '打卡与成就' }
]

function isActive(path) {
  if (path === '/') return route.path === '/'
  return route.path.startsWith(path)
}

function go(path) {
  router.push(path)
}

function logout() {
  userStore.logout()
}
</script>
