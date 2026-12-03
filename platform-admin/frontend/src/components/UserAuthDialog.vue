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
        await userStore.userLogin(loginForm)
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
    width="420px"
    :show-header="false"
    :close-on-click-modal="false"
    class="auth-dialog"
    destroy-on-close
    align-center
  >
    <button type="button" class="auth-close" aria-label="关闭" @click="visible = false">×</button>
    <div class="auth-shell">
      <div class="auth-brand">
        <span class="auth-logo">SV</span>
        <div class="auth-brand-text">
          <div class="auth-title">{{ mode === 'login' ? '欢迎回来' : '创建账号' }}</div>
          <div class="auth-subtitle">
            {{ mode === 'login' ? '登录你的短视频账号，继续发现精彩' : '加入短视频，开始记录与发现精彩' }}
          </div>
        </div>
      </div>

      <div class="auth-tabs">
        <button type="button" :class="{ active: mode === 'login' }" @click="switchMode('login')">登录</button>
        <button type="button" :class="{ active: mode === 'register' }" @click="switchMode('register')">注册</button>
      </div>

      <el-form
        v-if="mode === 'login'"
        ref="formRef"
        :model="loginForm"
        :rules="loginRules"
        label-position="top"
        class="auth-form"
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
        class="auth-form"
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
    </div>
  </el-dialog>
</template>

<style>
.auth-dialog.el-dialog {
  padding: 0;
  border: 1px solid #30303c;
  border-radius: 20px;
  background: linear-gradient(165deg, #1f1f29 0%, #141419 100%);
  box-shadow: 0 24px 70px rgba(0, 0, 0, 0.6);
  overflow: hidden;
}
.auth-dialog .el-dialog__header { display: none; }
.auth-dialog .el-dialog__body { padding: 0; }
.auth-shell {
  position: relative;
  padding: 30px 30px 26px;
  background:
    radial-gradient(420px 180px at 0% 0%, rgba(254, 44, 85, 0.14), transparent 65%),
    radial-gradient(320px 160px at 100% 0%, rgba(255, 122, 69, 0.08), transparent 60%);
}
.auth-close {
  position: absolute;
  top: 14px;
  right: 16px;
  z-index: 2;
  width: 28px;
  height: 28px;
  border: 0;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.06);
  color: #a8a8b4;
  font-size: 18px;
  line-height: 1;
  cursor: pointer;
}
.auth-close:hover {
  background: rgba(255, 255, 255, 0.12);
  color: #fff;
}
.auth-brand {
  display: flex;
  align-items: center;
  gap: 12px;
  padding-right: 32px;
}
.auth-logo {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 44px;
  height: 44px;
  border-radius: 12px;
  background: linear-gradient(135deg, #fe2c55, #ff7a45);
  color: #fff;
  font-size: 17px;
  font-weight: 800;
  box-shadow: 0 6px 18px rgba(254, 44, 85, 0.3);
}
.auth-title {
  color: #fff;
  font-size: 20px;
  font-weight: 700;
}
.auth-subtitle {
  margin-top: 3px;
  color: #8e8e9b;
  font-size: 12px;
}
.auth-tabs {
  display: flex;
  gap: 6px;
  margin: 22px 0 18px;
  padding: 4px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.04);
}
.auth-tabs button {
  flex: 1;
  padding: 9px 0;
  border: 0;
  border-radius: 9px;
  background: transparent;
  color: #9a9aa6;
  font-size: 14px;
  cursor: pointer;
  transition: background 0.2s ease, color 0.2s ease;
}
.auth-tabs button.active {
  background: linear-gradient(135deg, rgba(254, 44, 85, 0.22), rgba(255, 122, 69, 0.12));
  color: #fff;
  font-weight: 600;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.2);
}
.auth-form .el-form-item { margin-bottom: 18px; }
.auth-form .el-form-item__label {
  color: #a6a6b3 !important;
  font-weight: 500;
}
.auth-form .el-input__wrapper {
  background: rgba(255, 255, 255, 0.05) !important;
  box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.1) inset !important;
  border-radius: 10px;
  padding: 4px 12px;
}
.auth-form .el-input__wrapper:hover {
  box-shadow: 0 0 0 1px rgba(254, 44, 85, 0.4) inset !important;
}
.auth-form .el-input__wrapper.is-focus {
  background: rgba(255, 255, 255, 0.07) !important;
  box-shadow: 0 0 0 1px #fe2c55 inset !important;
}
.auth-form .el-input__inner { color: #f2f2f6; }
.auth-form .el-input__inner::placeholder { color: #6c6c7a; }
.auth-form .el-input__password { color: #a6a6b3; }
.auth-submit {
  width: 100%;
  margin-top: 4px;
  border: 0 !important;
  border-radius: 10px !important;
  background: linear-gradient(135deg, #fe2c55, #ff7a45) !important;
  box-shadow: 0 8px 22px rgba(254, 44, 85, 0.3);
  font-weight: 600;
}
.auth-submit:hover { opacity: 0.9; }
.auth-switch {
  margin-top: 18px;
  text-align: center;
  font-size: 13px;
  color: #8e8e9b;
}
.auth-switch button {
  border: 0;
  background: transparent;
  color: #ff6b88;
  cursor: pointer;
  padding: 0 4px;
  font-size: 13px;
  font-weight: 600;
}
.auth-switch button:hover { color: #ff8fa5; }
</style>
