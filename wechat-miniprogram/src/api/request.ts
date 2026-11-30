import Taro from '@tarojs/taro'
import { API_BASE_URL } from '../utils/constants'
import { getToken, removeToken } from '../utils/auth'
import type { ApiResponse } from '../types/api'

export type HttpMethod = 'GET' | 'POST' | 'PUT' | 'DELETE'

export interface RequestOptions {
  url: string
  method?: HttpMethod
  data?: Record<string, unknown> | FormData | string
  params?: Record<string, string | number | boolean | undefined>
  header?: Record<string, string>
  timeout?: number
  /** 跳过 token 注入（登录等接口使用） */
  skipAuth?: boolean
  /** 是否自动弹出错误 toast，默认 true */
  showError?: boolean
}

// 拼接 query 参数（小程序环境不使用 URLSearchParams，避免兼容问题）
function buildQuery(params?: RequestOptions['params']): string {
  if (!params) return ''
  const pairs = Object.keys(params)
    .filter((key) => params[key] !== undefined && params[key] !== null)
    .map((key) => `${encodeURIComponent(key)}=${encodeURIComponent(String(params[key]))}`)
  return pairs.length ? `?${pairs.join('&')}` : ''
}

// 请求拦截器：统一补全域名、注入 token；响应拦截器：统一处理状态码
let interceptorInstalled = false
function installInterceptor() {
  if (interceptorInstalled) return
  interceptorInstalled = true

  const interceptor = {
    request(params: Record<string, any>) {
      const rawUrl: string = params.url || ''
      if (!/^https?:\/\//i.test(rawUrl)) {
        params.url = `${API_BASE_URL}${rawUrl}`
      }
      params.header = {
        'content-type': 'application/json;charset=utf-8',
        ...(params.header || {})
      }
      // 自定义选项透传，供拦截器判断
      const skipAuth = params.skipAuth === true
      const token = getToken()
      if (token && !skipAuth) {
        params.header.Authorization = `Bearer ${token}`
      }
      delete params.skipAuth
      return params
    },
    response(response: { statusCode: number; data: unknown }) {
      const status = response.statusCode
      if (status === 401) {
        removeToken()
        Taro.showToast({ title: '登录已过期，请重新登录', icon: 'none' })
        Taro.navigateTo({ url: '/pages/login/index' }).catch(() => {
          Taro.redirectTo({ url: '/pages/login/index' }).catch(() => undefined)
        })
        return response
      }
      if (status >= 500) {
        Taro.showToast({ title: '服务异常，请稍后重试', icon: 'none' })
      }
      return response
    }
  }

  Taro.addInterceptor(interceptor as any)
}

installInterceptor()

/**
 * 统一请求方法：返回后端 payload（已解包 code/data）
 */
export function request<T = unknown>(options: RequestOptions): Promise<T> {
  const { url, params, method = 'GET', data, header, timeout, skipAuth, showError = true } = options

  return new Promise<T>((resolve, reject) => {
    Taro.request({
      url: `${url}${buildQuery(params)}`,
      method,
      data: method === 'GET' ? undefined : data,
      header,
      timeout: timeout || 15000,
      skipAuth
    } as any)
      .then((res) => {
        const body = res.data as ApiResponse<T> | T
        if (body && typeof body === 'object' && 'code' in (body as ApiResponse<T>)) {
          const envelope = body as ApiResponse<T>
          if (envelope.code === 0) {
            resolve(envelope.data)
            return
          }
          if (showError && envelope.message) {
            Taro.showToast({ title: envelope.message, icon: 'none', duration: 2000 })
          }
          reject(new Error(envelope.message || `请求失败(${envelope.code})`))
          return
        }
        resolve(body as T)
      })
      .catch((error) => {
        if (showError) {
          Taro.showToast({ title: '网络异常，请检查网络', icon: 'none' })
        }
        reject(error)
      })
  })
}

export const http = {
  get<T = unknown>(url: string, params?: RequestOptions['params'], options?: Partial<RequestOptions>) {
    return request<T>({ url, method: 'GET', params, ...options })
  },
  post<T = unknown>(url: string, data?: RequestOptions['data'], options?: Partial<RequestOptions>) {
    return request<T>({ url, method: 'POST', data, ...options })
  },
  put<T = unknown>(url: string, data?: RequestOptions['data'], options?: Partial<RequestOptions>) {
    return request<T>({ url, method: 'PUT', data, ...options })
  },
  delete<T = unknown>(url: string, params?: RequestOptions['params'], options?: Partial<RequestOptions>) {
    return request<T>({ url, method: 'DELETE', params, ...options })
  }
}

export default request
