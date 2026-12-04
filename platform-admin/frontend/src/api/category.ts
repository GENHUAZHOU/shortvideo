import { http } from './request'
import type { Category } from '@/types'

export const categoryApi = {
  /** 公开的一级分类列表（首页动态 Tab，无需登录）。 */
  firstLevel() {
    return http.get<Category[]>('/categories')
  },
  tree() {
    return http.get<Category[]>('/admin/categories/tree')
  },
  list() {
    return http.get<Category[]>('/admin/categories')
  },
  create(data: Partial<Category>) {
    return http.post<number>('/admin/categories', data)
  },
  update(id: number, data: Partial<Category>) {
    return http.put<void>(`/admin/categories/${id}`, data)
  },
  remove(id: number) {
    return http.delete<void>(`/admin/categories/${id}`)
  }
}
