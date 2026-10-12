<template>
  <div class="login-wrap">
    <div class="login-box card">
      <h1>⌨️ 打字练习场</h1>
      <p class="sub">练习打字，顺便学会 Java / Python，拿下六级考研词汇</p>

      <div v-if="error" class="login-error">{{ error }}</div>

      <template v-if="mode === 'login'">
        <div class="field">
          <label>用户名</label>
          <input v-model="form.username" placeholder="请输入用户名" @keyup.enter="submit" />
        </div>
        <div class="field">
          <label>密码</label>
          <input v-model="form.password" type="password" placeholder="请输入密码" @keyup.enter="submit" />
        </div>
        <button class="btn-primary" :disabled="loading" @click="submit">
          {{ loading ? '登录中…' : '登 录' }}
        </button>
        <div class="login-switch">
          还没有账号？<a href="javascript:void(0)" @click="mode = 'register'">立即注册</a>
        </div>
      </template>

      <template v-else>
        <div class="field">
          <label>用户名（3-32 个字符）</label>
          <input v-model="form.username" placeholder="请输入用户名" />
        </div>
        <div class="field">
          <label>昵称（选填）</label>
          <input v-model="form.nickname" placeholder="怎么称呼你？" />
        </div>
        <div class="field">
          <label>密码（6-32 个字符）</label>
          <input v-model="form.password" type="password" placeholder="请设置密码" @keyup.enter="submit" />
        </div>
        <button class="btn-primary" :disabled="loading" @click="submit">
          {{ loading ? '注册中…' : '注 册' }}
        </button>
        <div class="login-switch">
          已有账号？<a href="javascript:void(0)" @click="mode = 'login'">去登录</a>
        </div>
      </template>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()

const mode = ref('login')
const loading = ref(false)
const error = ref('')
const form = reactive({ username: '', password: '', nickname: '' })

async function submit() {
  error.value = ''
  if (!form.username.trim() || !form.password) {
    error.value = '请输入用户名和密码'
    return
  }
  loading.value = true
  try {
    if (mode.value === 'login') {
      await userStore.login(form.username.trim(), form.password)
      router.push('/')
    } else {
      await userStore.register(form.username.trim(), form.password, form.nickname.trim())
      // 注册成功自动登录
      await userStore.login(form.username.trim(), form.password)
      router.push('/')
    }
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}
</script>
