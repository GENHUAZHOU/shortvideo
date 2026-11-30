<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { auditApi } from '@/api/audit'
import AuditPanel from '@/components/AuditPanel.vue'
import VideoPreview from '@/components/VideoPreview.vue'
import type { AuditRecord, PendingVideo } from '@/types'

const pending = ref<PendingVideo[]>([])
const history = ref<AuditRecord[]>([])
const loading = ref(false)
const previewVisible = ref(false)
const previewUrl = ref('')

async function load() {
  loading.value = true
  try {
    const [p, h] = await Promise.all([auditApi.pending(50), auditApi.history(50)])
    pending.value = p
    history.value = h
  } finally {
    loading.value = false
  }
}

async function approve(id: number) {
  await auditApi.review(id, true)
  ElMessage.success('已通过审核')
  await load()
}

async function reject(id: number, reason: string) {
  await auditApi.review(id, false, reason)
  ElMessage.success('已驳回')
  await load()
}

function preview(item: PendingVideo) {
  previewUrl.value = item.playUrl || ''
  previewVisible.value = true
}

onMounted(() => load().catch(() => {}))
</script>

<template>
  <div class="sv-page">
    <div class="sv-page-header">
      <h2>内容审核</h2>
      <el-tag type="warning">待审 {{ pending.length }} 条</el-tag>
    </div>

    <div class="sv-card" v-loading="loading">
      <h3 class="section-title">待审核视频</h3>
      <AuditPanel
        :pending="pending"
        @approve="approve"
        @reject="reject"
        @preview="preview"
      />
    </div>

    <div class="sv-card history-card">
      <h3 class="section-title">审核历史</h3>
      <el-table :data="history" stripe border size="small">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="targetType" label="对象" width="100" />
        <el-table-column prop="targetId" label="对象ID" width="100" />
        <el-table-column label="结果" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '通过' : '驳回' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="auditorName" label="审核人" min-width="120" />
        <el-table-column prop="reason" label="理由" min-width="180" show-overflow-tooltip />
        <el-table-column prop="createdAt" label="时间" min-width="170" />
      </el-table>
    </div>

    <VideoPreview v-model:visible="previewVisible" :url="previewUrl" title="待审视频预览" />
  </div>
</template>

<style scoped>
.section-title {
  margin: 0 0 12px;
  font-size: 16px;
  font-weight: 600;
}
.history-card { margin-top: 16px; }
</style>
