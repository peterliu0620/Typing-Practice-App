import { defineStore } from 'pinia'
import { api } from '../api'

export const useUserStore = defineStore('user', {
  state: () => ({
    user: api.getUser(),
    token: api.getToken()
  }),
  getters: {
    isLoggedIn: (state) => !!state.token
  },
  actions: {
    async login(username, password) {
      const res = await api.login(username, password)
      if (!res.ok) throw new Error(res.message || '登录失败')
      api.setAuth(res.data.token, res.data.user)
      this.token = res.data.token
      this.user = res.data.user
    },
    async register(username, password, nickname) {
      const res = await api.register(username, password, nickname)
      if (!res.ok) throw new Error(res.message || '注册失败')
    },
    logout() {
      api.clearAuth()
      this.token = null
      this.user = null
      location.hash = '#/login'
    }
  }
})
