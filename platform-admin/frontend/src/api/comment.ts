import { http } from './request'
import type { CommentVO } from '@/types'

export const commentApi = {
  list(videoId: number, limit = 20, offset = 0) {
    return http.get<CommentVO[]>('/comments', { videoId, limit, offset })
  },
  // 后端参数通过 query 接收
  add(videoId: number, content: string, parentId?: number) {
    const query = `/comments?videoId=${videoId}&content=${encodeURIComponent(content)}` +
      (parentId ? `&parentId=${parentId}` : '')
    return http.post<number>(query)
  },
  adminSearch(keyword?: string, status?: number, limit = 20, offset = 0) {
    return http.get<CommentVO[]>('/admin/comments', { keyword, status, limit, offset })
  },
  hide(id: number) {
    return http.put<void>(`/admin/comments/${id}/hide`)
  },
  remove(id: number) {
    return http.delete<void>(`/admin/comments/${id}`)
  }
}
