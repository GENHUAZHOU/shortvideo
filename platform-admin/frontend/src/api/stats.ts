import { http } from './request'
import type { OverviewStats, TrendPoint } from '@/types'

export const statsApi = {
  adminOverview() {
    return http.get<OverviewStats>('/admin/stats/overview')
  },
  adminTrend(days = 7) {
    return http.get<TrendPoint[]>('/admin/stats/trend', { days })
  },
  topVideos(limit = 10) {
    return http.get<Array<{ id: number; title: string; view_count: number; like_count: number; creator: string }>>(
      '/admin/stats/top-videos', { limit }
    )
  },
  categoryDistribution() {
    return http.get<Array<{ name: string; value: number }>>('/admin/stats/categories')
  },
  creatorOverview() {
    return http.get<OverviewStats>('/creator/stats/overview')
  },
  creatorTrend(days = 7) {
    return http.get<TrendPoint[]>('/creator/stats/trend', { days })
  }
}
