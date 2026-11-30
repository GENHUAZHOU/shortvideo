<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { videoApi } from '@/api/video'
import VideoPreview from '@/components/VideoPreview.vue'
import { VIDEO_STATUS, type Video } from '@/types'

const loading = ref(false)
const rows = ref<Video[]>([])
const total = ref(0)
const query = reactive({ current: 1, size: 10, status: undefined as number | undefined })

const previewVisible = ref(false)
const previewUrl = ref('')
const previewTitle = ref('')

async function load() {
  loading.value = true
  try {
    const res = await videoApi.creatorPage({
      current: query.current, size: query.size, status: query.status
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

function preview(row: Video) {
  previewTitle.value = row.title
  previewUrl.value = row.playUrl || ''
  previewVisible.value = true
}

async function publish(row: Video) {
  await videoApi.publish(row.id)
  ElMessage.success('已提交审核')
  load()
}

function remove(row: Video) {
  ElMessageBox.confirm(`确认删除《${row.title}》吗？此操作不可恢复。`, '提示', { type: 'warning' })
    .then(async () => {
      await videoApi.remove(row.id)
      ElMessage.success('已删除')
      load()
    }).catch(() => {})
}

function statusType(status: number) {
  return (VIDEO_STATUS[status]?.type || 'info') as 'primary' | 'success' | 'warning' | 'danger' | 'info'
}

function canPublish(status: number) {
  return status === 0 || status === 1 || status === 4
}

onMounted(() => load().catch(() => {}))
</script>

<template>
  <div class="sv-page">
    <div class="sv-page-header">
      <h2>我的视频</h2>
      <el-tag type="info">共 {{ total }} 个作品</el-tag>
    </div>

    <div class="sv-card">
      <div class="sv-toolbar">
        <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 160px" @change="search">
          <el-option v-for="(val, key) in VIDEO_STATUS" :key="key" :label="val.label" :value="Number(key)" />
        </el-select>
        <el-button @click="search">刷新</el-button>
      </div>

      <el-table :data="rows" v-loading="loading" stripe border>
        <el-table-column label="封面" width="100">
          <template #default="{ row }">
            <img v-if="row.coverUrl" :src="row.coverUrl" class="cover-thumb" />
            <div v-else class="cover-empty">无封面</div>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip />
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">
              {{ VIDEO_STATUS[row.status]?.label || '未知' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="数据" width="200">
          <template #default="{ row }">
            <div class="sv-muted">
              播放 {{ row.viewCount || 0 }} · 赞 {{ row.likeCount || 0 }} · 评 {{ row.commentCount || 0 }}
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="上传时间" min-width="170" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="preview(row)">预览</el-button>
            <el-button v-if="canPublish(row.status)" link type="success" @click="publish(row)">提交发布</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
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
