import { useCallback, useState } from 'react'
import Taro from '@tarojs/taro'
import { loginByCode, logoutApi, wxLogin } from '../api/auth'
import { useUserStore } from '../store/user'
import { getToken, requireLogin, setToken } from '../utils/auth'
import type { UserProfile } from '../types/api'

/** 登录态与登录操作封装 */
export function useAuth() {
  const profile = useUserStore((state) => state.profile)
  const setProfile = useUserStore((state) => state.setProfile)
  const logoutStore = useUserStore((state) => state.logout)
  const [loading, setLoading] = useState(false)

  const login = useCallback(async (): Promise<UserProfile | null> => {
    if (loading) return null
    setLoading(true)
    try {
      const code = await wxLogin()
      const result = await loginByCode(code)
      setToken(result.token)
      useUserStore.getState().setToken(result.token)
      setProfile(result.user)
      Taro.showToast({ title: '登录成功', icon: 'success' })
      return result.user
    } catch (error) {
      console.error('[useAuth] 登录失败', error)
      Taro.showToast({ title: '登录失败，请重试', icon: 'none' })
      return null
    } finally {
      setLoading(false)
    }
  }, [loading, setProfile])

  const logout = useCallback(async () => {
    await logoutApi()
    logoutStore()
    Taro.showToast({ title: '已退出登录', icon: 'none' })
  }, [logoutStore])

  // 需要登录时用 requireLogin 跳转；已登录返回资料
  const ensureLogin = useCallback(
    async (redirectUrl?: string): Promise<UserProfile | null> => {
      if (!getToken() || !profile) {
        requireLogin(redirectUrl)
        return null
      }
      return profile
    },
    [profile]
  )

  return {
    isLogged: Boolean(getToken() && profile),
    profile,
    loading,
    login,
    logout,
    ensureLogin
  }
}

export default useAuth
