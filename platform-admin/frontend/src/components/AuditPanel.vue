<script setup lang="ts">
import { ElMessage, ElMessageBox } from 'element-plus'
import type { PendingVideo } from '@/types'

const props = defineProps<{ pending: PendingVideo[] }>()
const emit = defineEmits<{
  (e: 'approve', videoId: number): void
  (e: 'reject', videoId: number, reason: string): void
  (e: 'preview', item: PendingVideo): void
}>()

function approve(item: PendingVideo) {
  ElMessageBox.confirm(`确认通过《${item.title}》的审核吗？`, '审核通过', {
    type: 'success',
    confirmButtonText: '通过',
    cancelButtonText: '取消'
  }).then(() => emit('approve', item.id)).catch(() => {})
}

function reject(item: PendingVideo) {
  ElMessageBox.prompt('请填写驳回理由，便于创作者修改', '审核驳回', {
    inputPlaceholder: '例如：画面含不适用元素',
    inputValidator: (value: string) => (value && value.trim().length > 0) || '理由不能为空',
    confirmButtonText: '确认驳回',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(({ value }) => emit('reject', item.id, value)).catch(() => {})
}

function notifyPreview(item: PendingVideo) {
  if (!item.playUrl) {
    ElMessage.info('该视频暂无可播放地址')
    return
  }
  emit('preview', item)
}
</script>

<template>
  <div class="audit-panel">
    <el-empty v-if="!props.pending.length" description="暂无待审核视频" />
    <div v-for="item in props.pending" :key="item.id" class="audit-item">
      <div class="audit-cover" @click="notifyPreview(item)">
        <img v-if="item.coverUrl" :src="item.coverUrl" :alt="item.title" />
        <div v-else class="cover-placeholder">暂无封面</div>
        <span class="play-hint">点击预览</span>
      </div>
      <div class="audit-info">
        <div class="audit-title sv-text-ellipsis">{{ item.title }}</div>
        <div class="audit-meta sv-muted">
          创作者：{{ item.creatorName || '-' }} · 分类：{{ item.categoryName || '未分类' }} ·
          提交时间：{{ item.createdAt }}
        </div>
        <p class="audit-desc">{{ item.description || '暂无视频简介' }}</p>
        <div class="audit-actions">
          <el-button type="success" size="small" @click="approve(item)">通过</el-button>
          <el-button type="danger" size="small" plain @click="reject(item)">驳回</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.audit-item {
  display: flex;
  gap: 16px;
  padding: 14px 0;
  border-bottom: 1px solid var(--sv-border);
}
.audit-cover {
  position: relative;
  width: 160px;
  height: 90px;
  border-radius: 8px;
  overflow: hidden;
  background: #1f1f1f;
  cursor: pointer;
  flex-shrink: 0;
}
.audit-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.cover-placeholder {
  color: #999;
  font-size: 12px;
  display: flex;
  height: 100%;
  align-items: center;
  justify-content: center;
}
.play-hint {
  position: absolute;
  right: 6px;
  bottom: 6px;
  background: rgba(0, 0, 0, 0.55);
  color: #fff;
  font-size: 11px;
  padding: 2px 6px;
  border-radius: 4px;
}
.audit-info {
  flex: 1;
  min-width: 0;
}
.audit-title {
  font-size: 15px;
  font-weight: 600;
}
.audit-meta {
  font-size: 12px;
  margin-top: 4px;
}
.audit-desc {
  margin: 8px 0;
  color: var(--sv-text-secondary);
  font-size: 13px;
}
.audit-actions {
  display: flex;
  gap: 8px;
}
</style>
