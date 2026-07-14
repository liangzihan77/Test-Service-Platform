import { defineStore } from 'pinia'
import { apiGet, apiPost } from '../api'

interface UserInfo {
  id: number
  username: string
  role: 'admin' | 'user'
}

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    user: JSON.parse(localStorage.getItem('user') || 'null') as UserInfo | null
  }),
  actions: {
    async login(username: string, password: string) {
      const data = await apiPost<{ token: string; userInfo: UserInfo }>('/login', { username, password })
      this.token = data.token
      this.user = data.userInfo
      localStorage.setItem('token', data.token)
      localStorage.setItem('user', JSON.stringify(data.userInfo))
    },
    async refresh() {
      this.user = await apiGet<UserInfo>('/user/info')
      localStorage.setItem('user', JSON.stringify(this.user))
    },
    logout() {
      apiPost('/logout').catch(() => undefined)
      this.token = ''
      this.user = null
      localStorage.removeItem('token')
      localStorage.removeItem('user')
    }
  }
})
