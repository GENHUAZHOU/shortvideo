/** 统一响应包装（对应后端 Result）。 */
export interface ApiResult<T = unknown> {
  code: number
  message: string
  data: T
  timestamp: number
}

/** 分页响应（对应后端 PageResult）。 */
export interface PageResult<T> {
  records: T[]
  total: number
  size: number
  current: number
  pages: number
}

/** 信息流分页响应（对应后端 FeedPage）。 */
export interface FeedPage<T> {
  list: T[]
  page: number
  hasMore: boolean
}

export interface UserInfo {
  userId: number
  username: string
  nickname?: string
  avatar?: string
  roles: string[]
  permissions?: string[]
}

export interface LoginParams {
  username: string
  password: string
}

export interface RegisterParams {
  username: string
  password: string
  nickname?: string
}

export interface LoginResult {
  accessToken: string
  refreshToken: string
  tokenType: string
  expiresIn: number
  userInfo: UserInfo
}

export interface FollowItem {
  id: number
  nickname?: string
  avatar?: string
  followedAt?: string
}

export interface UserProfile {
  id: number
  username: string
  nickname?: string
  avatar?: string
  phone?: string
  email?: string
  createdAt: string
  followingCount: number
  followerCount: number
  likeCount: number
  historyCount: number
  favoriteCount: number
  recentFollowing: FollowItem[]
}

export interface ProfileUpdateParams {
  nickname?: string
  avatar?: string
  phone?: string
  email?: string
}

export interface PasswordChangeParams {
  oldPassword: string
  newPassword: string
}

export interface UserVideoItem {
  id: number
  title: string
  description?: string
  coverUrl?: string
  playUrl?: string
  creatorId?: number
  creatorName?: string
  viewCount: number
  likeCount: number
  commentCount: number
  actionAt: string
}

export interface UserVO {
  id: number
  username: string
  nickname?: string
  avatar?: string
  phone?: string
  email?: string
  roles: string[]
  status: number
  createdAt: string
}

export interface Video {
  id: number
  creatorId: number
  creatorName?: string
  creatorAvatar?: string
  title: string
  description?: string
  categoryId?: number
  coverUrl?: string
  objectName?: string
  playUrl?: string
  duration: number
  width?: number
  height?: number
  size: number
  status: number
  transcodeProgress: number
  viewCount: number
  likeCount: number
  favoriteCount: number
  commentCount: number
  shareCount: number
  createdAt: string
}

export const VIDEO_STATUS: Record<number, { label: string; type: string }> = {
  0: { label: '草稿', type: 'info' },
  1: { label: '转码中', type: 'warning' },
  2: { label: '待审核', type: 'primary' },
  3: { label: '已发布', type: 'success' },
  4: { label: '审核驳回', type: 'danger' },
  5: { label: '已下架', type: 'info' }
}

export interface Category {
  id: number
  name: string
  parentId: number
  icon?: string
  sort: number
  status: number
  children?: Category[]
}

export interface CommentVO {
  id: number
  videoId: number
  userId: number
  parentId?: number
  content: string
  likeCount: number
  status: number
  createdAt: string
  nickname?: string
  avatar?: string
  videoTitle?: string
}

export interface AuditRecord {
  id: number
  targetType: string
  targetId: number
  auditorId?: number
  status: number
  reason?: string
  createdAt: string
  auditorName?: string
}

export interface PendingVideo {
  id: number
  title: string
  description?: string
  coverUrl?: string
  playUrl?: string
  creatorName?: string
  categoryName?: string
  createdAt: string
}

export interface Notification {
  id: number
  userId: number
  type: string
  title: string
  content?: string
  isRead: number
  relatedId?: number
  createdAt: string
}

export interface SystemConfig {
  id: number
  configKey: string
  configValue?: string
  remark?: string
  updatedAt: string
}

export interface OverviewStats {
  user_count?: number
  video_count?: number
  published_count?: number
  pending_count?: number
  total_views?: number
  today_users?: number
  today_videos?: number
  total_likes?: number
  total_favorites?: number
  total_comments?: number
  follower_count?: number
}

export interface TrendPoint {
  date: string
  count: number
}
