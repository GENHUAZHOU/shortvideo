import { http } from './request'
import type { Notification } from '@/types'

export const notificationApi = {
  list(limit = 20, offset = 0) {
    return http.get<Notification[]>('/notifications', { limit, offset })
  },
  unreadCount() {
    return http.get<number>('/notifications/unread-count')
  },
  markRead(id: number) {
    return http.put<void>(`/notifications/${id}/read`)
  },
  markAllRead() {
    return http.put<void>('/notifications/read-all')
  }
}
