import { http } from './request'
import type { CommentItem, PageResult } from '../types/api'

/** 评论列表（一级评论 + 部分回复） */
export function getComments(videoId: string, cursor = '', limit = 20) {
  return http.get<PageResult<CommentItem>>(`/api/videos/${videoId}/comments`, { cursor, limit })
}

/** 发表评论 / 回复 */
export function postComment(videoId: string, content: string, replyTo?: string) {
  return http.post<CommentItem>(`/api/videos/${videoId}/comments`, { content, replyTo })
}

/** 删除自己的评论 */
export function deleteComment(commentId: string) {
  return http.delete<null>(`/api/comments/${commentId}`)
}

/** 评论点赞 */
export function likeComment(commentId: string, like: boolean) {
  return http.post<null>(`/api/comments/${commentId}/like`, { like })
}
