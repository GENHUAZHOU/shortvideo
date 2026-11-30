<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { categoryApi } from '@/api/category'
import type { Category } from '@/types'

const tree = ref<Category[]>([])
const flat = ref<Category[]>([])
const loading = ref(false)

const dialogVisible = ref(false)
const editing = ref(false)
const formRef = ref<FormInstance>()
const form = reactive({ id: undefined as number | undefined, name: '', parentId: 0, icon: '', sort: 0, status: 1 })
const rules: FormRules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }]
}
const dialogTitle = computed(() => (editing.value ? '编辑分类' : '新增分类'))

async function load() {
  loading.value = true
  try {
    const [t, f] = await Promise.all([categoryApi.tree(), categoryApi.list()])
    tree.value = t
    flat.value = f
  } finally {
    loading.value = false
  }
}

function openCreate(parentId = 0) {
  editing.value = false
  Object.assign(form, { id: undefined, name: '', parentId, icon: '', sort: 0, status: 1 })
  dialogVisible.value = true
}

function openEdit(row: Category) {
  editing.value = true
  Object.assign(form, {
    id: row.id, name: row.name, parentId: row.parentId,
    icon: row.icon || '', sort: row.sort, status: row.status
  })
  dialogVisible.value = true
}

async function save() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    const payload = { name: form.name, parentId: form.parentId, icon: form.icon, sort: form.sort, status: form.status }
    if (editing.value && form.id) {
      await categoryApi.update(form.id, payload)
    } else {
      await categoryApi.create(payload)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  })
}

function remove(row: Category) {
  ElMessageBox.confirm(`确认删除分类「${row.name}」吗？`, '提示', { type: 'warning' })
    .then(async () => {
      await categoryApi.remove(row.id)
      ElMessage.success('已删除')
      load()
    }).catch(() => {})
}

onMounted(() => load().catch(() => {}))
</script>

<template>
  <div class="sv-page">
    <div class="sv-page-header">
      <h2>分类与标签</h2>
      <el-button type="primary" @click="openCreate()">新增分类</el-button>
    </div>

    <div class="sv-card" v-loading="loading">
      <el-table
        :data="tree"
        row-key="id"
        :tree-props="{ children: 'children' }"
        default-expand-all
        stripe
        border
      >
        <el-table-column prop="name" label="分类名称" min-width="200" />
        <el-table-column label="图标" width="100">
          <template #default="{ row }">{{ row.icon || '-' }}</template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="90" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-if="row.parentId === 0" link type="success" @click="openCreate(row.id)">新增子类</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="480px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" placeholder="如：美食" />
        </el-form-item>
        <el-form-item label="上级分类">
          <el-select v-model="form.parentId" style="width: 100%">
            <el-option label="顶级分类" :value="0" />
            <el-option v-for="c in flat" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="图标">
          <el-input v-model="form.icon" placeholder="图标名称或地址" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>
