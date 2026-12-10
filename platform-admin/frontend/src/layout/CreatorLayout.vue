<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { notificationApi } from '@/api/notification'
import { ref } from 'vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const unread = ref(0)

const menus = [
  { path: '/creator/overview', title: '创作概览' },
  { path: '/creator/publish', title: '发布视频' },
  { path: '/creator/my-videos', title: '我的视频' },
  { path: '/creator/analytics', title: '数据分析' },
  { path: '/creator/comments', title: '评论管理' }
]

const activeMenu = computed(() => route.path)

onMounted(async () => {
  try {
    unread.value = await notificationApi.unreadCount()
  } catch {
    // 忽略通知数量获取失败
  }
})

function handleCommand(command: string) {
  if (command === 'logout') {
    userStore.logout().finally(() => router.push('/login'))
  } else if (command === 'admin') {
    router.push('/admin/dashboard')
  } else if (command === 'notifications') {
    router.push('/creator/overview')
  } else if (command === 'user') {
    router.push('/user/home') 
  }
}
</script>

<template>
  <el-container class="creator-layout">
    <el-header class="creator-header">
      <div class="creator-brand" @click="router.push('/creator/overview')">
        短视频 · 创作者中心
      </div>
      <el-menu
        :default-active="activeMenu"
        mode="horizontal"
        router
        class="creator-menu"
      >
        <el-menu-item v-for="menu in menus" :key="menu.path" :index="menu.path">
          {{ menu.title }}
        </el-menu-item>
      </el-menu>
      <div class="creator-actions">
        <el-badge :value="unread" :hidden="unread === 0">
          <el-button text @click="handleCommand('notifications')">消息</el-button>
        </el-badge>
        <el-dropdown @command="handleCommand">
          <span class="user-trigger">
            {{ userStore.userInfo?.nickname || userStore.userInfo?.username || '创作者' }}
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item v-if="userStore.isAdmin()" command="admin">前往平台管理端</el-dropdown-item>
              <el-dropdown-item v-if="userStore.isUser()" command="user">前往用户主页</el-dropdown-item>
              <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>
    <el-main class="creator-main">
      <router-view />
    </el-main>
  </el-container>
</template>

<style scoped>
.creator-layout { height: 100vh; }
.creator-header {
  display: flex;
  align-items: center;
  gap: 24px;
  background: #fff;
  border-bottom: 1px solid var(--sv-border);
  height: 60px;
  padding: 0 20px;
}
.creator-brand {
  font-weight: 700;
  font-size: 17px;
  white-space: nowrap;
  cursor: pointer;
}
.creator-menu {
  flex: 1;
  border-bottom: none;
}
.creator-actions { display: flex; align-items: center; gap: 12px; }
.user-trigger { cursor: pointer; }
.creator-main { background: var(--sv-bg); overflow: auto; }
</style>
