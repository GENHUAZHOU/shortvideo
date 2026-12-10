<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useAppStore } from '@/stores/app'
import { auditApi } from '@/api/audit'
import { authApi } from '@/api/auth'
import type { UserInfo } from '@/types'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const appStore = useAppStore()
const userInfo = ref<UserInfo | null>(authApi.currentUser())
const roles = userInfo.value?.roles || []
const isCreator = roles.includes('CREATOR')
const isUser = roles.includes('USER')

const menus = [
  { path: '/admin/dashboard', title: '数据看板' },
  { path: '/admin/users', title: '用户管理' },
  { path: '/admin/videos', title: '视频管理' },
  { path: '/admin/audits', title: '内容审核' },
  { path: '/admin/categories', title: '分类标签' },
  { path: '/admin/system', title: '系统配置' }
]

const asideWidth = computed(() => (appStore.sidebarCollapsed ? '64px' : '210px'))
const activeMenu = computed(() => route.path)

onMounted(async () => {
  try {
    appStore.setPendingAudit(await auditApi.pendingCount())
  } catch {
    // 待审数量获取失败不影响主流程
  }
})

function handleCommand(command: string) {
  if (command === 'logout') {
    userStore.logout().finally(() => router.push('/login'))
  } else if (command === 'creator') {
    router.push('/creator/overview')
  } else if (command === 'user') {
    router.push('/user/home')
  }
}
</script>

<template>
  <el-container class="admin-layout">
    <el-aside :width="asideWidth" class="layout-aside">
      <div class="brand">
        <span v-if="!appStore.sidebarCollapsed">短视频 · 平台管理</span>
        <span v-else>SV</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        :collapse="appStore.sidebarCollapsed"
        :collapse-transition="false"
        router
        background-color="#001529"
        text-color="#bfcbd9"
        active-text-color="#409eff"
      >
        <el-menu-item v-for="menu in menus" :key="menu.path" :index="menu.path">
          <span>{{ menu.title }}</span>
          <span v-if="menu.path.endsWith('audits') && appStore.pendingAudit > 0" class="menu-badge">
            {{ appStore.pendingAudit }}
          </span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="layout-header">
        <div class="header-left">
          <el-button text @click="appStore.toggleSidebar()">
            {{ appStore.sidebarCollapsed ? '展开' : '收起' }}
          </el-button>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item>平台管理</el-breadcrumb-item>
            <el-breadcrumb-item>{{ String(route.meta.title || '') }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-trigger">
              {{ userStore.userInfo?.nickname || userStore.userInfo?.username || '管理员' }}
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item v-if="isCreator" command="creator">切换创作者中心</el-dropdown-item>
                <el-dropdown-item v-if="isUser" command="user">切换用户主页</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.admin-layout { height: 100vh; }
.layout-aside {
  background: #001529;
  transition: width 0.2s;
  overflow: hidden;
}
.brand {
  height: 60px;
  line-height: 60px;
  text-align: center;
  color: #fff;
  font-weight: 700;
  font-size: 16px;
  white-space: nowrap;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}
.el-menu { border-right: none; }
.menu-badge {
  margin-left: auto;
  background: #f56c6c;
  color: #fff;
  border-radius: 10px;
  font-size: 11px;
  padding: 0 6px;
}
.layout-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  border-bottom: 1px solid var(--sv-border);
  height: 60px;
}
.header-left, .header-right { display: flex; align-items: center; gap: 12px; }
.user-trigger { cursor: pointer; color: var(--sv-text); }
.layout-main { background: var(--sv-bg); padding: 0; overflow: auto; }
</style>
