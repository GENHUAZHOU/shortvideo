/** 按角色返回所属端首页：管理员优先管理端，创作者进创作端，其余进短视频首页。 */
export function homePath(roles: string[] = []): string {
  if (roles.includes('ADMIN')) return '/admin/dashboard'
  if (roles.includes('CREATOR')) return '/creator/overview'
  return '/user/home'
}
