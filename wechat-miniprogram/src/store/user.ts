import { create } from 'zustand'
import { getMyProfile } from '../api/user'
import {
  getCachedProfile,
  removeToken,
  setCachedProfile,
  setToken as persistToken
} from '../utils/auth'
import type { UserProfile } from '../types/api'

export interface SystemInfo {
  platform: string
  statusBarHeight: number
  windowHeight: number
}

interface UserState {
  token: string | null
  profile: UserProfile | null
  systemInfo: SystemInfo
  setToken: (token: string) => void
  setProfile: (profile: UserProfile | null) => void
  patchProfile: (patch: Partial<UserProfile>) => void
  setSystemInfo: (info: Partial<SystemInfo>) => void
  fetchProfile: () => Promise<UserProfile>
  logout: () => void
}

export const useUserStore = create<UserState>((set, get) => ({
  token: null,
  profile: getCachedProfile(),
  systemInfo: { platform: 'unknown', statusBarHeight: 20, windowHeight: 0 },

  setToken: (token) => {
    persistToken(token)
    set({ token })
  },

  setProfile: (profile) => {
    if (profile) setCachedProfile(profile)
    set({ profile })
  },

  patchProfile: (patch) => {
    const current = get().profile
    if (!current) return
    const next = { ...current, ...patch }
    setCachedProfile(next)
    set({ profile: next })
  },

  setSystemInfo: (info) => set({ systemInfo: { ...get().systemInfo, ...info } }),

  fetchProfile: async () => {
    const profile = await getMyProfile()
    get().setProfile(profile)
    return profile
  },

  logout: () => {
    removeToken()
    set({ token: null, profile: null })
  }
}))
