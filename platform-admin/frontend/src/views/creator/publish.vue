<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type UploadFile, type UploadInstance, type UploadUserFile } from 'element-plus'
import { videoApi } from '@/api/video'
import { categoryApi } from '@/api/category'
import type { Category } from '@/types'

const router = useRouter()
const uploadRef = ref<UploadInstance>()
const fileList = ref<UploadUserFile[]>([])
const selectedFile = ref<File | null>(null)
const categories = ref<Category[]>([])
const uploading = ref(false)
const percent = ref(0)
const uploadedId = ref<number | null>(null)
const publishing = ref(false)

const form = reactive({ title: '', description: '', categoryId: undefined as number | undefined })

function handleChange(file: UploadFile) {
  selectedFile.value = file.raw || null
  if (!form.title) {
    form.title = file.name.replace(/\.[^.]+$/, '')
  }
}

function handleExceed() {
  ElMessage.warning('只能上传一个视频文件，请先移除旧文件')
}

async function upload() {
  if (!selectedFile.value) {
    ElMessage.warning('请先选择视频文件')
    return
  }
  const formData = new FormData()
  formData.append('file', selectedFile.value)
  formData.append('title', form.title)
  formData.append('description', form.description)
  if (form.categoryId) formData.append('categoryId', String(form.categoryId))

  uploading.value = true
  percent.value = 0
  try {
    uploadedId.value = await videoApi.upload(formData, (p) => { percent.value = p })
    ElMessage.success('上传成功，转码完成后即可提交发布')
  } finally {
    uploading.value = false
  }
}

async function publishNow() {
  if (!uploadedId.value) {
    ElMessage.warning('请先上传视频')
    return
  }
  publishing.value = true
  try {
    await videoApi.publish(uploadedId.value)
    ElMessage.success('已提交审核')
    router.push('/creator/my-videos')
  } finally {
    publishing.value = false
  }
}

onMounted(() => {
  categoryApi.firstLevel().then((list) => { categories.value = list }).catch(() => {})
})
</script>

<template>
  <div class="sv-page">
    <div class="sv-page-header">
      <h2>发布视频</h2>
      <el-tag type="info">上传 → 转码 → 提交审核 → 发布</el-tag>
    </div>

    <div class="publish-grid">
      <div class="sv-card">
        <h3 class="section-title">1. 选择视频文件</h3>
        <el-upload
          ref="uploadRef"
          v-model:file-list="fileList"
          class="video-uploader"
          drag
          accept="video/*"
          :auto-upload="false"
          :limit="1"
          :on-change="handleChange"
          :on-exceed="handleExceed"
        >
          <div class="upload-hint">
            <div class="upload-icon">＋</div>
            <div>将视频拖到此处，或 <em>点击选择文件</em></div>
            <div class="sv-muted">支持 mp4 / mov / avi，单个文件最大 512MB</div>
          </div>
        </el-upload>

        <el-progress
          v-if="uploading || uploadedId"
          :percentage="percent"
          :status="uploadedId ? 'success' : undefined"
          class="upload-progress"
        />

        <el-button
          type="primary"
          :loading="uploading"
          :disabled="!selectedFile || !!uploadedId"
          class="upload-btn"
          @click="upload"
        >
          {{ uploadedId ? '已上传' : '上传到服务器' }}
        </el-button>
      </div>

      <div class="sv-card">
        <h3 class="section-title">2. 填写视频信息</h3>
        <el-form :model="form" label-width="80px">
          <el-form-item label="标题">
            <el-input v-model="form.title" maxlength="60" show-word-limit placeholder="给视频起个吸引人的标题" />
          </el-form-item>
          <el-form-item label="简介">
            <el-input v-model="form.description" type="textarea" :rows="4" maxlength="300" show-word-limit placeholder="介绍视频内容" />
          </el-form-item>
          <el-form-item label="分类">
            <el-select v-model="form.categoryId" placeholder="请选择分类" clearable style="width: 100%">
              <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
            </el-select>
          </el-form-item>
        </el-form>

        <el-alert
          v-if="uploadedId"
          title="视频已上传，系统正在进行转码。转码完成后点击下方按钮提交审核。"
          type="success"
          :closable="false"
          show-icon
          class="publish-tip"
        />
        <el-button
          type="success"
          :loading="publishing"
          :disabled="!uploadedId"
          class="publish-btn"
          @click="publishNow"
        >
          提交审核并发布
        </el-button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.publish-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}
.section-title { margin: 0 0 16px; font-size: 16px; font-weight: 600; }
.video-uploader :deep(.el-upload) { width: 100%; }
.upload-hint { padding: 36px 0; text-align: center; }
.upload-icon { font-size: 40px; color: var(--sv-primary); line-height: 1; }
.upload-hint em { color: var(--sv-primary); font-style: normal; }
.upload-hint .sv-muted { margin-top: 8px; font-size: 12px; }
.upload-progress { margin: 16px 0; }
.upload-btn, .publish-btn { width: 100%; margin-top: 12px; }
.publish-tip { margin-top: 12px; }
@media (max-width: 900px) { .publish-grid { grid-template-columns: 1fr; } }
</style>
