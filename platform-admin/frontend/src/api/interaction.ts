import { http } from './request'

/** 当前用户对视频的互动状态（后端以 0/1 返回）。 */
export interface InteractionStatus {
  liked: number
  favorited: number
  followed: number
}

/** 关注/粉丝列表项。 */
export interface FollowUser {
  id: number
  nickname?: string
  avatar?: string
}

export const interactionApi = {
  like(videoId: number) {
    return http.put<boolean>(`/interactions/like/${videoId}`)
  },
  favorite(videoId: number) {
    return http.put<boolean>(`/interactions/favorite/${videoId}`)
  },
  follow(userId: number) {
    return http.put<boolean>(`/interactions/follow/${userId}`)
  },
  status(videoId: number) {
    return http.get<InteractionStatus>(`/interactions/status/${videoId}`)
  },
  following() {
    return http.get<FollowUser[]>('/interactions/following')
  }
}
