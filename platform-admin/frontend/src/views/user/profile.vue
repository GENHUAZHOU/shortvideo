<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { userPortalApi } from '@/api/userPortal'
import { useUserStore } from '@/stores/user'
import type { PasswordChangeParams, ProfileUpdateParams, UserProfile, UserVideoItem } from '@/types'

const router = useRouter()
const userStore = useUserStore()

const profile = ref<UserProfile | null>(null)
const loading = ref(false)
const activeTab = ref('history')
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
    if (activeTab.value === 'history') {
      history.value = await userPortalApi.history(50)
    } else if (activeTab.value === 'liked') {
      liked.value = await userPortalApi.likedVideos(50)
    }
  } finally {
    listLoading.value = false
  }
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
  await loadList()
})
</script>

<template>
  <div class="sv-page profile-page">
    <div class="sv-page-header">
      <h2>个人中心</h2>
      <el-button text @click="router.push('/user/home')">返回首页</el-button>
    </div>

    <div v-loading="loading" class="profile-grid">
      <section class="sv-card profile-card">
        <div class="profile-head">
          <el-avatar :size="72" :src="profile?.avatar">
            {{ (profile?.nickname || profile?.username || 'U').slice(0, 1) }}
          </el-avatar>
          <div class="profile-identity">
            <div class="profile-name">{{ profile?.nickname || profile?.username || '未登录' }}</div>
            <div class="sv-muted">@{{ profile?.username || '-' }}</div>
            <div class="sv-muted profile-date">加入时间：{{ profile?.createdAt?.slice(0, 10) || '-' }}</div>
          </div>
        </div>
        <div class="stat-row">
          <div v-for="item in stats" :key="item.label" class="stat-item">
            <div class="stat-value">{{ item.value }}</div>
            <div class="stat-label">{{ item.label }}</div>
          </div>
        </div>
      </section>

      <section class="sv-card form-card">
        <h3>修改资料</h3>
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
            <el-button type="primary" :loading="profileSaving" @click="saveProfile">保存资料</el-button>
          </el-form-item>
        </el-form>
      </section>

      <section class="sv-card form-card">
        <h3>修改密码</h3>
        <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" label-width="80px">
          <el-form-item label="原密码" prop="oldPassword">
            <el-input v-model="passwordForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
          </el-form-item>
          <el-form-item label="新密码" prop="newPassword">
            <el-input v-model="passwordForm.newPassword" type="password" show-password placeholder="至少 6 位" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="passwordSaving" @click="changePassword">修改密码</el-button>
          </el-form-item>
        </el-form>
      </section>

      <section class="sv-card form-card danger-card">
        <h3>账号安全</h3>
        <p class="sv-muted">注销后账号不可恢复，请谨慎操作。</p>
        <el-button type="danger" plain @click="closeAccount">注销账号</el-button>
      </section>

      <section class="sv-card list-card">
        <el-tabs v-model="activeTab" @tab-change="loadList">
          <el-tab-pane label="关注账号" name="following">
            <div v-if="profile?.recentFollowing?.length" class="follow-list">
              <div v-for="item in profile.recentFollowing" :key="item.id" class="follow-item">
                <el-avatar :size="40" :src="item.avatar">{{ (item.nickname || '用').slice(0, 1) }}</el-avatar>
                <span class="follow-name">{{ item.nickname || `用户${item.id}` }}</span>
                <el-button size="small" @click="unfollow(item.id)">取消关注</el-button>
              </div>
            </div>
            <el-empty v-else description="还没有关注任何账号" />
          </el-tab-pane>

          <el-tab-pane label="历史播放" name="history">
            <div class="list-toolbar">
              <el-button size="small" :disabled="!history.length" @click="clearHistory">清空历史</el-button>
            </div>
            <div v-loading="listLoading">
              <div v-if="history.length" class="video-list">
                <div v-for="item in history" :key="item.id" class="video-item" @click="openVideo(item)">
                  <img v-if="item.coverUrl" :src="item.coverUrl" class="cover" />
                  <div v-else class="cover cover-empty">无封面</div>
                  <div class="video-info">
                    <div class="video-title">{{ item.title }}</div>
                    <div class="sv-muted video-sub">
                      {{ item.creatorName || '未知创作者' }} · {{ item.actionAt?.slice(0, 16) }} ·
                      {{ formatCount(item.viewCount) }} 次播放
                    </div>
                  </div>
                </div>
              </div>
              <el-empty v-else description="暂无播放历史" />
            </div>
          </el-tab-pane>

          <el-tab-pane label="我的点赞" name="liked">
            <div v-loading="listLoading">
              <div v-if="liked.length" class="video-list">
                <div v-for="item in liked" :key="item.id" class="video-item" @click="openVideo(item)">
                  <img v-if="item.coverUrl" :src="item.coverUrl" class="cover" />
                  <div v-else class="cover cover-empty">无封面</div>
                  <div class="video-info">
                    <div class="video-title">{{ item.title }}</div>
                    <div class="sv-muted video-sub">
                      {{ item.creatorName || '未知创作者' }} · {{ formatCount(item.likeCount) }} 赞 ·
                      {{ formatCount(item.commentCount) }} 评论
                    </div>
                  </div>
                </div>
              </div>
              <el-empty v-else description="还没有点赞的视频" />
            </div>
          </el-tab-pane>
        </el-tabs>
      </section>
    </div>
  </div>
</template>

<style scoped>
.profile-page {
  min-height: 100%;
  background: var(--sv-bg);
}
.profile-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}
.profile-card,
.list-card {
  grid-column: 1 / -1;
}
.profile-head {
  display: flex;
  align-items: center;
  gap: 16px;
}
.profile-name {
  font-size: 20px;
  font-weight: 600;
}
.profile-date {
  font-size: 12px;
  margin-top: 4px;
}
.stat-row {
  display: flex;
  gap: 32px;
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid var(--sv-border);
}
.stat-value {
  font-size: 20px;
  font-weight: 700;
  color: var(--sv-primary);
}
.stat-label {
  font-size: 12px;
  color: var(--sv-text-secondary);
  margin-top: 2px;
}
.form-card h3 {
  margin: 0 0 16px;
  font-size: 16px;
}
.danger-card p {
  margin: 0 0 12px;
  font-size: 13px;
}
.list-toolbar {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 12px;
}
.follow-list {
  display: flex;
  flex-direction: column;
}
.follow-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 0;
  border-bottom: 1px solid var(--sv-border);
}
.follow-name {
  flex: 1;
  font-weight: 500;
}
.video-list {
  display: flex;
  flex-direction: column;
}
.video-item {
  display: flex;
  gap: 12px;
  padding: 10px 0;
  border-bottom: 1px solid var(--sv-border);
  cursor: pointer;
}
.video-item:hover .video-title {
  color: var(--sv-primary);
}
.cover {
  width: 100px;
  height: 60px;
  border-radius: 6px;
  object-fit: cover;
  flex-shrink: 0;
}
.cover-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f2f5;
  color: #909399;
  font-size: 11px;
}
.video-info {
  min-width: 0;
  flex: 1;
}
.video-title {
  font-weight: 500;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.video-sub {
  font-size: 12px;
  margin-top: 8px;
}
@media (max-width: 900px) {
  .profile-grid { grid-template-columns: 1fr; }
  .stat-row { gap: 16px; flex-wrap: wrap; }
}
</style>
