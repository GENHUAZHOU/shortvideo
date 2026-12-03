<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import UserAuthDialog from '@/components/UserAuthDialog.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const authVisible = ref(false)

const keyword = ref(typeof route.query.keyword === 'string' ? route.query.keyword : '')
const activeTab = ref(typeof route.query.tab === 'string' ? route.query.tab : 'recommend')

watch(() => route.query.keyword, (value) => {
  keyword.value = typeof value === 'string' ? value : ''
})
watch(() => route.query.tab, (value) => {
  activeTab.value = typeof value === 'string' ? value : 'recommend'
})

function updateQuery(patch: Record<string, string>) {
  const query: Record<string, string> = {}
  Object.entries(route.query).forEach(([key, value]) => {
    if (typeof value === 'string') query[key] = value
  })
  Object.entries(patch).forEach(([key, value]) => {
    if (value) query[key] = value
    else delete query[key]
  })
  router.push({ path: '/user/home', query })
}

function setTab(tab: string) {
  updateQuery({ tab: tab === 'recommend' ? '' : tab })
}

function search() {
  updateQuery({ keyword: keyword.value.trim() })
}

function openAuth() {
  authVisible.value = true
}

onMounted(() => window.addEventListener('user-auth-required', openAuth))
onBeforeUnmount(() => window.removeEventListener('user-auth-required', openAuth))

function handleCommand(command: string) {
  if (command === 'logout') {
    userStore.logout().finally(() => router.push('/user/home'))
  } else if (command === 'admin') {
    router.push('/admin/dashboard')
  } else if (command === 'creator') {
    router.push('/creator/overview')
  } else if (command === 'profile') {
    router.push('/user/profile')
  }
}
</script>

<template>
  <el-container class="user-layout">
    <el-header class="user-header">
      <div class="user-brand" @click="router.push('/user/home')">
        <span class="brand-mark">SV</span>
        <span class="brand-text">短视频</span>
      </div>
      <nav class="user-tabs">
        <button type="button" :class="{ active: activeTab === 'recommend' }" @click="setTab('recommend')">
          推荐
        </button>
        <button type="button" :class="{ active: activeTab === 'following' }" @click="setTab('following')">
          关注
        </button>
      </nav>
      <div class="user-search">
        <el-input
          v-model="keyword"
          placeholder="搜索视频标题或描述"
          clearable
          @keyup.enter="search"
          @clear="search"
        >
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
      </div>
      <div class="user-actions">
        <el-button v-if="!userStore.token" type="primary" size="small" @click="authVisible = true">
          登录 / 注册
        </el-button>
        <template v-else>
          <el-button text @click="handleCommand('profile')">个人中心</el-button>
          <el-button v-if="userStore.isAdmin()" text @click="handleCommand('admin')">管理端</el-button>
          <el-button v-if="userStore.hasRole('CREATOR')" text @click="handleCommand('creator')">
            创作者中心
          </el-button>
          <el-dropdown popper-class="user-dropdown" @command="handleCommand">
            <span class="user-trigger">
              <el-avatar :size="30" :src="userStore.userInfo?.avatar">
                {{ (userStore.userInfo?.nickname || userStore.userInfo?.username || 'U').slice(0, 1) }}
              </el-avatar>
              <span class="user-name">
                {{ userStore.userInfo?.nickname || userStore.userInfo?.username || '普通用户' }}
              </span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item v-if="userStore.isAdmin()" command="admin">前往管理端</el-dropdown-item>
                <el-dropdown-item v-if="userStore.hasRole('CREATOR')" command="creator">
                  前往创作者中心
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
      </div>
    </el-header>
    <el-main class="user-main">
      <router-view />
    </el-main>
    <UserAuthDialog v-model:visible="authVisible" />
  </el-container>
</template>

<style scoped>
.user-layout {
  height: 100vh;
  background: #0b0b0f;
}
.user-header {
  display: flex;
  align-items: center;
  gap: 24px;
  height: 60px;
  padding: 0 24px;
  background: #14141b;
  border-bottom: 1px solid #262630;
}
.user-brand {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #fff;
  font-size: 18px;
  font-weight: 700;
  white-space: nowrap;
  cursor: pointer;
}
.brand-mark {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border-radius: 9px;
  background: linear-gradient(135deg, #fe2c55, #ff7a45);
  font-size: 13px;
}
.user-tabs {
  display: flex;
  gap: 4px;
}
.user-tabs button {
  border: 0;
  background: transparent;
  color: #a1a1ab;
  font-size: 15px;
  padding: 8px 18px;
  border-radius: 8px;
  cursor: pointer;
}
.user-tabs button:hover {
  color: #fff;
}
.user-tabs button.active {
  color: #fff;
  background: #262630;
  font-weight: 600;
}
.user-search {
  width: 260px;
  margin-left: auto;
}
.user-search :deep(.el-input__wrapper) {
  background: #202028;
  box-shadow: none;
}
.user-search :deep(.el-input__inner) {
  color: #fff;
}
.user-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}
.user-actions :deep(.el-button) {
  color: #d0d0d8;
}
.user-trigger {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #fff;
  cursor: pointer;
}
.user-name {
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-size: 13px;
}
.user-main {
  padding: 0;
  overflow: auto;
  background: #0b0b0f;
}
@media (max-width: 900px) {
  .user-header { gap: 12px; padding: 0 12px; }
  .user-search { width: 160px; }
  .user-name { display: none; }
}
</style>

<style>
.user-dropdown {
  background: #1c1c24;
  border-color: #2a2a34;
}
.user-dropdown .el-dropdown-menu__item {
  color: #e5e5eb;
}
.user-dropdown .el-dropdown-menu__item:hover {
  background: #2a2a34;
}
</style>
