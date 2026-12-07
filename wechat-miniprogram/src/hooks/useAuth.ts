import { useCallback, useState } from 'react'
import Taro from '@tarojs/taro'
import { loginByUsername, logoutApi } from '../api/auth'
import { useUserStore } from '../store/user'
import { getToken, requireLogin, setToken } from '../utils/auth'
import type { UserProfile } from '../types/api'

/** 登录态与登录操作封装 */
export function useAuth() {
  const profile = useUserStore((state) => state.profile)
  const setProfile = useUserStore((state) => state.setProfile)
  const logoutStore = useUserStore((state) => state.logout)
  const [loading, setLoading] = useState(false)

  const login = useCallback(async (username: string, password: string): Promise<UserProfile | null> => {
    if (loading) return null
    setLoading(true)
    try {
      const data = await loginByUsername(username, password)
      setToken(data.accessToken)
      useUserStore.getState().setToken(data.accessToken)

      // 登录成功后拉取完整用户资料；失败则用登录返回的 userInfo 兜底
      let profile: UserProfile
      try {
        profile = await useUserStore.getState().fetchProfile()
      } catch (error) {
        console.warn('[useAuth] 拉取用户资料失败，使用登录返回信息兜底', error)
        profile = {
          id: String(data.userInfo.userId),
          nickname: data.userInfo.username,
          avatar: '',
          signature: '',
          gender: 0,
          district: '',
          followers: 0,
          followings: 0,
          likes: 0,
          works: 0,
          followed: false
        }
      }
      setProfile(profile)
      Taro.showToast({ title: '登录成功', icon: 'success' })
      return profile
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
