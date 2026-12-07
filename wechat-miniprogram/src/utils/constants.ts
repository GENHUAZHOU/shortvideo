// 全局常量集中配置

export const API_BASE_URL: string = process.env.API_BASE_URL || 'http://192.168.0.104:8080'

/** token 本地缓存 key */
export const TOKEN_KEY = 'short_video_token'

/** 用户资料缓存 key */
export const PROFILE_KEY = 'short_video_profile'

/** 订阅消息模板 ID（占位，需在小程序后台申请后替换） */
export const SUBSCRIBE_TEMPLATE_IDS: string[] = [
  'SUBSCRIBE_TEMPLATE_ID_PLACEHOLDER'
]

/** 视频流分页大小 */
export const FEED_PAGE_SIZE = 10

/** 包含 tabBar 的页面路径，用于跳转判断 */
export const TAB_BAR_PAGES = [
  '/pages/index/index',
  '/pages/discover/index',
  '/pages/publish/index',
  '/pages/message/index',
  '/pages/profile/index'
]

/** 视频发布允许的最大时长（秒） */
export const MAX_VIDEO_DURATION = 300
