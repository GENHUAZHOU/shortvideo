import { http } from './request'
import type { PageResult, UserVO } from '@/types'

export interface UserQuery {
  current?: number
  size?: number
  keyword?: string
  status?: number
}

export const userApi = {
  page(params: UserQuery) {
    return http.get<PageResult<UserVO>>('/admin/users', params as Record<string, unknown>)
  },

  detail(id: number) {
    return http.get<UserVO>(`/admin/users/${id}`)
  },

  create(data: Partial<UserVO> & { role?: string; password?: string }) {
    return http.post<number>('/admin/users', data)
  },

  update(id: number, data: Partial<UserVO> & { role?: string }) {
    return http.put<void>(`/admin/users/${id}`, data)
  },

  // 后端状态通过 query 参数接收
  updateStatus(id: number, status: number) {
    return http.put<void>(`/admin/users/${id}/status?status=${status}`)
  },

  resetPassword(id: number, password: string) {
    return http.put<void>(`/admin/users/${id}/password?password=${encodeURIComponent(password)}`)
  },

  remove(id: number) {
    return http.delete<void>(`/admin/users/${id}`)
  }
}
