<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Collection, Plus, Search, Setting, User, VideoCamera } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { categoryApi } from '@/api/category'
import type { Category } from '@/types'
import UserAuthDialog from '@/components/UserAuthDialog.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const authVisible = ref(false)
const panelVisible = ref(false)

const keyword = ref(typeof route.query.keyword === 'string' ? route.query.keyword : '')
const categories = ref<Category[]>([])

watch(() => route.query.keyword, (value) => {
  keyword.value = typeof value === 'string' ? value : ''
})

/** 默认 Tab：一级分类列表的首项。 */
const defaultTabKey = computed(() =>
  categories.value.length > 0 ? `category_${categories.value[0].id}` : ''
)

/** 当前激活 Tab：优先取 URL 参数，无参数时回退到默认分类。 */
const activeTab = computed(() => {
  const value = route.query.tab
  if (typeof value === 'string' && value) return value
  return defaultTabKey.value
})

async function loadCategories() {
  try {
    categories.value = await categoryApi.firstLevel()
  } catch {
    categories.value = []
  }
  ensureDefaultTab()
}

/** 无明确 tab 参数时，把默认分类写入 URL，保证首页与导航高亮一致。 */
function ensureDefaultTab() {
  if ((typeof route.query.tab !== 'string' || !route.query.tab) && defaultTabKey.value) {
    router.replace({ path: '/user/home', query: { ...route.query, tab: defaultTabKey.value } })
  }
}

watch(() => route.query.tab, ensureDefaultTab)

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
  updateQuery({ tab })
}

function search() {
  updateQuery({ keyword: keyword.value.trim() })
}

function openAuth() {
  authVisible.value = true
}

onMounted(() => {
  loadCategories()
  window.addEventListener('user-auth-required', openAuth)
})
onBeforeUnmount(() => window.removeEventListener('user-auth-required', openAuth))

function handleCommand(command: string) {
  panelVisible.value = false
  if (command === 'logout') {
    userStore.logout().finally(() => router.push('/user/home'))
  } else if (command === 'admin') {
    router.push('/admin/dashboard')
  } else if (command === 'creator') {
    router.push('/creator/overview')
  } else if (command === 'profile') {
    router.push('/user/profile')
  } else if (command === 'following') {
    router.push({ path: '/user/profile', query: { section: 'following' } })
  } else if (command === 'favorite') {
    router.push({ path: '/user/profile', query: { section: 'liked' } })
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
        <button
          v-for="category in categories"
          :key="category.id"
          type="button"
          :class="{ active: activeTab === `category_${category.id}` }"
          @click="setTab(`category_${category.id}`)"
        >
          {{ category.name }}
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
        <el-button v-if="!userStore.token" class="auth-trigger" @click="authVisible = true">
          登录 / 注册
        </el-button>
        <el-popover
          v-else
          v-model:visible="panelVisible"
          placement="bottom-end"
          :width="310"
          trigger="click"
          popper-class="user-panel-popover"
        >
          <template #reference>
            <span class="user-trigger">
              <el-avatar :size="30" :src="userStore.userInfo?.avatar">
                {{ (userStore.userInfo?.nickname || userStore.userInfo?.username || 'U').slice(0, 1) }}
              </el-avatar>
              <span class="user-name">
                {{ userStore.userInfo?.nickname || userStore.userInfo?.username || '普通用户' }}
              </span>
            </span>
          </template>
          <div class="user-panel">
            <div class="panel-menu">
              <button type="button" class="panel-menu-item" @click="handleCommand('profile')">
                <el-icon><User /></el-icon><span>个人中心</span>
              </button>
              <button type="button" class="panel-menu-item" @click="handleCommand('following')">
                <el-icon><Plus /></el-icon><span>我的关注</span>
              </button>
              <button type="button" class="panel-menu-item" @click="handleCommand('favorite')">
                <el-icon><Collection /></el-icon><span>我的追加/收藏</span>
              </button>
              <template v-if="userStore.isAdmin() || userStore.hasRole('CREATOR')">
                <div class="panel-divider inner"></div>
                <button v-if="userStore.isAdmin()" type="button" class="panel-menu-item" @click="handleCommand('admin')">
                  <el-icon><Setting /></el-icon><span>前往管理端</span>
                </button>
                <button v-if="userStore.hasRole('CREATOR')" type="button" class="panel-menu-item" @click="handleCommand('creator')">
                  <el-icon><VideoCamera /></el-icon><span>前往创作者中心</span>
                </button>
              </template>
            </div>
            <div class="panel-divider"></div>
            <button type="button" class="panel-logout" @click="handleCommand('logout')">退出账号</button>
          </div>
        </el-popover>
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
  flex: 1;
  min-width: 0;
  gap: 4px;
  overflow-x: auto;
  scrollbar-width: none;
}
.user-tabs::-webkit-scrollbar {
  display: none;
}
.user-tabs button {
  flex-shrink: 0;
  white-space: nowrap;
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
.auth-trigger {
  border: 0 !important;
  border-radius: 10px !important;
  background: linear-gradient(135deg, #fe2c55, #ff7a45) !important;
  color: #fff !important;
  padding: 8px 16px !important;
  font-size: 13px;
  font-weight: 600;
  box-shadow: 0 4px 14px rgba(254, 44, 85, 0.3);
}
.auth-trigger:hover {
  opacity: 0.9;
  box-shadow: 0 6px 20px rgba(254, 44, 85, 0.42);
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
.user-panel-popover.el-popper {
  padding: 0;
  border: 1px solid #33303a;
  border-radius: 16px;
  background: linear-gradient(180deg, #1f1f29 0%, #141419 100%);
  box-shadow: 0 18px 50px rgba(0, 0, 0, 0.62);
  color: #e8e8ee;
  overflow: hidden;
}
.user-panel-popover .el-popper__arrow::before {
  background: #1f1f29;
  border-color: #33303a;
}
.user-panel {
  padding: 16px 14px 12px;
}
.panel-divider {
  height: 1px;
  margin: 14px 2px;
  background: #2c2c34;
}
.panel-divider.inner {
  margin: 8px 2px;
}
.panel-menu {
  display: flex;
  flex-direction: column;
}
.panel-menu-item {
  display: flex;
  align-items: center;
  gap: 12px;
  width: 100%;
  padding: 11px 12px;
  border: 0;
  border-radius: 8px;
  background: transparent;
  color: #e2e2ea;
  font-size: 14px;
  text-align: left;
  cursor: pointer;
  transition: background 0.2s ease;
}
.panel-menu-item:hover {
  background: #292932;
}
.panel-menu-item .el-icon {
  color: #b8b8c4;
  font-size: 18px;
}
.panel-logout {
  display: block;
  width: 100%;
  padding: 12px;
  border: 0;
  background: transparent;
  color: #b8b8c4;
  font-size: 13px;
  cursor: pointer;
}
.panel-logout:hover {
  color: #fff;
}
</style>
