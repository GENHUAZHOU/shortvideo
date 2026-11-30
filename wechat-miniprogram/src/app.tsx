import { PropsWithChildren, useEffect } from 'react'
import Taro, { useLaunch } from '@tarojs/taro'
import { ConfigProvider } from '@nutui/nutui-react-taro'
import '@nutui/nutui-react-taro/dist/style.css'
import './app.scss'
import { useUserStore } from './store/user'
import { getToken } from './utils/auth'

function App({ children }: PropsWithChildren) {
  // 小程序启动：恢复登录态、采集系统信息
  useLaunch(() => {
    const token = getToken()
    if (token) {
      useUserStore.getState().setToken(token)
      useUserStore.getState().fetchProfile().catch(() => {
        // token 失效时清理，交由拦截器统一跳转登录
        useUserStore.getState().logout()
      })
    }
    try {
      const info = Taro.getSystemInfoSync()
      useUserStore.getState().setSystemInfo({
        platform: info.platform,
        statusBarHeight: info.statusBarHeight || 20,
        windowHeight: info.windowHeight
      })
    } catch (error) {
      console.warn('[app] 获取系统信息失败', error)
    }
  })

  // H5 环境下根据系统主题切换外观
  useEffect(() => {
    if (process.env.TARO_ENV === 'h5') {
      document.documentElement.dataset.theme = 'light'
    }
  }, [])

  return <ConfigProvider theme="light">{children}</ConfigProvider>
}

export default App
