<script setup lang="ts">
import { reactive, ref, watch } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { useUserStore } from '@/stores/user'
import type { LoginParams, RegisterParams } from '@/types'

const visible = defineModel<boolean>('visible', { default: false })

const userStore = useUserStore()
const mode = ref<'login' | 'register'>('login')
const loading = ref(false)
const formRef = ref<FormInstance>()

const loginForm = reactive<LoginParams>({ username: '', password: '' })
const registerForm = reactive<RegisterParams>({ username: '', password: '', nickname: '' })

const loginRules: FormRules<LoginParams> = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}
const registerRules: FormRules<RegisterParams> = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 64, message: '长度需在 3-64 位之间', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 64, message: '长度需在 6-64 位之间', trigger: 'blur' }
  ]
}

watch(visible, (open) => {
  if (open) mode.value = 'login'
})

function switchMode(next: 'login' | 'register') {
  mode.value = next
  formRef.value?.clearValidate()
}

async function submit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      if (mode.value === 'login') {
        await userStore.login(loginForm)
        ElMessage.success('登录成功')
      } else {
        await userStore.register(registerForm)
        ElMessage.success('注册成功，已自动登录')
      }
      visible.value = false
    } finally {
      loading.value = false
    }
  })
}
</script>

<template>
  <el-dialog
    v-model="visible"
    :title="mode === 'login' ? '用户登录' : '注册新账号'"
    width="420px"
    :close-on-click-modal="false"
    class="auth-dialog"
    destroy-on-close
  >
    <el-form
      v-if="mode === 'login'"
      ref="formRef"
      :model="loginForm"
      :rules="loginRules"
      label-position="top"
      @keyup.enter="submit"
    >
      <el-form-item label="用户名" prop="username">
        <el-input v-model="loginForm.username" placeholder="请输入用户名" size="large" autocomplete="username" />
      </el-form-item>
      <el-form-item label="密码" prop="password">
        <el-input
          v-model="loginForm.password"
          type="password"
          placeholder="请输入密码"
          size="large"
          show-password
          autocomplete="current-password"
        />
      </el-form-item>
      <el-button type="primary" size="large" class="auth-submit" :loading="loading" @click="submit">
        登录
      </el-button>
    </el-form>

    <el-form
      v-else
      ref="formRef"
      :model="registerForm"
      :rules="registerRules"
      label-position="top"
      @keyup.enter="submit"
    >
      <el-form-item label="用户名" prop="username">
        <el-input v-model="registerForm.username" placeholder="请输入用户名" size="large" autocomplete="username" />
      </el-form-item>
      <el-form-item label="昵称" prop="nickname">
        <el-input v-model="registerForm.nickname" placeholder="选填，默认为用户名" size="large" />
      </el-form-item>
      <el-form-item label="密码" prop="password">
        <el-input
          v-model="registerForm.password"
          type="password"
          placeholder="请输入密码（至少 6 位）"
          size="large"
          show-password
          autocomplete="new-password"
        />
      </el-form-item>
      <el-button type="primary" size="large" class="auth-submit" :loading="loading" @click="submit">
        注册并登录
      </el-button>
    </el-form>

    <div class="auth-switch">
      <span>{{ mode === 'login' ? '还没有账号？' : '已有账号？' }}</span>
      <button type="button" @click="switchMode(mode === 'login' ? 'register' : 'login')">
        {{ mode === 'login' ? '立即注册' : '返回登录' }}
      </button>
    </div>
  </el-dialog>
</template>

<style scoped>
.auth-submit {
  width: 100%;
  margin-top: 4px;
}
.auth-switch {
  margin-top: 18px;
  text-align: center;
  font-size: 13px;
  color: #909399;
}
.auth-switch button {
  border: 0;
  background: transparent;
  color: var(--sv-primary);
  cursor: pointer;
  padding: 0 4px;
  font-size: 13px;
}
</style>
