import { http } from './request'
import type { AuditRecord, PendingVideo } from '@/types'

export const auditApi = {
  pending(limit = 20, offset = 0) {
    return http.get<PendingVideo[]>('/admin/audits/pending', { limit, offset })
  },
  pendingCount() {
    return http.get<number>('/admin/audits/pending-count')
  },
  review(videoId: number, passed: boolean, reason?: string) {
    return http.put<void>(`/admin/audits/${videoId}/review?passed=${passed}&reason=${encodeURIComponent(reason || '')}`)
  },
  history(limit = 20, offset = 0) {
    return http.get<AuditRecord[]>('/admin/audits/history', { limit, offset })
  }
}
