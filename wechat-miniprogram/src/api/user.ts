import { http } from './request'
import type { CreatorStats, PageResult, UserProfile, VideoItem } from '../types/api'

/** 当前登录用户资料 */
export function getMyProfile() {
  return http.get<UserProfile>('/api/user/profile')
}

/** 指定用户资料 */
export function getUserProfile(userId: string) {
  return http.get<UserProfile>(`/api/user/${userId}`)
}

export interface ProfileUpdate {
  nickname?: string
  avatar?: string
  signature?: string
  gender?: number
}

export function updateProfile(payload: ProfileUpdate) {
  return http.put<UserProfile>('/api/user/profile', payload as unknown as Record<string, unknown>)
}

/** 用户作品列表 */
export function getUserWorks(userId: string, cursor = '') {
  return http.get<PageResult<VideoItem>>(`/api/user/${userId}/works`, { cursor })
}

/** 用户喜欢的视频 */
export function getUserLikedVideos(userId: string, cursor = '') {
  return http.get<PageResult<VideoItem>>(`/api/user/${userId}/liked`, { cursor })
}

/** 粉丝 / 关注列表 */
export function getFollowList(userId: string, type: 'followers' | 'followings', cursor = '') {
  return http.get<PageResult<UserProfile>>(`/api/user/${userId}/${type}`, { cursor })
}

/** 关注 / 取关 */
export function followUser(userId: string, follow: boolean) {
  return http.post<null>(`/api/user/${userId}/follow`, { follow })
}

/** 创作者中心统计数据 */
export function getCreatorStats() {
  return http.get<CreatorStats>('/api/creator/stats')
}

/** 创作者作品管理列表 */
export function getCreatorWorks(cursor = '') {
  return http.get<PageResult<VideoItem>>('/api/creator/works', { cursor })
}
