import { authApi } from '@/api/auth'

/** 按角色解析落地页：管理员进管理端，创作者进创作中心，其余进短视频主页。 */
export function resolveHomePath(roles: string[]): string {
  if (roles.includes('ADMIN')) return '/admin/dashboard'
  if (roles.includes('CREATOR')) return '/creator/overview'
  return '/user/home'
}

/** 读取当前登录用户的落地页。 */
export function homePath(): string {
  return resolveHomePath(authApi.currentUser()?.roles || [])
}
