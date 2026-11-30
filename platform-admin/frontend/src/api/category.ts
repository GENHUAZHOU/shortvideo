import { http } from './request'
import type { Category } from '@/types'

export const categoryApi = {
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
