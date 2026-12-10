<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { useUserStore } from '@/stores/user'
import type { LoginParams, RegisterParams } from '@/types'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : ''

const formRef = ref<FormInstance>()
const loading = ref(false)
const mode = ref<'login' | 'register'>('login')
const loginRole = ref<'user' | 'admin'>(redirect.startsWith('/admin') ? 'admin' : 'user')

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
      if (mode.value === 'register') {
        await userStore.register(registerForm)
        ElMessage.success('注册成功，已自动登录')
        router.push('/user/home')
        return
      }

      const result = loginRole.value === 'admin'
        ? await userStore.adminLogin(loginForm)
        : await userStore.userLogin(loginForm)
      const roles = result.userInfo.roles || []
      const isAdmin = roles.includes('ADMIN')
      const isCreator = roles.includes('CREATOR')
      const prefix = isAdmin ? '/admin' : isCreator ? '/creator' : '/user'
      const fallback = isAdmin ? '/admin/dashboard' : isCreator ? '/creator/overview' : '/user/home'
      const target = redirect && (redirect === prefix || redirect.startsWith(`${prefix}/`))
        ? redirect
        : fallback
      router.push(target)
      ElMessage.success('登录成功')
    } finally {
      loading.value = false
    }
  })
}
</script>

<template>
  <div class="login-page">
    <div class="login-intro">
      <div class="intro-logo">SV</div>
      <h1>短视频平台运营中心</h1>
      <p>管理端审核内容、洞察数据；创作者端上传发布、追踪表现；普通用户沉浸式浏览推荐视频。</p>
      <ul class="intro-points">
        <li>视频上传 · 转码 · 发布 · 审核全流程</li>
        <li>实时数据统计与创作者成长看板</li>
        <li>评论、点赞、收藏、关注一体化运营</li>
      </ul>
    </div>

    <div class="login-panel">
      <div class="login-card">
        <h2>{{ mode === 'login' ? '账号登录' : '创建账号' }}</h2>
        <p class="sv-muted">{{ mode === 'login' ? '请使用平台账号登录' : '注册普通用户账号，加入短视频' }}</p>

        <div class="login-tabs">
          <button type="button" :class="{ active: mode === 'login' }" @click="switchMode('login')">登录</button>
          <button type="button" :class="{ active: mode === 'register' }" @click="switchMode('register')">注册</button>
        </div>

        <el-form
          v-if="mode === 'login'"
          ref="formRef"
          :model="loginForm"
          :rules="loginRules"
          label-position="top"
          @keyup.enter="submit"
        >
          <div class="login-role">
            <el-radio-group v-model="loginRole">
              <el-radio-button value="user">普通用户 / 创作者</el-radio-button>
              <el-radio-button value="admin">管理员</el-radio-button>
            </el-radio-group>
          </div>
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
          <el-button type="primary" size="large" class="login-btn" :loading="loading" @click="submit">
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
          <el-button type="primary" size="large" class="login-btn" :loading="loading" @click="submit">
            注册并登录
          </el-button>
        </el-form>

        <div class="login-tip">管理员演示账号：admin / 123456；普通用户与创作者请注册或使用已分配账号</div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.login-page {
  display: flex;
  height: 100vh;
  background: #fff;
}
.login-intro {
  flex: 1;
  background: linear-gradient(135deg, #1d3f8c 0%, #409eff 100%);
  color: #fff;
  padding: 12vh 8%;
  display: flex;
  flex-direction: column;
  justify-content: center;
}
.intro-logo {
  width: 64px;
  height: 64px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.18);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26px;
  font-weight: 800;
  margin-bottom: 24px;
}
.login-intro h1 { font-size: 34px; margin: 0 0 16px; }
.login-intro p { font-size: 16px; opacity: 0.9; max-width: 460px; line-height: 1.8; }
.intro-points { margin-top: 24px; line-height: 2.2; opacity: 0.9; }
.login-panel {
  width: 480px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
}
.login-card { width: 100%; max-width: 360px; }
.login-card h2 { margin: 0 0 6px; font-size: 26px; }
.login-tabs {
  display: flex;
  gap: 6px;
  margin: 18px 0;
  padding: 4px;
  border-radius: 10px;
  background: var(--sv-bg);
}
.login-tabs button {
  flex: 1;
  padding: 8px 0;
  border: 0;
  border-radius: 8px;
  background: transparent;
  color: var(--sv-text-secondary);
  font-size: 14px;
  cursor: pointer;
  transition: background 0.2s ease, color 0.2s ease;
}
.login-tabs button.active {
  background: #fff;
  color: var(--sv-primary);
  font-weight: 600;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}
.login-role {
  margin-bottom: 16px;
}
.login-role :deep(.el-radio-group) {
  display: flex;
  width: 100%;
}
.login-role :deep(.el-radio-button) {
  flex: 1;
}
.login-role :deep(.el-radio-button__inner) {
  width: 100%;
}
.login-btn { width: 100%; margin-top: 8px; }
.login-tip { margin-top: 18px; font-size: 12px; color: #909399; text-align: center; }
@media (max-width: 900px) {
  .login-intro { display: none; }
  .login-panel { width: 100%; }
}
</style>
