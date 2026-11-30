import { useState } from 'react'
import Taro, { useRouter } from '@tarojs/taro'
import { Text, View } from '@tarojs/components'
import { useAuth } from '../../hooks/useAuth'
import { navigateTo } from '../../utils/auth'
import './index.scss'

/** 登录页：wx.login 一键登录，登录成功后按 redirect 回跳 */
export default function LoginPage() {
  const router = useRouter()
  const { login, loading } = useAuth()
  const [agreed, setAgreed] = useState(false)

  const handleLogin = async () => {
    if (!agreed) {
      Taro.showToast({ title: '请先阅读并同意用户协议', icon: 'none' })
      return
    }
    const user = await login()
    if (!user) return

    const redirect = router.params.redirect
      ? decodeURIComponent(router.params.redirect as string)
      : ''
    setTimeout(() => {
      if (redirect) {
        navigateTo(redirect)
        return
      }
      Taro.navigateBack().catch(() => {
        Taro.switchTab({ url: '/pages/profile/index' }).catch(() => undefined)
      })
    }, 800)
  }

  return (
    <View className="login-page">
      <View className="login-brand">
        <View className="brand-logo">
          <Text className="brand-text">视</Text>
        </View>
        <Text className="brand-name">短视频</Text>
        <Text className="brand-slogan">记录生活，发现精彩</Text>
      </View>

      <View className="login-form">
        <View
          className={`login-btn ${loading || !agreed ? 'is-disabled' : ''}`}
          onClick={handleLogin}
        >
          <Text className="login-btn-text">{loading ? '登录中...' : '微信一键登录'}</Text>
        </View>

        <View className="agreement-row" onClick={() => setAgreed(!agreed)}>
          <View className={`checkbox ${agreed ? 'is-checked' : ''}`}>
            {agreed ? <Text className="check-mark">对</Text> : null}
          </View>
          <Text className="agreement-text">
            已阅读并同意
            <Text className="agreement-link">《用户协议》</Text>
            和
            <Text className="agreement-link">《隐私政策》</Text>
          </Text>
        </View>

        <Text className="login-tip">登录即表示授权获取你的公开信息（昵称、头像）</Text>
      </View>
    </View>
  )
}
