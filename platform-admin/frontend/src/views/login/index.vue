<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { useUserStore } from '@/stores/user'
import type { LoginParams } from '@/types'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref<FormInstance>()
const loading = ref(false)
const form = reactive<LoginParams>({ username: 'admin', password: '123456' })

const rules: FormRules<LoginParams> = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function submit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const result = await userStore.adminLogin(form)
      const roles = result.userInfo.roles || []
      const isAdmin = roles.includes('ADMIN')
      const isCreator = roles.includes('CREATOR')
      if (!isAdmin && !isCreator) {
        await userStore.logout()
        ElMessage.error('账号或密码错误')
        return
      }
      const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : ''
      const allowedPrefix = isAdmin ? '/admin' : '/creator'
      const target = redirect === allowedPrefix || redirect.startsWith(`${allowedPrefix}/`)
        ? redirect
        : isAdmin ? '/admin/dashboard' : '/creator/overview'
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
        <h2>账号登录</h2>
        <p class="sv-muted">请使用平台分配的账号登录</p>
        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @keyup.enter="submit">
          <el-form-item label="用户名" prop="username">
            <el-input v-model="form.username" placeholder="请输入用户名" size="large" autocomplete="username" />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input
              v-model="form.password"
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
        <div class="login-tip">演示账号：admin / creator，密码均为 123456</div>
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
.login-btn { width: 100%; margin-top: 8px; }
.login-tip { margin-top: 18px; font-size: 12px; color: #909399; text-align: center; }
@media (max-width: 900px) {
  .login-intro { display: none; }
  .login-panel { width: 100%; }
}
</style>
