<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { videoApi, type VideoQuery } from '@/api/video'
import VideoPreview from '@/components/VideoPreview.vue'
import { VIDEO_STATUS, type Video } from '@/types'

const loading = ref(false)
const rows = ref<Video[]>([])
const total = ref(0)
const query = reactive<VideoQuery & { current: number; size: number }>({
  current: 1, size: 10, status: undefined, keyword: ''
})

const previewVisible = ref(false)
const previewUrl = ref('')
const previewTitle = ref('')

async function load() {
  loading.value = true
  try {
    const res = await videoApi.adminPage({
      current: query.current,
      size: query.size,
      status: query.status,
      keyword: query.keyword || undefined
    })
    rows.value = res.records
    total.value = res.total
  } finally {
    loading.value = false
  }
}

function search() {
  query.current = 1
  load()
}

function resetQuery() {
  query.keyword = ''
  query.status = undefined
  search()
}

function preview(row: Video) {
  previewTitle.value = row.title
  previewUrl.value = row.playUrl || row.coverUrl || ''
  previewVisible.value = true
}

function offline(row: Video) {
  ElMessageBox.confirm(`确认下架《${row.title}》吗？下架后不再出现在推荐流。`, '提示', { type: 'warning' })
    .then(async () => {
      await videoApi.offline(row.id)
      ElMessage.success('已下架')
      load()
    }).catch(() => {})
}

function statusLabel(status: number) {
  return VIDEO_STATUS[status]?.label || '未知'
}

function statusType(status: number) {
  return (VIDEO_STATUS[status]?.type || 'info') as 'primary' | 'success' | 'warning' | 'danger' | 'info'
}

function formatSize(bytes: number) {
  if (!bytes) return '-'
  return `${(bytes / 1024 / 1024).toFixed(1)} MB`
}

onMounted(() => load().catch(() => {}))
</script>

<template>
  <div class="sv-page">
    <div class="sv-page-header">
      <h2>视频管理</h2>
      <el-tag type="info">共 {{ total }} 个视频</el-tag>
    </div>

    <div class="sv-card">
      <div class="sv-toolbar">
        <el-input v-model="query.keyword" placeholder="视频标题" clearable style="width: 220px" @keyup.enter="search" />
        <el-select v-model="query.status" placeholder="状态" clearable style="width: 150px">
          <el-option v-for="(val, key) in VIDEO_STATUS" :key="key" :label="val.label" :value="Number(key)" />
        </el-select>
        <el-button type="primary" @click="search">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </div>

      <el-table :data="rows" v-loading="loading" stripe border>
        <el-table-column label="封面" width="100">
          <template #default="{ row }">
            <img v-if="row.coverUrl" :src="row.coverUrl" class="cover-thumb" />
            <div v-else class="cover-empty">无封面</div>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="转码进度" width="120">
          <template #default="{ row }">
            <el-progress :percentage="row.transcodeProgress || 0" :stroke-width="6" />
          </template>
        </el-table-column>
        <el-table-column label="播放/点赞" width="140">
          <template #default="{ row }">
            <div class="sv-muted">{{ row.viewCount || 0 }} / {{ row.likeCount || 0 }}</div>
          </template>
        </el-table-column>
        <el-table-column label="大小" width="100">
          <template #default="{ row }">{{ formatSize(row.size) }}</template>
        </el-table-column>
        <el-table-column prop="createdAt" label="上传时间" min-width="170" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="preview(row)">预览</el-button>
            <el-button
              link
              type="danger"
              :disabled="row.status === 5"
              @click="offline(row)"
            >下架</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="sv-pagination">
        <el-pagination
          v-model:current-page="query.current"
          v-model:page-size="query.size"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @current-change="load"
          @size-change="search"
        />
      </div>
    </div>

    <VideoPreview v-model:visible="previewVisible" :url="previewUrl" :title="previewTitle" />
  </div>
</template>

<style scoped>
.cover-thumb { width: 80px; height: 50px; object-fit: cover; border-radius: 4px; }
.cover-empty {
  width: 80px; height: 50px; border-radius: 4px; background: #f0f2f5;
  display: flex; align-items: center; justify-content: center; font-size: 11px; color: #909399;
}
</style>
