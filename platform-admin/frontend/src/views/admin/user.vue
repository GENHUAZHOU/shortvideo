<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { userApi } from '@/api/user'
import type { UserVO } from '@/types'

const loading = ref(false)
const rows = ref<UserVO[]>([])
const total = ref(0)
const query = reactive({ keyword: '', status: undefined as number | undefined, current: 1, size: 10 })

const dialogVisible = ref(false)
const editing = ref(false)
const formRef = ref<FormInstance>()
const form = reactive<{
  id?: number
  username: string
  nickname: string
  phone: string
  email: string
  roles: string[]
  status: number
  password?: string
}>({
  username: '', nickname: '', phone: '', email: '', roles: ['CREATOR'], status: 1, password: ''
})

const dialogTitle = computed(() => (editing.value ? '编辑用户' : '新增用户'))
const rules: FormRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  roles: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

async function load() {
  loading.value = true
  try {
    const res = await userApi.page({
      current: query.current,
      size: query.size,
      keyword: query.keyword || undefined,
      status: query.status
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

function openCreate() {
  editing.value = false
  Object.assign(form, {
    id: undefined, username: '', nickname: '', phone: '', email: '',
    roles: ['CREATOR'], status: 1, password: '123456'
  })
  dialogVisible.value = true
}

function openEdit(row: UserVO) {
  editing.value = true
  Object.assign(form, {
    id: row.id,
    username: row.username,
    nickname: row.nickname || '',
    phone: row.phone || '',
    email: row.email || '',
    roles: row.roles || [],
    status: row.status,
    password: undefined
  })
  dialogVisible.value = true
}

async function save() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    const payload = {
      username: form.username,
      nickname: form.nickname,
      phone: form.phone,
      email: form.email,
      role: form.roles.join(','),
      status: form.status,
      ...(form.password ? { password: form.password } : {})
    }
    if (editing.value && form.id) {
      await userApi.update(form.id, payload)
    } else {
      await userApi.create(payload)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  })
}

async function toggleStatus(row: UserVO, value: number) {
  await userApi.updateStatus(row.id, value)
  ElMessage.success(value === 1 ? '已启用' : '已禁用')
}

function resetPassword(row: UserVO) {
  ElMessageBox.prompt('请输入新密码', `重置 ${row.username} 的密码`, {
    inputPlaceholder: '至少 6 位',
    inputValidator: (v: string) => (v && v.length >= 6) || '密码至少 6 位',
    confirmButtonText: '确认重置',
    cancelButtonText: '取消'
  }).then(async ({ value }) => {
    await userApi.resetPassword(row.id, value)
    ElMessage.success('密码已重置')
  }).catch(() => {})
}

function removeUser(row: UserVO) {
  ElMessageBox.confirm(`确认删除用户 ${row.username} 吗？`, '提示', { type: 'warning' })
    .then(async () => {
      await userApi.remove(row.id)
      ElMessage.success('已删除')
      load()
    }).catch(() => {})
}

onMounted(() => load().catch(() => {}))
</script>

<template>
  <div class="sv-page">
    <div class="sv-page-header">
      <h2>用户管理</h2>
      <el-button type="primary" @click="openCreate">新增用户</el-button>
    </div>

    <div class="sv-card">
      <div class="sv-toolbar">
        <el-input v-model="query.keyword" placeholder="用户名 / 昵称" clearable style="width: 220px" @keyup.enter="search" />
        <el-select v-model="query.status" placeholder="账号状态" clearable style="width: 140px">
          <el-option label="正常" :value="1" />
          <el-option label="禁用" :value="0" />
        </el-select>
        <el-button type="primary" @click="search">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </div>

      <el-table :data="rows" v-loading="loading" stripe border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" min-width="120" />
        <el-table-column prop="nickname" label="昵称" min-width="120" />
        <el-table-column prop="phone" label="手机号" min-width="130" />
        <el-table-column label="角色" min-width="160">
          <template #default="{ row }">
            <el-tag v-for="role in row.roles" :key="role" size="small" class="role-tag">
              {{ role === 'ADMIN' ? '管理员' : role === 'CREATOR' ? '创作者' : '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-switch
              :model-value="row.status === 1"
              @change="(v) => toggleStatus(row, v ? 1 : 0)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="注册时间" min-width="170" />
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="warning" @click="resetPassword(row)">重置密码</el-button>
            <el-button link type="danger" @click="removeUser(row)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="520px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" :disabled="editing" placeholder="登录账号" />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" placeholder="显示名称" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" placeholder="手机号" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" placeholder="邮箱" />
        </el-form-item>
        <el-form-item label="角色" prop="roles">
          <el-select v-model="form.roles" multiple placeholder="请选择角色" style="width: 100%">
            <el-option label="管理员" value="ADMIN" />
            <el-option label="创作者" value="CREATOR" />
            <el-option label="普通用户" value="USER" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">正常</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="!editing" label="初始密码">
          <el-input v-model="form.password" placeholder="默认 123456" />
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
.role-tag { margin-right: 4px; }
</style>
