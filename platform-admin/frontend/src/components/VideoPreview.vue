<script setup lang="ts">
// 通用视频预览弹窗：支持播放地址与封面占位
const visible = defineModel<boolean>('visible', { default: false })

withDefaults(defineProps<{
  url?: string
  poster?: string
  title?: string
}>(), {
  url: '',
  poster: '',
  title: '视频预览'
})
</script>

<template>
  <el-dialog v-model="visible" :title="title" width="720px" destroy-on-close>
    <div class="preview-wrap">
      <video
        v-if="url"
        :src="url"
        :poster="poster || undefined"
        controls
        preload="metadata"
        playsinline
        class="preview-video"
      />
      <el-empty v-else description="暂无可播放地址（视频可能尚未转码完成）" />
    </div>
  </el-dialog>
</template>

<style scoped>
.preview-wrap {
  min-height: 320px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #000;
  border-radius: 8px;
  overflow: hidden;
}
.preview-video {
  width: 100%;
  max-height: 60vh;
  display: block;
}
</style>
