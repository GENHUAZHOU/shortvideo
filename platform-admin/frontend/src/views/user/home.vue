<script setup lang="ts">
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  ArrowDown, ArrowUp, ChatDotRound, Check, Collection, Plus, Share,
  Star, VideoPlay, VideoPause
} from '@element-plus/icons-vue'
import { videoApi } from '@/api/video'
import { commentApi } from '@/api/comment'
import { interactionApi, type FollowUser, type InteractionStatus } from '@/api/interaction'
import { userPortalApi } from '@/api/userPortal'
import { useUserStore } from '@/stores/user'
import type { CommentVO, Video } from '@/types'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const videos = ref<Video[]>([])
const page = ref(1)
const hasMore = ref(true)
const loading = ref(false)
const loadingMore = ref(false)
const followingUsers = ref<FollowUser[]>([])
const followingIds = ref<Set<number>>(new Set())
const statusMap = reactive<Record<number, InteractionStatus>>({})
const pausedMap = reactive<Record<number, boolean>>({})
const muted = ref(true)
const scrollRef = ref<HTMLElement | null>(null)

const activeTab = computed(() => String(route.query.tab || ''))
const categoryId = computed(() => {
  const prefix = 'category_'
  if (activeTab.value.startsWith(prefix)) {
    const id = Number(activeTab.value.slice(prefix.length))
    return Number.isFinite(id) ? id : undefined
  }
  return undefined
})
const keyword = computed(() => String(route.query.keyword || ''))

const emptyDescription = computed(() => {
  if (activeTab.value === 'following') {
    return userStore.token ? '还没有关注的创作者作品，去推荐看看' : '登录后即可查看关注的创作者作品'
  }
  return keyword.value ? '没有找到相关视频' : '该分类暂无视频'
})

const feedVideos = computed(() => {
  let list = videos.value
  if (activeTab.value === 'following') {
    list = list.filter((video) => followingIds.value.has(video.creatorId))
  }
  if (keyword.value) {
    const word = keyword.value.toLowerCase()
    list = list.filter((video) =>
      video.title.toLowerCase().includes(word) ||
      (video.description || '').toLowerCase().includes(word)
    )
  }
  return list
})

const commentVisible = ref(false)
const commentVideo = ref<Video | null>(null)
const comments = ref<CommentVO[]>([])
const commentText = ref('')
const commentLoading = ref(false)
const sending = ref(false)

let observer: IntersectionObserver | null = null

function requireLogin(): boolean {
  if (userStore.token) return true
  ElMessage.info('请先登录后再操作')
  window.dispatchEvent(new CustomEvent('user-auth-required'))
  return false
}

function formatCount(value?: number) {
  const count = Number(value || 0)
  return count >= 10000 ? `${(count / 10000).toFixed(1)}w` : String(count)
}

function matchedUser(video: Video) {
  return followingUsers.value.find((user) => Number(user.id) === video.creatorId)
}

function authorName(video: Video) {
  return video.creatorName || matchedUser(video)?.nickname || `创作者${video.creatorId}`
}

function authorAvatar(video: Video) {
  return video.creatorAvatar || matchedUser(video)?.avatar
}

function isLiked(video: Video) {
  return statusMap[video.id]?.liked === 1
}

function isFavorited(video: Video) {
  return statusMap[video.id]?.favorited === 1
}

function isFollowed(video: Video) {
  return statusMap[video.id]?.followed === 1 || followingIds.value.has(video.creatorId)
}

function ensureStatus(videoId: number): InteractionStatus {
  return statusMap[videoId] || { liked: 0, favorited: 0, followed: 0 }
}

async function loadFeed() {
  loading.value = true
  page.value = 1
  hasMore.value = true
  try {
    const result = await videoApi.recommend(categoryId.value, 1, 30)
    videos.value = result.list
    page.value = result.page
    hasMore.value = result.hasMore
  } finally {
    loading.value = false
  }
}

async function loadMore() {
  if (loading.value || loadingMore.value || !hasMore.value) return
  loadingMore.value = true
  try {
    const result = await videoApi.recommend(categoryId.value, page.value + 1, 30)
    videos.value = videos.value.concat(result.list)
    page.value = result.page
    hasMore.value = result.hasMore
  } finally {
    loadingMore.value = false
  }
}

function onScroll() {
  const container = scrollRef.value
  if (!container) return
  if (container.scrollTop + container.clientHeight >= container.scrollHeight - 200) {
    loadMore()
  }
}

async function loadFollowing() {
  if (!userStore.token) return
  try {
    followingUsers.value = await interactionApi.following()
    followingIds.value = new Set(followingUsers.value.map((user) => Number(user.id)))
  } catch {
    followingUsers.value = []
  }
}

async function loadStatus(videoId: number) {
  if (!userStore.token || statusMap[videoId]) return
  try {
    statusMap[videoId] = await interactionApi.status(videoId)
  } catch {
    // 状态获取失败不影响浏览
  }
}

function bindObserver() {
  observer?.disconnect()
  observer = new IntersectionObserver((entries) => {
    for (const entry of entries) {
      const element = entry.target as HTMLVideoElement
      const videoId = Number(element.dataset.id)
      if (entry.isIntersecting) {
        element.play().catch(() => {})
        pausedMap[videoId] = false
        loadStatus(videoId)
        if (userStore.token) {
          userPortalApi.recordHistory(videoId).catch(() => {})
        }
      } else {
        element.pause()
      }
    }
  }, { threshold: 0.6 })
  document.querySelectorAll<HTMLVideoElement>('.feed-video').forEach((element) => {
    observer?.observe(element)
  })
}

function togglePlay(videoId: number) {
  const element = document.querySelector<HTMLVideoElement>(`.feed-video[data-id="${videoId}"]`)
  if (!element) return
  if (element.paused) {
    element.play().catch(() => {})
    pausedMap[videoId] = false
  } else {
    element.pause()
    pausedMap[videoId] = true
  }
}

function toggleMute() {
  muted.value = !muted.value
  document.querySelectorAll<HTMLVideoElement>('.feed-video').forEach((element) => {
    element.muted = muted.value
  })
}

function scrollStage(direction: number) {
  const container = scrollRef.value
  if (!container) return
  container.scrollBy({ top: direction * container.clientHeight, behavior: 'smooth' })
}

function resetFeed() {
  router.push({ path: '/user/home' })
}

async function toggleLike(video: Video) {
  if (!requireLogin()) return
  try {
    const liked = await interactionApi.like(video.id)
    statusMap[video.id] = { ...ensureStatus(video.id), liked: liked ? 1 : 0 }
    video.likeCount = Math.max(0, (video.likeCount || 0) + (liked ? 1 : -1))
    ElMessage.success(liked ? '已点赞' : '已取消点赞')
  } catch {
    // 请求层已统一提示
  }
}

async function toggleFavorite(video: Video) {
  if (!requireLogin()) return
  try {
    const favorited = await interactionApi.favorite(video.id)
    statusMap[video.id] = { ...ensureStatus(video.id), favorited: favorited ? 1 : 0 }
    video.favoriteCount = Math.max(0, (video.favoriteCount || 0) + (favorited ? 1 : -1))
    ElMessage.success(favorited ? '已收藏' : '已取消收藏')
  } catch {
    // 请求层已统一提示
  }
}

async function toggleFollow(video: Video) {
  if (!requireLogin()) return
  if (video.creatorId === userStore.userInfo?.userId) {
    ElMessage.info('不能关注自己')
    return
  }
  try {
    const followed = await interactionApi.follow(video.creatorId)
    videos.value
      .filter((item) => item.creatorId === video.creatorId)
      .forEach((item) => {
        statusMap[item.id] = { ...ensureStatus(item.id), followed: followed ? 1 : 0 }
      })
    const ids = new Set(followingIds.value)
    if (followed) ids.add(video.creatorId)
    else ids.delete(video.creatorId)
    followingIds.value = ids
    ElMessage.success(followed ? '已关注' : '已取消关注')
  } catch {
    // 请求层已统一提示
  }
}

async function openComments(video: Video) {
  commentVideo.value = video
  commentVisible.value = true
  commentLoading.value = true
  try {
    comments.value = await commentApi.list(video.id, 50)
  } finally {
    commentLoading.value = false
  }
}

async function sendComment() {
  if (!requireLogin()) return
  const content = commentText.value.trim()
  if (!content || !commentVideo.value) return
  sending.value = true
  try {
    await commentApi.add(commentVideo.value.id, content)
    commentText.value = ''
    commentVideo.value.commentCount = (commentVideo.value.commentCount || 0) + 1
    comments.value = await commentApi.list(commentVideo.value.id, 50)
    ElMessage.success('评论发表成功')
  } finally {
    sending.value = false
  }
}

async function shareVideo(video: Video) {
  const link = `${location.origin}/user/home?video=${video.id}`
  try {
    await navigator.clipboard.writeText(link)
    ElMessage.success('视频链接已复制，快分享给朋友吧')
  } catch {
    ElMessage.info(`分享链接：${link}`)
  }
}

watch(categoryId, () => {
  loadFeed()
})

watch(feedVideos, async () => {
  await nextTick()
  bindObserver()
})

onMounted(async () => {
  await Promise.all([loadFeed(), loadFollowing()])
  await nextTick()
  bindObserver()
  const targetId = Number(route.query.video)
  if (targetId) {
    const index = feedVideos.value.findIndex((video) => video.id === targetId)
    if (index >= 0 && scrollRef.value) {
      scrollRef.value.scrollTop = index * scrollRef.value.clientHeight
    }
  }
})

onBeforeUnmount(() => {
  observer?.disconnect()
})
</script>

<template>
  <div class="feed-page" v-loading="loading">
    <div v-if="!loading && feedVideos.length === 0" class="feed-empty">
      <el-empty :description="emptyDescription">
        <el-button v-if="activeTab === 'following' && !userStore.token" type="primary" @click="requireLogin">
          登录后查看
        </el-button>
        <el-button v-else type="primary" @click="resetFeed">返回推荐</el-button>
      </el-empty>
    </div>

    <div v-else ref="scrollRef" class="feed-scroll" @scroll="onScroll">
      <section v-for="video in feedVideos" :key="video.id" class="video-stage">
        <div
          class="stage-bg"
          :style="{ backgroundImage: video.coverUrl ? `url(${video.coverUrl})` : 'none' }"
        />
        <div class="stage-shade" />

        <video
          class="feed-video"
          :data-id="video.id"
          :src="video.playUrl || undefined"
          :poster="video.coverUrl || undefined"
          loop
          :muted="muted"
          playsinline
          preload="none"
          @click="togglePlay(video.id)"
        />
        <div v-if="pausedMap[video.id]" class="play-hint" @click="togglePlay(video.id)">
          <el-icon :size="56"><VideoPlay /></el-icon>
        </div>
        <div v-else class="pause-hint" @click="togglePlay(video.id)">
          <el-icon><VideoPause /></el-icon>
        </div>

        <div class="video-meta">
          <div class="meta-author">@{{ authorName(video) }}</div>
          <div class="meta-title">{{ video.title }}</div>
          <div v-if="video.description" class="meta-desc">{{ video.description }}</div>
          <div class="meta-sub">
            <span>{{ formatCount(video.viewCount) }} 次播放</span>
            <span>{{ video.createdAt ? video.createdAt.slice(0, 10) : '' }}</span>
          </div>
        </div>

        <aside class="action-bar">
          <div class="author-avatar">
            <el-avatar :size="48" :src="authorAvatar(video)">
              {{ authorName(video).slice(0, 1) }}
            </el-avatar>
            <button
              type="button"
              class="follow-btn"
              :class="{ followed: isFollowed(video) }"
              :title="isFollowed(video) ? '取消关注' : '关注作者'"
              @click="toggleFollow(video)"
            >
              <el-icon v-if="!isFollowed(video)"><Plus /></el-icon>
              <el-icon v-else><Check /></el-icon>
            </button>
          </div>
          <button type="button" class="action" :class="{ active: isLiked(video) }" @click="toggleLike(video)">
            <el-icon :size="30"><Star /></el-icon>
            <span>{{ formatCount(video.likeCount) }}</span>
          </button>
          <button type="button" class="action" @click="openComments(video)">
            <el-icon :size="30"><ChatDotRound /></el-icon>
            <span>{{ formatCount(video.commentCount) }}</span>
          </button>
          <button type="button" class="action" :class="{ active: isFavorited(video) }" @click="toggleFavorite(video)">
            <el-icon :size="30"><Collection /></el-icon>
            <span>{{ formatCount(video.favoriteCount) }}</span>
          </button>
          <button type="button" class="action" @click="shareVideo(video)">
            <el-icon :size="30"><Share /></el-icon>
            <span>分享</span>
          </button>
          <button
            type="button"
            class="action sound-btn"
            :title="muted ? '开启声音' : '关闭声音'"
            @click="toggleMute"
          >
            <svg v-if="muted" viewBox="0 0 1024 1024" width="30" height="30" fill="currentColor">
              <path d="M224 384v256h192l256 224V160L416 384H224z" />
              <path d="M704 416l45-45 90 90 90-90 45 45-90 90 90 90-45 45-90-90-90 90-45-45 90-90z" />
            </svg>
            <svg v-else viewBox="0 0 1024 1024" width="30" height="30" fill="currentColor">
              <path d="M224 384v256h192l256 224V160L416 384H224z" />
              <path d="M736 352l-45 45c35 35 56 83 56 135s-21 100-56 135l45 45c51-51 83-120 83-196s-32-145-83-164z" />
            </svg>
            <span>{{ muted ? '开启声音' : '声音已开' }}</span>
          </button>
        </aside>

        <div class="stage-nav">
          <button type="button" title="上一个视频" @click="scrollStage(-1)">
            <el-icon><ArrowUp /></el-icon>
          </button>
          <button type="button" title="下一个视频" @click="scrollStage(1)">
            <el-icon><ArrowDown /></el-icon>
          </button>
        </div>
      </section>
      <div v-if="loadingMore" class="feed-loading">加载中...</div>
    </div>

    <el-drawer
      v-model="commentVisible"
      :title="`评论 · ${commentVideo?.title || ''}`"
      size="420px"
      class="comment-drawer"
    >
      <div v-loading="commentLoading" class="comment-list">
        <el-empty v-if="!commentLoading && comments.length === 0" description="还没有评论，来抢沙发吧" />
        <div v-for="item in comments" :key="item.id" class="comment-item">
          <el-avatar :size="36" :src="item.avatar">{{ (item.nickname || '用').slice(0, 1) }}</el-avatar>
          <div class="comment-body">
            <div class="comment-user">{{ item.nickname || '用户' }}</div>
            <div class="comment-text">{{ item.content }}</div>
            <div class="comment-time">{{ item.createdAt }}</div>
          </div>
        </div>
      </div>
      <template #footer>
        <div class="comment-compose">
          <el-input v-model="commentText" placeholder="说点什么..." @keyup.enter="sendComment" />
          <el-button type="primary" :loading="sending" @click="sendComment">发送</el-button>
        </div>
      </template>
    </el-drawer>
  </div>
</template>

<style scoped>
.feed-page {
  height: 100%;
  background: #0b0b0f;
}
.feed-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
}
.feed-scroll {
  height: 100%;
  overflow-y: auto;
  scroll-snap-type: y mandatory;
  scrollbar-width: none;
}
.feed-scroll::-webkit-scrollbar {
  display: none;
}
.feed-loading {
  position: fixed;
  left: 50%;
  bottom: 24px;
  transform: translateX(-50%);
  z-index: 10;
  padding: 6px 16px;
  border-radius: 16px;
  background: rgba(0, 0, 0, 0.5);
  color: #fff;
  font-size: 12px;
}
.video-stage {
  position: relative;
  height: 100%;
  scroll-snap-align: start;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
}
.stage-bg {
  position: absolute;
  inset: -48px;
  background-size: cover;
  background-position: center;
  filter: blur(45px) brightness(0.35);
  transform: scale(1.1);
}
.stage-shade {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, rgba(0, 0, 0, 0.15) 0%, transparent 40%, rgba(0, 0, 0, 0.65) 100%);
}
.feed-video {
  position: relative;
  z-index: 1;
  width: 100%;
  height: 100%;
  object-fit: contain;
  cursor: pointer;
}
.play-hint,
.pause-hint {
  position: absolute;
  z-index: 2;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  color: rgba(255, 255, 255, 0.85);
  cursor: pointer;
  pointer-events: none;
}
.play-hint {
  width: 92px;
  height: 92px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.35);
}
.pause-hint {
  opacity: 0;
  transition: opacity 0.2s;
  font-size: 26px;
}
.video-stage:hover .pause-hint {
  opacity: 1;
}
.video-meta {
  position: absolute;
  z-index: 3;
  left: 40px;
  bottom: 72px;
  max-width: 460px;
  color: #fff;
  text-shadow: 0 1px 4px rgba(0, 0, 0, 0.6);
  pointer-events: none;
}
.meta-author {
  font-size: 17px;
  font-weight: 600;
  margin-bottom: 10px;
}
.meta-title {
  font-size: 20px;
  font-weight: 700;
  margin-bottom: 8px;
  line-height: 1.4;
}
.meta-desc {
  font-size: 13px;
  line-height: 1.6;
  opacity: 0.88;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.meta-sub {
  display: flex;
  gap: 16px;
  margin-top: 12px;
  font-size: 12px;
  opacity: 0.7;
}
.action-bar {
  position: absolute;
  z-index: 3;
  right: 40px;
  bottom: 80px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 20px;
}
.author-avatar {
  position: relative;
  margin-bottom: 8px;
}
.follow-btn {
  position: absolute;
  bottom: -9px;
  left: 50%;
  transform: translateX(-50%);
  width: 22px;
  height: 22px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 0;
  border-radius: 50%;
  background: #fe2c55;
  color: #fff;
  font-size: 12px;
  cursor: pointer;
}
.follow-btn.followed {
  background: rgba(255, 255, 255, 0.22);
}
.action {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  border: 0;
  background: transparent;
  color: #fff;
  font-size: 12px;
  cursor: pointer;
  text-shadow: 0 1px 4px rgba(0, 0, 0, 0.6);
}
.action:hover {
  opacity: 0.82;
}
.action.active {
  color: #fe2c55;
}
.sound-btn {
  margin-top: 4px;
  padding: 6px;
  border: 1px solid rgba(255, 255, 255, 0.35);
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.35);
}
.sound-btn span {
  display: none;
}
.stage-nav {
  position: absolute;
  z-index: 3;
  left: 50%;
  bottom: 24px;
  transform: translateX(-50%);
  display: flex;
  gap: 12px;
}
.stage-nav button {
  width: 34px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid rgba(255, 255, 255, 0.25);
  border-radius: 14px;
  background: rgba(0, 0, 0, 0.3);
  color: #fff;
  cursor: pointer;
}
.stage-nav button:hover {
  background: rgba(255, 255, 255, 0.18);
}
.comment-list {
  min-height: 320px;
}
.comment-item {
  display: flex;
  gap: 10px;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}
.comment-body {
  min-width: 0;
}
.comment-user {
  font-size: 13px;
  color: #909399;
}
.comment-text {
  margin-top: 4px;
  line-height: 1.5;
  word-break: break-all;
}
.comment-time {
  margin-top: 4px;
  font-size: 11px;
  color: #c0c4cc;
}
.comment-compose {
  display: flex;
  gap: 8px;
}
@media (max-width: 900px) {
  .video-meta { left: 16px; bottom: 64px; max-width: calc(100% - 110px); }
  .meta-title { font-size: 16px; }
  .action-bar { right: 12px; bottom: 72px; gap: 14px; }
}
</style>
