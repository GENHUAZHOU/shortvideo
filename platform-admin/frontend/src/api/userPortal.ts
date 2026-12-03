import { http } from './request'
import type {
  PasswordChangeParams,
  ProfileUpdateParams,
  UserProfile,
  UserVideoItem
} from '@/types'

/** 普通用户个人中心接口。 */
export const userPortalApi = {
  profile() {
    return http.get<UserProfile>('/user/profile')
  },
  updateProfile(data: ProfileUpdateParams) {
    return http.put<void>('/user/profile', data)
  },
  changePassword(data: PasswordChangeParams) {
    return http.put<void>('/user/password', data)
  },
  closeAccount() {
    return http.delete<void>('/user/account')
  },
  history(limit = 30, offset = 0) {
    return http.get<UserVideoItem[]>('/user/history', { limit, offset })
  },
  recordHistory(videoId: number) {
    return http.post<void>(`/user/history/${videoId}`)
  },
  clearHistory() {
    return http.delete<void>('/user/history')
  },
  likedVideos(limit = 30, offset = 0) {
    return http.get<UserVideoItem[]>('/user/likes', { limit, offset })
  },
  unfollow(userId: number) {
    return http.delete<void>(`/user/following/${userId}`)
  }
}
