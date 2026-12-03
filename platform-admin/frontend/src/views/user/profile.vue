<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { ArrowLeft, Clock, EditPen, Lock, Star, User, WarningFilled } from '@element-plus/icons-vue'
import { userPortalApi } from '@/api/userPortal'
import { useUserStore } from '@/stores/user'
import type { PasswordChangeParams, ProfileUpdateParams, UserProfile, UserVideoItem } from '@/types'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const sections = [
  { key: 'profile', label: '修改资料', icon: EditPen },
  { key: 'password', label: '修改密码', icon: Lock },
  { key: 'security', label: '账号安全', icon: WarningFilled },
  { key: 'following', label: '关注账号', icon: User },
  { key: 'history', label: '历史播放', icon: Clock },
  { key: 'liked', label: '我的点赞', icon: Star }
] as const

type SectionKey = (typeof sections)[number]['key']

function initialSection(): SectionKey {
  const value = route.query.section
  return sections.some((item) => item.key === value) ? (value as SectionKey) : 'profile'
}

const profile = ref<UserProfile | null>(null)
const loading = ref(false)
const activeSection = ref<SectionKey>(initialSection())
const history = ref<UserVideoItem[]>([])
const liked = ref<UserVideoItem[]>([])
const listLoading = ref(false)

const profileFormRef = ref<FormInstance>()
const profileForm = reactive<ProfileUpdateParams>({})
const profileSaving = ref(false)

const passwordFormRef = ref<FormInstance>()
const passwordForm = reactive<PasswordChangeParams>({ oldPassword: '', newPassword: '' })
const passwordSaving = ref(false)

const profileRules: FormRules<ProfileUpdateParams> = {
  nickname: [{ max: 64, message: '昵称不能超过 64 位', trigger: 'blur' }],
  phone: [{ max: 20, message: '手机号不能超过 20 位', trigger: 'blur' }],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }]
}
const passwordRules: FormRules<PasswordChangeParams> = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 64, message: '长度需在 6-64 位之间', trigger: 'blur' }
  ]
}

const stats = computed(() => [
  { label: '关注', value: profile.value?.followingCount || 0 },
  { label: '粉丝', value: profile.value?.followerCount || 0 },
  { label: '点赞', value: profile.value?.likeCount || 0 },
  { label: '播放历史', value: profile.value?.historyCount || 0 },
  { label: '收藏', value: profile.value?.favoriteCount || 0 }
])

async function loadProfile() {
  if (!userStore.token) {
    window.dispatchEvent(new CustomEvent('user-auth-required'))
    return
  }
  loading.value = true
  try {
    profile.value = await userPortalApi.profile()
    Object.assign(profileForm, {
      nickname: profile.value.nickname || '',
      avatar: profile.value.avatar || '',
      phone: profile.value.phone || '',
      email: profile.value.email || ''
    })
  } finally {
    loading.value = false
  }
}

async function loadList() {
  if (!userStore.token) return
  listLoading.value = true
  try {
    if (activeSection.value === 'history') {
      history.value = await userPortalApi.history(50)
    } else if (activeSection.value === 'liked') {
      liked.value = await userPortalApi.likedVideos(50)
    }
  } finally {
    listLoading.value = false
  }
}

function selectSection(key: SectionKey) {
  activeSection.value = key
  if (key === 'history' || key === 'liked') loadList()
}

async function saveProfile() {
  if (!profileFormRef.value) return
  await profileFormRef.value.validate(async (valid) => {
    if (!valid) return
    profileSaving.value = true
    try {
      await userPortalApi.updateProfile({
        nickname: profileForm.nickname?.trim() || undefined,
        avatar: profileForm.avatar?.trim() || undefined,
        phone: profileForm.phone?.trim() || undefined,
        email: profileForm.email?.trim() || undefined
      })
      ElMessage.success('资料已保存')
      await loadProfile()
    } finally {
      profileSaving.value = false
    }
  })
}

async function changePassword() {
  if (!passwordFormRef.value) return
  await passwordFormRef.value.validate(async (valid) => {
    if (!valid) return
    passwordSaving.value = true
    try {
      await userPortalApi.changePassword(passwordForm)
      ElMessage.success('密码修改成功，请重新登录')
      passwordForm.oldPassword = ''
      passwordForm.newPassword = ''
      await userStore.logout()
      router.push('/user/home')
      window.dispatchEvent(new CustomEvent('user-auth-required'))
    } finally {
      passwordSaving.value = false
    }
  })
}

async function clearHistory() {
  await ElMessageBox.confirm('确认清空所有播放历史吗？此操作不可恢复。', '提示', { type: 'warning' })
  await userPortalApi.clearHistory()
  ElMessage.success('播放历史已清空')
  await Promise.all([loadProfile(), loadList()])
}

async function unfollow(userId: number) {
  await userPortalApi.unfollow(userId)
  ElMessage.success('已取消关注')
  await loadProfile()
}

async function closeAccount() {
  await ElMessageBox.confirm(
    '注销后账号将被禁用，相关资料与互动记录会被清除，且无法恢复。确认继续吗？',
    '注销账号',
    { type: 'warning', confirmButtonText: '确认注销', cancelButtonText: '取消' }
  )
  await userPortalApi.closeAccount()
  ElMessage.success('账号已注销')
  await userStore.logout()
  router.push('/user/home')
}

function formatCount(value?: number) {
  const count = Number(value || 0)
  return count >= 10000 ? `${(count / 10000).toFixed(1)}w` : String(count)
}

function openVideo(item: UserVideoItem) {
  router.push({ path: '/user/home', query: { video: String(item.id) } })
}

onMounted(async () => {
  await loadProfile()
  if (activeSection.value === 'history' || activeSection.value === 'liked') await loadList()
})
</script>

<template>
  <div class="profile-page">
    <div class="profile-hero">
      <div class="hero-glow"></div>
      <div class="profile-header">
        <div class="header-title">
          <h2>个人中心</h2>
          <p>管理你的资料、安全设置与互动记录</p>
        </div>
        <el-button class="back-button" @click="router.push('/user/home')">
          <el-icon><ArrowLeft /></el-icon>
          返回首页
        </el-button>
      </div>
    </div>

    <div v-loading="loading" class="profile-body">
      <section class="panel profile-card">
        <div class="card-cover"></div>
        <div class="profile-head">
          <div class="avatar-ring">
            <el-avatar :size="76" :src="profile?.avatar">
              {{ (profile?.nickname || profile?.username || 'U').slice(0, 1) }}
            </el-avatar>
          </div>
          <div class="profile-identity">
            <div class="profile-name">{{ profile?.nickname || profile?.username || '未登录' }}</div>
            <div class="muted-text profile-handle">@{{ profile?.username || '-' }}</div>
            <div class="muted-text profile-date">加入时间：{{ profile?.createdAt?.slice(0, 10) || '-' }}</div>
          </div>
        </div>
        <div class="stat-row">
          <div v-for="item in stats" :key="item.label" class="stat-item">
            <div class="stat-value">{{ item.value }}</div>
            <div class="stat-label">{{ item.label }}</div>
          </div>
        </div>
      </section>

      <div class="profile-layout">
        <aside class="panel section-nav">
          <div class="nav-caption">功能菜单</div>
          <nav class="nav-list">
            <button
              v-for="item in sections"
              :key="item.key"
              type="button"
              class="nav-item"
              :class="{ active: activeSection === item.key }"
              @click="selectSection(item.key)"
            >
              <el-icon><component :is="item.icon" /></el-icon>
              <span>{{ item.label }}</span>
            </button>
          </nav>
        </aside>

        <div class="panel section-content">
          <section v-if="activeSection === 'profile'" class="content-pane">
            <h3 class="content-title"><el-icon><EditPen /></el-icon>修改资料</h3>
            <el-form ref="profileFormRef" :model="profileForm" :rules="profileRules" label-width="80px">
              <el-form-item label="昵称" prop="nickname">
                <el-input v-model="profileForm.nickname" placeholder="请输入昵称" />
              </el-form-item>
              <el-form-item label="头像地址" prop="avatar">
                <el-input v-model="profileForm.avatar" placeholder="请输入头像图片地址" />
              </el-form-item>
              <el-form-item label="手机号" prop="phone">
                <el-input v-model="profileForm.phone" placeholder="请输入手机号" />
              </el-form-item>
              <el-form-item label="邮箱" prop="email">
                <el-input v-model="profileForm.email" placeholder="请输入邮箱" />
              </el-form-item>
              <el-form-item>
                <el-button class="primary-button" type="primary" :loading="profileSaving" @click="saveProfile">保存资料</el-button>
              </el-form-item>
            </el-form>
          </section>

          <section v-else-if="activeSection === 'password'" class="content-pane">
            <h3 class="content-title"><el-icon><Lock /></el-icon>修改密码</h3>
            <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" label-width="80px">
              <el-form-item label="原密码" prop="oldPassword">
                <el-input v-model="passwordForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
              </el-form-item>
              <el-form-item label="新密码" prop="newPassword">
                <el-input v-model="passwordForm.newPassword" type="password" show-password placeholder="至少 6 位" />
              </el-form-item>
              <el-form-item>
                <el-button class="primary-button" type="primary" :loading="passwordSaving" @click="changePassword">修改密码</el-button>
              </el-form-item>
            </el-form>
          </section>

          <section v-else-if="activeSection === 'security'" class="content-pane danger-card">
            <h3 class="content-title"><el-icon><WarningFilled /></el-icon>账号安全</h3>
            <p class="muted-text">注销后账号不可恢复，请谨慎操作。</p>
            <el-button class="danger-button" type="danger" plain @click="closeAccount">注销账号</el-button>
          </section>

          <section v-else-if="activeSection === 'following'" class="content-pane">
            <h3 class="content-title"><el-icon><User /></el-icon>关注账号</h3>
            <div v-if="profile?.recentFollowing?.length" class="follow-list">
              <div v-for="item in profile.recentFollowing" :key="item.id" class="follow-item">
                <el-avatar :size="40" :src="item.avatar">{{ (item.nickname || '用').slice(0, 1) }}</el-avatar>
                <span class="follow-name">{{ item.nickname || `用户${item.id}` }}</span>
                <el-button class="soft-button" size="small" @click="unfollow(item.id)">取消关注</el-button>
              </div>
            </div>
            <el-empty v-else description="还没有关注任何账号" />
          </section>

          <section v-else-if="activeSection === 'history'" class="content-pane">
            <div class="content-head">
              <h3 class="content-title"><el-icon><Clock /></el-icon>历史播放</h3>
              <el-button class="soft-button" size="small" :disabled="!history.length" @click="clearHistory">清空历史</el-button>
            </div>
            <div v-loading="listLoading">
              <div v-if="history.length" class="video-list">
                <div v-for="item in history" :key="item.id" class="video-item" @click="openVideo(item)">
                  <img v-if="item.coverUrl" :src="item.coverUrl" class="cover" />
                  <div v-else class="cover cover-empty">无封面</div>
                  <div class="video-info">
                    <div class="video-title">{{ item.title }}</div>
                    <div class="muted-text video-sub">
                      {{ item.creatorName || '未知创作者' }} · {{ item.actionAt?.slice(0, 16) }} ·
                      {{ formatCount(item.viewCount) }} 次播放
                    </div>
                  </div>
                </div>
              </div>
              <el-empty v-else description="暂无播放历史" />
            </div>
          </section>

          <section v-else-if="activeSection === 'liked'" class="content-pane">
            <h3 class="content-title"><el-icon><Star /></el-icon>我的点赞</h3>
            <div v-loading="listLoading">
              <div v-if="liked.length" class="video-list">
                <div v-for="item in liked" :key="item.id" class="video-item" @click="openVideo(item)">
                  <img v-if="item.coverUrl" :src="item.coverUrl" class="cover" />
                  <div v-else class="cover cover-empty">无封面</div>
                  <div class="video-info">
                    <div class="video-title">{{ item.title }}</div>
                    <div class="muted-text video-sub">
                      {{ item.creatorName || '未知创作者' }} · {{ formatCount(item.likeCount) }} 赞 ·
                      {{ formatCount(item.commentCount) }} 评论
                    </div>
                  </div>
                </div>
              </div>
              <el-empty v-else description="还没有点赞的视频" />
            </div>
          </section>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
$accent: #fe2c55;
$accent-soft: #ff7a45;
$text: #f5f5f8;
$text-muted: #8e8e9b;

.profile-page {
  min-height: 100%;
  padding: 28px clamp(16px, 4vw, 56px) 56px;
  background:
    radial-gradient(900px 360px at 10% -8%, rgba(254, 44, 85, 0.14), transparent 62%),
    radial-gradient(760px 320px at 92% 0%, rgba(255, 122, 69, 0.08), transparent 60%),
    #0b0b0f;
  color: $text;
}

.profile-hero {
  position: relative;
  margin-bottom: 26px;
}
.hero-glow {
  position: absolute;
  top: -70px;
  left: -24px;
  right: -24px;
  height: 180px;
  background: linear-gradient(90deg, rgba(254, 44, 85, 0.16), rgba(255, 122, 69, 0.05) 58%, transparent);
  filter: blur(30px);
  pointer-events: none;
}
.profile-header {
  position: relative;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
}
.header-title {
  h2 {
    margin: 0;
    font-size: 28px;
    font-weight: 700;
    letter-spacing: 0.5px;
    background: linear-gradient(135deg, #ffffff 20%, #ffd3dc);
    -webkit-background-clip: text;
    background-clip: text;
    -webkit-text-fill-color: transparent;
  }
  p {
    margin: 6px 0 0;
    font-size: 13px;
    color: $text-muted;
  }
}

.panel {
  position: relative;
  padding: 24px;
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 18px;
  background: linear-gradient(160deg, rgba(31, 31, 41, 0.92), rgba(19, 19, 27, 0.94));
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.28);
  backdrop-filter: blur(12px);
  transition: border-color 0.25s ease, box-shadow 0.25s ease;
  &:hover {
    border-color: rgba(254, 44, 85, 0.24);
    box-shadow: 0 18px 48px rgba(0, 0, 0, 0.38);
  }
}
.profile-body {
  display: flex;
  flex-direction: column;
  gap: 20px;
}
.profile-layout {
  display: grid;
  grid-template-columns: 216px minmax(0, 1fr);
  gap: 20px;
  align-items: start;
}

.profile-card {
  overflow: hidden;
}
.card-cover {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 108px;
  background:
    radial-gradient(circle at 15% 30%, rgba(254, 44, 85, 0.35), transparent 45%),
    linear-gradient(120deg, rgba(254, 44, 85, 0.24), rgba(255, 122, 69, 0.12) 55%, transparent);
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
}
.profile-head {
  position: relative;
  display: flex;
  align-items: center;
  gap: 18px;
  margin-top: 34px;
}
.avatar-ring {
  display: inline-flex;
  padding: 3px;
  border-radius: 50%;
  background: linear-gradient(135deg, $accent, $accent-soft);
  box-shadow: 0 6px 20px rgba(254, 44, 85, 0.32);
  :deep(.el-avatar) {
    border: 3px solid #17171f;
    background: #262630;
    color: #fff;
    font-size: 24px;
    font-weight: 600;
  }
}
.profile-identity {
  min-width: 0;
}
.profile-name {
  font-size: 22px;
  font-weight: 700;
  color: #fff;
}
.profile-handle {
  margin-top: 4px;
  font-size: 13px;
}
.profile-date {
  margin-top: 6px;
  font-size: 12px;
}
.stat-row {
  position: relative;
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 24px;
  padding-top: 22px;
  border-top: 1px solid rgba(255, 255, 255, 0.07);
}
.stat-item {
  flex: 1 1 110px;
  padding: 12px 8px;
  text-align: center;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.03);
  transition: background 0.2s ease;
  &:hover {
    background: rgba(254, 44, 85, 0.08);
  }
}
.stat-value {
  font-size: 24px;
  font-weight: 700;
  line-height: 1.2;
  background: linear-gradient(135deg, #fff, #ffc2ce);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
}
.stat-label {
  margin-top: 6px;
  font-size: 12px;
  color: $text-muted;
}

.section-nav {
  position: sticky;
  top: 20px;
  padding: 16px 12px;
}
.nav-caption {
  padding: 0 12px 12px;
  color: $text-muted;
  font-size: 12px;
  letter-spacing: 1px;
}
.nav-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  width: 100%;
  padding: 12px 14px;
  border: 1px solid transparent;
  border-radius: 12px;
  background: transparent;
  color: #b8b8c4;
  font-size: 14px;
  text-align: left;
  cursor: pointer;
  transition: background 0.2s ease, color 0.2s ease, border-color 0.2s ease;
  .el-icon { font-size: 17px; }
  &:hover {
    background: rgba(255, 255, 255, 0.05);
    color: #fff;
  }
  &.active {
    border-color: rgba(254, 44, 85, 0.32);
    background: linear-gradient(90deg, rgba(254, 44, 85, 0.18), rgba(254, 44, 85, 0.04));
    color: #fff;
    font-weight: 600;
    .el-icon { color: $accent; }
  }
}
.section-content {
  min-height: 420px;
  padding: 26px;
}
.content-pane {
  animation: pane-in 0.2s ease;
}
@keyframes pane-in {
  from { opacity: 0; transform: translateY(6px); }
  to { opacity: 1; transform: translateY(0); }
}
.content-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 20px;
  .content-title { margin-bottom: 0; }
}
.content-title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0 0 20px;
  padding-left: 12px;
  border-left: 3px solid $accent;
  font-size: 16px;
  font-weight: 600;
  color: #fff;
  .el-icon {
    color: $accent;
    font-size: 18px;
  }
}
.danger-card {
  border-color: rgba(245, 108, 108, 0.22);
  p {
    margin: 0 0 16px;
    font-size: 13px;
    line-height: 1.6;
  }
}

.back-button {
  border-color: rgba(255, 255, 255, 0.16) !important;
  background: rgba(255, 255, 255, 0.05) !important;
  color: #d8d8e2 !important;
  border-radius: 10px !important;
  padding: 10px 18px !important;
  .el-icon { margin-right: 6px; }
  &:hover {
    background: rgba(254, 44, 85, 0.12) !important;
    border-color: rgba(254, 44, 85, 0.45) !important;
    color: #fff !important;
  }
}
.primary-button {
  border: 0 !important;
  border-radius: 10px !important;
  padding: 10px 24px !important;
  background: linear-gradient(135deg, $accent, $accent-soft) !important;
  box-shadow: 0 6px 20px rgba(254, 44, 85, 0.3);
  &:hover {
    opacity: 0.9;
    box-shadow: 0 8px 26px rgba(254, 44, 85, 0.42);
  }
}
.soft-button {
  border-color: rgba(255, 255, 255, 0.12) !important;
  background: rgba(255, 255, 255, 0.05) !important;
  color: #cdcdd8 !important;
  border-radius: 8px !important;
  &:hover {
    background: rgba(254, 44, 85, 0.12) !important;
    border-color: rgba(254, 44, 85, 0.4) !important;
    color: #fff !important;
  }
}
.danger-button {
  border-radius: 10px !important;
}

:deep(.el-form-item__label) {
  color: #a6a6b3 !important;
  font-weight: 500;
}
:deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.045) !important;
  box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.1) inset !important;
  border-radius: 10px;
  padding: 4px 12px;
  transition: box-shadow 0.2s ease, background 0.2s ease;
}
:deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px rgba(254, 44, 85, 0.4) inset !important;
}
:deep(.el-input__wrapper.is-focus) {
  background: rgba(255, 255, 255, 0.07) !important;
  box-shadow: 0 0 0 1px $accent inset !important;
}
:deep(.el-input__inner) {
  color: #f2f2f6;
}
:deep(.el-input__inner::placeholder) {
  color: #6c6c7a;
}
:deep(.el-input__password) {
  color: #a6a6b3;
}

:deep(.el-empty) { padding: 36px 0; }
:deep(.el-empty__description p) { color: #777784; }

.muted-text { color: $text-muted; }
.follow-list,
.video-list {
  display: flex;
  flex-direction: column;
}
.follow-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 12px;
  border: 1px solid transparent;
  border-radius: 12px;
  transition: background 0.2s ease, border-color 0.2s ease;
  &:not(:last-child) { margin-bottom: 6px; }
  &:hover {
    background: rgba(255, 255, 255, 0.04);
    border-color: rgba(255, 255, 255, 0.06);
  }
  :deep(.el-avatar) {
    background: linear-gradient(135deg, #3a3a48, #262630);
  }
}
.follow-name {
  flex: 1;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-weight: 500;
  color: #e8e8ef;
}
.video-item {
  display: flex;
  gap: 14px;
  padding: 12px;
  border: 1px solid transparent;
  border-radius: 12px;
  cursor: pointer;
  transition: background 0.2s ease, border-color 0.2s ease, transform 0.2s ease;
  &:not(:last-child) { margin-bottom: 6px; }
  &:hover {
    background: rgba(255, 255, 255, 0.05);
    border-color: rgba(254, 44, 85, 0.2);
    transform: translateX(2px);
  }
}
.video-item:hover .video-title { color: #ff6b88; }
.cover {
  width: 116px;
  height: 68px;
  border-radius: 10px;
  object-fit: cover;
  flex-shrink: 0;
}
.cover-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.05);
  color: #7c7c8a;
  font-size: 11px;
}
.video-info {
  min-width: 0;
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
}
.video-title {
  font-size: 14px;
  font-weight: 600;
  color: #ececf2;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  transition: color 0.2s ease;
}
.video-sub {
  margin-top: 8px;
  font-size: 12px;
  line-height: 1.5;
}

@media (max-width: 900px) {
  .profile-page { padding: 20px 14px 40px; }
  .profile-body { gap: 14px; }
  .profile-layout { grid-template-columns: 1fr; gap: 14px; }
  .section-nav { position: static; padding: 14px; }
  .nav-list { flex-direction: row; flex-wrap: wrap; }
  .nav-item { flex: 1 1 auto; justify-content: center; padding: 10px 12px; }
  .profile-header { align-items: flex-start; }
  .header-title h2 { font-size: 24px; }
  .stat-row { gap: 8px; }
  .stat-item { flex-basis: calc(33.333% - 8px); padding: 10px 4px; }
  .stat-value { font-size: 20px; }
  .cover { width: 92px; height: 56px; }
}
@media (max-width: 480px) {
  .profile-header { flex-direction: column; align-items: stretch; }
  .back-button { align-self: flex-start; }
  .stat-item { flex-basis: calc(50% - 8px); }
  .nav-item { flex-basis: calc(50% - 6px); }
}
</style>
