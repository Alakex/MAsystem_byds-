import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: JSON.parse(localStorage.getItem('userInfo') || '{}'),
    menus: JSON.parse(localStorage.getItem('menus') || '[]'),
    permissions: JSON.parse(localStorage.getItem('permissions') || '[]')
  }),
  getters: {
    isLogin: (state) => !!state.token
  },
  actions: {
    setLogin(data) {
      this.token = data.token
      this.userInfo = data.user || {}
      this.menus = data.menus || []
      this.permissions = data.permissions || []
      localStorage.setItem('token', data.token)
      localStorage.setItem('userInfo', JSON.stringify(data.user || {}))
      localStorage.setItem('menus', JSON.stringify(data.menus || []))
      localStorage.setItem('permissions', JSON.stringify(data.permissions || []))
    },
    logout() {
      this.token = ''
      this.userInfo = {}
      this.menus = []
      this.permissions = []
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      localStorage.removeItem('menus')
      localStorage.removeItem('permissions')
    }
  }
})
