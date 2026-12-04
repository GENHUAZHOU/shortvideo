import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import AdminLayout from '@/layout/AdminLayout.vue'
import CreatorLayout from '@/layout/CreatorLayout.vue'
import UserLayout from '@/layout/UserLayout.vue'
import LoginView from '@/views/login/index.vue'
import { tokenStorage } from '@/api/request'
import { authApi } from '@/api/auth'
import { homePath } from '@/utils/role'

declare module 'vue-router' {
  interface RouteMeta {
    title?: string
    roles?: string[]
    public?: boolean
    icon?: string
  }
}

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'login',
    component: LoginView,
    meta: { title: '登录', public: true }
  },
  {
    path: '/',
    redirect: '/user/home',
  },
  {
    path: '/admin',
    component: AdminLayout,
    redirect: '/admin/dashboard',
    meta: { title: '平台管理', roles: ['ADMIN'] },
    children: [
      {
        path: 'dashboard',
        name: 'admin-dashboard',
        component: () => import('@/views/admin/dashboard.vue'),
        meta: { title: '数据看板', roles: ['ADMIN'] }
      },
      {
        path: 'users',
        name: 'admin-users',
        component: () => import('@/views/admin/user.vue'),
        meta: { title: '用户管理', roles: ['ADMIN'] }
      },
      {
        path: 'videos',
        name: 'admin-videos',
        component: () => import('@/views/admin/video.vue'),
        meta: { title: '视频管理', roles: ['ADMIN'] }
      },
      {
        path: 'audits',
        name: 'admin-audits',
        component: () => import('@/views/admin/audit.vue'),
        meta: { title: '内容审核', roles: ['ADMIN'] }
      },
      {
        path: 'categories',
        name: 'admin-categories',
        component: () => import('@/views/admin/category.vue'),
        meta: { title: '分类标签', roles: ['ADMIN'] }
      },
      {
        path: 'system',
        name: 'admin-system',
        component: () => import('@/views/admin/system.vue'),
        meta: { title: '系统配置', roles: ['ADMIN'] }
      }
    ]
  },
  {
    path: '/creator',
    component: CreatorLayout,
    redirect: '/creator/overview',
    meta: { title: '创作者中心', roles: ['CREATOR', 'ADMIN'] },
    children: [
      {
        path: 'overview',
        name: 'creator-overview',
        component: () => import('@/views/creator/overview.vue'),
        meta: { title: '创作概览', roles: ['CREATOR', 'ADMIN'] }
      },
      {
        path: 'publish',
        name: 'creator-publish',
        component: () => import('@/views/creator/publish.vue'),
        meta: { title: '发布视频', roles: ['CREATOR', 'ADMIN'] }
      },
      {
        path: 'my-videos',
        name: 'creator-videos',
        component: () => import('@/views/creator/my-videos.vue'),
        meta: { title: '我的视频', roles: ['CREATOR', 'ADMIN'] }
      },
      {
        path: 'analytics',
        name: 'creator-analytics',
        component: () => import('@/views/creator/analytics.vue'),
        meta: { title: '数据分析', roles: ['CREATOR', 'ADMIN'] }
      },
      {
        path: 'comments',
        name: 'creator-comments',
        component: () => import('@/views/creator/comments.vue'),
        meta: { title: '评论管理', roles: ['CREATOR', 'ADMIN'] }
      }
    ]
  },
  {
    path: '/user',
    component: UserLayout,
    redirect: '/user/home',
    meta: { title: '短视频', public: true },
    children: [
      {
        path: 'home',
        name: 'user-home',
        component: () => import('@/views/user/home.vue'),
        meta: { title: '推荐', public: true }
      },
      {
        path: 'profile',
        name: 'user-profile',
        component: () => import('@/views/user/profile.vue'),
        meta: { title: '个人中心', roles: ['USER', 'CREATOR'] }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'not-found',
    redirect: '/'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

/** 路由守卫：未登录跳登录；角色不匹配时回到自己的首页。 */
router.beforeEach((to) => {
  document.title = `${to.meta.title ? to.meta.title + ' - ' : ''}短视频`

  const loggedIn = Boolean(tokenStorage.get())
  const owned = authApi.currentUser()?.roles || []
  
  if (to.path.startsWith('/user/home')) {
    if (loggedIn && !owned.includes('USER')) {
      //已登录但是不是普通用户清空当前登录用户信息
      authApi.logout()
    }
    return true
  }

  if (to.path.startsWith('/admin/dashboard')) {
    if (loggedIn && !owned.includes('ADMIN')) {
      //已登录但是不是管理员清空当前登录用户信息
      authApi.logout()
    }
    return true
  }

  if (to.path.startsWith('/creator/overview')) {
    if (loggedIn && !owned.includes('CREATOR')) {
      //已登录但是不是创作者清空当前登录用户信息
      authApi.logout()
    }
    return true
  }

  if (!loggedIn && !to.meta.public) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }

  if (loggedIn && to.path === '/login') {
    //已登录但是进入登录页面清空当前登录用户
    authApi.logout()
    return homePath(owned)
  }
  if (loggedIn && (owned.includes('ADMIN') || owned.includes('CREATOR'))) {
    return homePath(owned)
  }
  const allow = to.meta.roles
  if (allow && allow.length > 0) {
    const ok = owned.includes('ADMIN') || allow.some((role) => owned.includes(role))
    if (!ok) {
      return homePath(owned)
    }
  }
  return true
})

export default router
