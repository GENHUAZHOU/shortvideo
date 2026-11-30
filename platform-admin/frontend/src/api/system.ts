import { http } from './request'
import type { SystemConfig } from '@/types'

export const systemApi = {
  list() {
    return http.get<SystemConfig[]>('/admin/configs')
  },
  // 后端参数通过 query 接收
  save(key: string, value: string, remark?: string) {
    const query = `/admin/configs?key=${encodeURIComponent(key)}` +
      `&value=${encodeURIComponent(value)}&remark=${encodeURIComponent(remark || '')}`
    return http.put<void>(query)
  },
  remove(key: string) {
    return http.delete<void>(`/admin/configs/${encodeURIComponent(key)}`)
  }
}
