<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { commentApi } from '@/api/comment'
import { videoApi } from '@/api/video'
import VideoPreview from '@/components/VideoPreview.vue'
import type { CommentVO, Video } from '@/types'

const videos = ref<Video[]>([])
const selectedVideoId = ref<number | null>(null)
const rows = ref<CommentVO[]>([])
const loading = ref(false)
const previewVisible = ref(false)
const previewUrl = ref('')

async function loadVideos() {
  const res = await videoApi.creatorPage({ current: 1, size: 100 })
  videos.value = res.records
  if (!selectedVideoId.value && videos.value.length > 0) {
    selectedVideoId.value = videos.value[0].id
    await loadComments()
  }
}

async function loadComments() {
  if (!selectedVideoId.value) {
    rows.value = []
    return
  }
  loading.value = true
  try {
    rows.value = await commentApi.list(selectedVideoId.value, 100, 0)
  } finally {
    loading.value = false
  }
}

function previewVideo() {
  const video = videos.value.find((v) => v.id === selectedVideoId.value)
  previewUrl.value = video?.playUrl || ''
  previewVisible.value = true
}

onMounted(() => {
  loadVideos().catch(() => {})
})
</script>

<template>
  <div class="sv-page">
    <div class="sv-page-header">
      <h2>评论管理</h2>
      <el-select
        v-model="selectedVideoId"
        placeholder="请选择视频"
        style="width: 280px"
        @change="loadComments"
      >
        <el-option v-for="v in videos" :key="v.id" :label="v.title" :value="v.id" />
      </el-select>
    </div>

    <div class="sv-card" v-loading="loading">
      <div class="sv-toolbar">
        <span class="sv-muted">共 {{ rows.length }} 条评论</span>
        <el-button link type="primary" :disabled="!selectedVideoId" @click="previewVideo">查看当前视频</el-button>
      </div>

      <el-table :data="rows" stripe border size="small">
        <el-table-column prop="nickname" label="用户" width="140">
          <template #default="{ row }">{{ row.nickname || `用户 ${row.userId}` }}</template>
        </el-table-column>
        <el-table-column prop="content" label="评论内容" min-width="300" show-overflow-tooltip />
        <el-table-column prop="likeCount" label="点赞" width="80" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '正常' : '已隐藏' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="时间" min-width="170" />
      </el-table>

      <el-empty v-if="!loading && rows.length === 0" description="该视频暂无评论" />
    </div>

    <VideoPreview v-model:visible="previewVisible" :url="previewUrl" title="视频预览" />
  </div>
</template>
