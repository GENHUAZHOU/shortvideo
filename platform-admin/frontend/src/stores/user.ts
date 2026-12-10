import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { authApi } from '@/api/auth'
import { tokenStorage } from '@/api/request'
import type { LoginParams, LoginResult, RegisterParams, UserInfo } from '@/types'

/** 用户会话状态：令牌、用户信息与角色判定。 */
export const useUserStore = defineStore('user', () => {
  const token = ref<string>(tokenStorage.get())
  const userInfo = ref<UserInfo | null>(authApi.currentUser())
  const roles = computed<string[]>(() => userInfo.value?.roles || [])

  function setSession(result: LoginResult) {
    token.value = result.accessToken
    userInfo.value = result.userInfo
  }

  async function adminLogin(params: LoginParams) {
    const result = await authApi.adminLogin(params)
    setSession(result)
    return result
  }

  async function userLogin(params: LoginParams) {
    const result = await authApi.userLogin(params)
    setSession(result)
    return result
  }

  async function register(params: RegisterParams) {
    const result = await authApi.register(params)
    setSession(result)
    return result
  }

  async function logout() {
    try {
      await authApi.logout()
    } finally {
      token.value = ''
      userInfo.value = null
      tokenStorage.clear()
    }
  }

  function hasRole(role: string) {
    return roles.value.includes('ADMIN') || roles.value.includes(role)
  }

  function isAdmin() {
    return roles.value.includes('ADMIN')
  }

  function isUser() {
    return roles.value.includes('USER')
  }

  return { token, userInfo, roles, setSession, adminLogin, userLogin, register, logout, hasRole, isAdmin, isUser }
})
