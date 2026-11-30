import { useState } from 'react'
import Taro from '@tarojs/taro'
import { Image, ScrollView, Text, View } from '@tarojs/components'
import EmptyState from '../../components/EmptyState'
import { formatRelativeTime } from '../../utils/format'
import { navigateTo } from '../../utils/auth'
import './index.scss'

interface MessageItem {
  id: string
  type: 'system' | 'interaction'
  title: string
  content: string
  time: string
  avatar: string
  unread: boolean
  link?: string
}

const INITIAL_MESSAGES: MessageItem[] = [
  {
    id: 'm1',
    type: 'interaction',
    title: '小美',
    content: '赞了你的视频「周末去海边」',
    time: '2026-11-26 10:12:00',
    avatar: '',
    unread: true,
    link: '/pages/video-detail/index?id=demo-1'
  },
  {
    id: 'm2',
    type: 'interaction',
    title: '阿杰',
    content: '关注了你',
    time: '2026-11-25 21:30:00',
    avatar: '',
    unread: true,
    link: '/pages/profile/index'
  },
  {
    id: 'm3',
    type: 'system',
    title: '平台通知',
    content: '你的视频已通过审核，快去看看吧',
    time: '2026-11-25 09:00:00',
    avatar: '',
    unread: false,
    link: '/pages/creator/index'
  },
  {
    id: 'm4',
    type: 'system',
    title: '创作小助手',
    content: '本周发布 3 条视频可获得流量激励',
    time: '2026-11-22 18:20:00',
    avatar: '',
    unread: false
  }
]

/** 消息页：系统通知 / 互动消息，支持标记已读 */
export default function MessagePage() {
  const [tab, setTab] = useState<'system' | 'interaction'>('interaction')
  const [messages, setMessages] = useState<MessageItem[]>(INITIAL_MESSAGES)

  const list = messages.filter((item) => item.type === tab)
  const unreadCount = messages.filter((item) => item.unread).length

  const openMessage = (item: MessageItem) => {
    setMessages((prev) => prev.map((m) => (m.id === item.id ? { ...m, unread: false } : m)))
    if (item.link) navigateTo(item.link)
    else Taro.showToast({ title: item.content, icon: 'none' })
  }

  const markAllRead = () => {
    setMessages((prev) => prev.map((m) => ({ ...m, unread: false })))
    Taro.showToast({ title: '已全部标为已读', icon: 'success' })
  }

  return (
    <ScrollView scrollY className="message-page">
      <View className="message-header">
        <Text className="message-title">消息</Text>
        {unreadCount > 0 ? (
          <Text className="mark-read" onClick={markAllRead}>
            全部已读
          </Text>
        ) : null}
      </View>

      <View className="message-tabs">
        {(
          [
            ['interaction', '互动消息'],
            ['system', '系统通知']
          ] as const
        ).map(([key, label]) => (
          <View
            key={key}
            className={`message-tab ${tab === key ? 'is-active' : ''}`}
            onClick={() => setTab(key)}
          >
            <Text className="message-tab-text">{label}</Text>
            {key === 'interaction' && messages.some((m) => m.type === key && m.unread) ? (
              <View className="unread-dot" />
            ) : null}
          </View>
        ))}
      </View>

      {list.length === 0 ? (
        <EmptyState icon="信" title="暂无消息" description="有新的互动会第一时间通知你" />
      ) : (
        list.map((item) => (
          <View key={item.id} className="message-row" onClick={() => openMessage(item)}>
            <Image className="message-avatar" src={item.avatar} />
            <View className="message-body">
              <View className="message-line">
                <Text className="message-name">{item.title}</Text>
                <Text className="message-time">{formatRelativeTime(item.time)}</Text>
              </View>
              <Text className="message-content">{item.content}</Text>
            </View>
            {item.unread ? <View className="unread-badge" /> : null}
          </View>
        ))
      )}
    </ScrollView>
  )
}
