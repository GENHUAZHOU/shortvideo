<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { systemApi } from '@/api/system'
import type { SystemConfig } from '@/types'

const rows = ref<SystemConfig[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const editing = ref(false)
const formRef = ref<FormInstance>()
const form = reactive({ key: '', value: '', remark: '' })
const rules: FormRules = {
  key: [{ required: true, message: '请输入配置键', trigger: 'blur' }],
  value: [{ required: true, message: '请输入配置值', trigger: 'blur' }]
}

async function load() {
  loading.value = true
  try {
    rows.value = await systemApi.list()
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editing.value = false
  Object.assign(form, { key: '', value: '', remark: '' })
  dialogVisible.value = true
}

function openEdit(row: SystemConfig) {
  editing.value = true
  Object.assign(form, { key: row.configKey, value: row.configValue || '', remark: row.remark || '' })
  dialogVisible.value = true
}

async function save() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    await systemApi.save(form.key, form.value, form.remark)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  })
}

function remove(key: string) {
  ElMessageBox.confirm(`确认删除配置「${key}」吗？`, '提示', { type: 'warning' })
    .then(async () => {
      await systemApi.remove(key)
      ElMessage.success('已删除')
      load()
    }).catch(() => {})
}

onMounted(() => load().catch(() => {}))
</script>

<template>
  <div class="sv-page">
    <div class="sv-page-header">
      <h2>系统配置</h2>
      <el-button type="primary" @click="openCreate">新增配置</el-button>
    </div>

    <div class="sv-card" v-loading="loading">
      <el-alert
        title="配置以 KV 形式存储，可用于审核阈值、推荐权重、站内公告等动态参数。"
        type="info"
        :closable="false"
        show-icon
        class="config-tip"
      />
      <el-table :data="rows" stripe border>
        <el-table-column prop="configKey" label="配置键" min-width="180" />
        <el-table-column prop="configValue" label="配置值" min-width="260" show-overflow-tooltip />
        <el-table-column prop="remark" label="说明" min-width="200" show-overflow-tooltip />
        <el-table-column prop="updatedAt" label="更新时间" min-width="170" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row.configKey)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑配置' : '新增配置'" width="500px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="配置键" prop="key">
          <el-input v-model="form.key" :disabled="editing" placeholder="如：audit.auto_pass" />
        </el-form-item>
        <el-form-item label="配置值" prop="value">
          <el-input v-model="form.value" type="textarea" :rows="3" placeholder="配置内容" />
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="form.remark" placeholder="用途说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.config-tip { margin-bottom: 16px; }
</style>
