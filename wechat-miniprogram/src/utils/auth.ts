import Taro from '@tarojs/taro'
import { PROFILE_KEY, TAB_BAR_PAGES, TOKEN_KEY } from './constants'
import type { UserProfile } from '../types/api'

/** 读取 token（小程序 Storage 同步 API） */
export function getToken(): string | null {
  try {
    return Taro.getStorageSync(TOKEN_KEY) || null
  } catch (error) {
    console.warn('[auth] 读取 token 失败', error)
    return null
  }
}

export function setToken(token: string): void {
  try {
    Taro.setStorageSync(TOKEN_KEY, token)
  } catch (error) {
    console.warn('[auth] 保存 token 失败', error)
  }
}

export function removeToken(): void {
  try {
    Taro.removeStorageSync(TOKEN_KEY)
    Taro.removeStorageSync(PROFILE_KEY)
  } catch (error) {
    console.warn('[auth] 清理 token 失败', error)
  }
}

export function getCachedProfile(): UserProfile | null {
  try {
    return Taro.getStorageSync(PROFILE_KEY) || null
  } catch (error) {
    return null
  }
}

export function setCachedProfile(profile: UserProfile): void {
  try {
    Taro.setStorageSync(PROFILE_KEY, profile)
  } catch (error) {
    console.warn('[auth] 保存用户资料失败', error)
  }
}

/** 是否已登录 */
export function isLoggedIn(): boolean {
  return Boolean(getToken())
}

/** 安全跳转：tabBar 页面用 switchTab，其余用 navigateTo */
export function navigateTo(url: string): void {
  const path = url.split('?')[0]
  if (TAB_BAR_PAGES.includes(path)) {
    Taro.switchTab({ url: path }).catch(() => undefined)
  } else {
    Taro.navigateTo({ url }).catch(() => {
      Taro.redirectTo({ url }).catch(() => undefined)
    })
  }
}

/** 需要登录才能继续时跳转登录页，并携带回跳地址 */
export function requireLogin(redirectUrl?: string): boolean {
  if (isLoggedIn()) return true
  const query = redirectUrl ? `?redirect=${encodeURIComponent(redirectUrl)}` : ''
  Taro.navigateTo({ url: `/pages/login/index${query}` }).catch(() => undefined)
  return false
}
