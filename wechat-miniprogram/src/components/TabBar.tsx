import Taro from '@tarojs/taro'
import { Text, View } from '@tarojs/components'
import { TAB_BAR_PAGES } from '../utils/constants'

/**
 * 自定义 TabBar 占位组件（骨架实现）。
 * 当前 app.config.ts 使用小程序原生 tabBar；如需自定义外观，
 * 可在 app.config.ts 将 tabBar.custom 设为 true 并接入本组件。
 */
export interface TabItem {
  pagePath: string
  text: string
}

const DEFAULT_TABS: TabItem[] = [
  { pagePath: '/pages/index/index', text: '首页' },
  { pagePath: '/pages/discover/index', text: '发现' },
  { pagePath: '/pages/publish/index', text: '发布' },
  { pagePath: '/pages/message/index', text: '消息' },
  { pagePath: '/pages/profile/index', text: '我' }
]

interface TabBarProps {
  current: string
  tabs?: TabItem[]
}

export default function TabBar({ current, tabs = DEFAULT_TABS }: TabBarProps) {
  const switchTo = (pagePath: string) => {
    if (pagePath === current) return
    if (TAB_BAR_PAGES.includes(pagePath)) {
      Taro.switchTab({ url: pagePath }).catch(() => undefined)
    } else {
      Taro.navigateTo({ url: pagePath }).catch(() => undefined)
    }
  }

  return (
    <View
      style={{
        position: 'fixed',
        left: 0,
        right: 0,
        bottom: 0,
        height: 56,
        display: 'flex',
        backgroundColor: '#121212',
        borderTop: '1px solid rgba(255,255,255,0.08)'
      }}
    >
      {tabs.map((tab) => {
        const active = tab.pagePath === current
        return (
          <View
            key={tab.pagePath}
            onClick={() => switchTo(tab.pagePath)}
            style={{
              flex: 1,
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center'
            }}
          >
            <Text style={{ color: active ? '#fe2c55' : '#8a8a8a', fontSize: 13 }}>
              {tab.text}
            </Text>
          </View>
        )
      })}
    </View>
  )
}
