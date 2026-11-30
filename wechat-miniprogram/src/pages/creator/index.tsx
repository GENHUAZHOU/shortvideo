import { useEffect, useState } from 'react'
import Taro from '@tarojs/taro'
import { Image, ScrollView, Text, View } from '@tarojs/components'
import EmptyState from '../../components/EmptyState'
import { requestSubscribe } from '../../api/interaction'
import { getCreatorStats, getCreatorWorks } from '../../api/user'
import { useAuth } from '../../hooks/useAuth'
import { SUBSCRIBE_TEMPLATE_IDS } from '../../utils/constants'
import { formatCount } from '../../utils/format'
import { navigateTo } from '../../utils/auth'
import type { CreatorStats, VideoItem } from '../../types/api'
import './index.scss'

/** 创作者中心：数据统计 + 作品管理 + 创作工具入口 */
export default function CreatorPage() {
  const { ensureLogin } = useAuth()
  const [stats, setStats] = useState<CreatorStats | null>(null)
  const [works, setWorks] = useState<VideoItem[]>([])
  const [subscribed, setSubscribed] = useState(false)

  useEffect(() => {
    ensureLogin()
    getCreatorStats()
      .then(setStats)
      .catch((error) => console.error('[creator] 统计加载失败', error))
    getCreatorWorks()
      .then((result) => setWorks(result.list))
      .catch((error) => console.error('[creator] 作品加载失败', error))
  }, []) // eslint-disable-line react-hooks/exhaustive-deps

  const openPublish = () => Taro.switchTab({ url: '/pages/publish/index' })

  const handleSubscribe = async () => {
    const ok = await requestSubscribe(SUBSCRIBE_TEMPLATE_IDS)
    setSubscribed(ok)
    Taro.showToast({ title: ok ? '订阅成功' : '未授权订阅', icon: 'none' })
  }

  return (
    <ScrollView scrollY className="creator-page">
      <View className="creator-hero">
        <Text className="hero-title">创作者中心</Text>
        <Text className="hero-sub">用数据记录你的每一步成长</Text>
      </View>

      <View className="stats-grid">
        {(
          [
            ['总播放', stats?.playCount],
            ['总获赞', stats?.likeCount],
            ['粉丝数', stats?.followerCount],
            ['作品数', stats?.workCount]
          ] as Array<[string, number | undefined]>
        ).map(([label, value]) => (
          <View key={label} className="stat-card">
            <Text className="stat-number">{formatCount(value || 0)}</Text>
            <Text className="stat-name">{label}</Text>
          </View>
        ))}
      </View>

      <View className="section-head">
        <Text className="section-title">创作工具</Text>
      </View>
      <View className="tool-grid">
        <View className="tool-item" onClick={openPublish}>
          <Text className="tool-icon">发</Text>
          <Text className="tool-label">发布视频</Text>
        </View>
        <View
          className="tool-item"
          onClick={() => Taro.showToast({ title: '数据看板开发中', icon: 'none' })}
        >
          <Text className="tool-icon">数</Text>
          <Text className="tool-label">数据看板</Text>
        </View>
        <View className="tool-item" onClick={handleSubscribe}>
          <Text className="tool-icon">信</Text>
          <Text className="tool-label">{subscribed ? '已订阅' : '消息订阅'}</Text>
        </View>
        <View
          className="tool-item"
          onClick={() => Taro.showToast({ title: '内容审核规则占位', icon: 'none' })}
        >
          <Text className="tool-icon">规</Text>
          <Text className="tool-label">创作规范</Text>
        </View>
      </View>

      <View className="section-head">
        <Text className="section-title">我的作品</Text>
        <Text className="section-more" onClick={openPublish}>
          去发布
        </Text>
      </View>
      {works.length ? (
        <View className="works-grid">
          {works.map((video) => (
            <View
              key={video.id}
              className="work-item"
              onClick={() => navigateTo(`/pages/video-detail/index?id=${video.id}`)}
            >
              <Image className="work-cover" src={video.cover} mode="aspectFill" />
              <Text className="work-title">{video.description || video.title}</Text>
              <Text className="work-stats">{formatCount(video.likeCount)} 赞 · {formatCount(video.commentCount)} 评</Text>
            </View>
          ))}
        </View>
      ) : (
        <EmptyState
          title="还没有作品"
          description="发布第一条视频，开启创作之旅"
          actionText="去发布"
          onAction={openPublish}
        />
      )}

      <View className="today-tip">
        <Text className="today-text">
          今日新增播放 {formatCount(stats?.todayPlayCount || 0)} · 新增点赞 {formatCount(stats?.todayLikeCount || 0)}
        </Text>
      </View>
    </ScrollView>
  )
}
