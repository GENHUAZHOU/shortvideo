import axios, {
  type AxiosInstance,
  type AxiosRequestConfig,
  type AxiosResponse,
  type InternalAxiosRequestConfig
} from 'axios'
import { ElMessage } from 'element-plus'
import type { ApiResult } from '@/types'

const TOKEN_KEY = 'access_token'
const REFRESH_TOKEN_KEY = 'refresh_token'

export const tokenStorage = {
  get: () => localStorage.getItem(TOKEN_KEY) || '',
  set: (token: string, refreshToken?: string) => {
    localStorage.setItem(TOKEN_KEY, token)
    if (refreshToken) localStorage.setItem(REFRESH_TOKEN_KEY, refreshToken)
  },
  clear: () => {
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(REFRESH_TOKEN_KEY)
    localStorage.removeItem('user_info')
  }
}

const service: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 30000
})

service.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const token = tokenStorage.get()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

service.interceptors.response.use(
  (response: AxiosResponse) => {
    const payload = response.data as ApiResult
    // 文件下载等二进制响应直接放行
    if (payload instanceof Blob || response.config.responseType === 'blob') {
      return response
    }
    if (payload && typeof payload === 'object' && 'code' in payload) {
      if (payload.code === 0) {
        return response
      }
      // 未登录或令牌失效：清理本地凭证并跳转登录
      if (payload.code === 2001 || payload.code === 2004) {
        tokenStorage.clear()
        if (!location.pathname.startsWith('/login')) {
          location.assign('/login')
        }
      }
      ElMessage.error(payload.message || '请求失败')
      return Promise.reject(new Error(payload.message || `业务错误 ${payload.code}`))
    }
    return response
  },
  (error) => {
    const status = error.response?.status
    if (status === 401) {
      tokenStorage.clear()
      if (!location.pathname.startsWith('/login')) location.assign('/login')
    } else if (status === 403) {
      ElMessage.error('没有操作权限')
    } else if (status >= 500) {
      ElMessage.error('服务暂时不可用，请稍后再试')
    } else if (!error.response) {
      ElMessage.error('网络连接失败')
    }
    return Promise.reject(error)
  }
)

/** 通用请求函数，返回后端 data 字段。 */
export async function request<T>(config: AxiosRequestConfig): Promise<T> {
  const response = await service.request<ApiResult<T>>(config)
  return response.data.data
}

export const http = {
  get<T>(url: string, params?: Record<string, unknown>) {
    return request<T>({ url, method: 'GET', params })
  },
  post<T>(url: string, data?: unknown) {
    return request<T>({ url, method: 'POST', data })
  },
  put<T>(url: string, data?: unknown) {
    return request<T>({ url, method: 'PUT', data })
  },
  delete<T>(url: string) {
    return request<T>({ url, method: 'DELETE' })
  }
}

export default service
