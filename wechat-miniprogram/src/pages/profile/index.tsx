import { useCallback, useEffect, useState } from 'react'
import Taro, { useRouter } from '@tarojs/taro'
import { Image, ScrollView, Text, View } from '@tarojs/components'
import EmptyState from '../../components/EmptyState'
import {
  followUser,
  getFollowList,
  getUserLikedVideos,
  getUserProfile,
  getUserWorks,
  getMyProfile
} from '../../api/user'
import { useAuth } from '../../hooks/useAuth'
import { formatCount } from '../../utils/format'
import { navigateTo } from '../../utils/auth'
import type { UserProfile, VideoItem } from '../../types/api'
import './index.scss'

type ProfileTab = 'works' | 'liked' | 'followers' | 'followings'

const TABS: Array<[ProfileTab, string]> = [
  ['works', '作品'],
  ['liked', '喜欢'],
  ['followings', '关注'],
  ['followers', '粉丝']
]

/** 个人主页：资料头 + 四 Tab 内容 + 创作者中心入口 */
export default function ProfilePage() {
  const router = useRouter()
  const targetId = router.params.id as string | undefined
  const { isLogged, profile: myProfile } = useAuth()
  const [user, setUser] = useState<UserProfile | null>(null)
  const [tab, setTab] = useState<ProfileTab>('works')
  const [videos, setVideos] = useState<VideoItem[]>([])
  const [users, setUsers] = useState<UserProfile[]>([])
  const [loading, setLoading] = useState(false)

  const loadProfile = useCallback(async () => {
    try {
      const result = targetId ? await getUserProfile(targetId) : await getMyProfile()
      setUser(result)
    } catch (error) {
      console.error('[profile] 资料加载失败', error)
    }
  }, [targetId])

  useEffect(() => {
    loadProfile()
  }, [loadProfile, myProfile])

  const loadContent = useCallback(
    async (nextTab: ProfileTab) => {
      const userId = user?.id
      if (!userId) return
      setLoading(true)
      try {
        if (nextTab === 'works') {
          const result = await getUserWorks(userId)
          setVideos(result.list)
          setUsers([])
        } else if (nextTab === 'liked') {
          const result = await getUserLikedVideos(userId)
          setVideos(result.list)
          setUsers([])
        } else {
          const result = await getFollowList(userId, nextTab as 'followers' | 'followings')
          setUsers(result.list)
          setVideos([])
        }
      } catch (error) {
        console.error('[profile] 内容加载失败', error)
      } finally {
        setLoading(false)
      }
    },
    [user]
  )

  useEffect(() => {
    loadContent(tab)
  }, [tab, user, loadContent])

  const handleFollow = async (target: UserProfile) => {
    if (!isLogged) {
      navigateTo('/pages/login/index')
      return
    }
    setUsers((prev) =>
      prev.map((u) =>
        u.id === target.id
          ? { ...u, followed: !u.followed, followers: u.followers + (u.followed ? -1 : 1) }
          : u
      )
    )
    try {
      await followUser(target.id, !target.followed)
    } catch (error) {
      setUsers((prev) => prev.map((u) => (u.id === target.id ? target : u)))
      console.error('[profile] 关注失败', error)
    }
  }

  return (
    <ScrollView scrollY className="profile-page">
      {!isLogged && !targetId ? (
        <EmptyState
          icon="登"
          title="登录后查看个人主页"
          description="登录后可以发布作品、点赞和关注"
          actionText="立即登录"
          onAction={() => navigateTo('/pages/login/index')}
        />
      ) : (
        <>
          <View className="profile-header">
            <Image className="profile-avatar" src={user?.avatar || ''} />
            <View className="profile-main">
              <Text className="profile-name">{user?.nickname || '加载中...'}</Text>
              <Text className="profile-id">抖音号：{user?.id || '--'}</Text>
              <Text className="profile-sign">{user?.signature || '这个人很懒，什么都没写'}</Text>
            </View>
            <View
              className="creator-entry"
              onClick={() => navigateTo('/pages/creator/index')}
            >
              <Text className="creator-text">创作者中心</Text>
            </View>
          </View>

          <View className="stats-row">
            {(
              [
                ['作品', user?.works],
                ['喜欢', user?.likes],
                ['关注', user?.followings],
                ['粉丝', user?.followers]
              ] as Array<[string, number | undefined]>
            ).map(([label, value]) => (
              <View key={label} className="stat-item">
                <Text className="stat-value">{formatCount(value || 0)}</Text>
                <Text className="stat-label">{label}</Text>
              </View>
            ))}
          </View>

          {user && !targetId ? (
            <View className="profile-actions">
              <View className="profile-action" onClick={() => Taro.showToast({ title: '编辑资料功能占位', icon: 'none' })}>
                <Text className="profile-action-text">编辑资料</Text>
              </View>
              <View className="profile-action" onClick={() => Taro.showToast({ title: '设置功能占位', icon: 'none' })}>
                <Text className="profile-action-text">设置</Text>
              </View>
            </View>
          ) : null}

          <View className="profile-tabs">
            {TABS.map(([key, label]) => (
              <View
                key={key}
                className={`profile-tab ${tab === key ? 'is-active' : ''}`}
                onClick={() => setTab(key)}
              >
                <Text className="profile-tab-text">{label}</Text>
              </View>
            ))}
          </View>

          {loading ? (
            <View className="loading-tip">
              <Text className="loading-text">加载中...</Text>
            </View>
          ) : videos.length || users.length ? (
            <View className="content-grid">
              {videos.map((video) => (
                <View
                  key={video.id}
                  className="grid-item"
                  onClick={() => navigateTo(`/pages/video-detail/index?id=${video.id}`)}
                >
                  <Image className="grid-cover" src={video.cover} mode="aspectFill" />
                  <Text className="grid-count">{formatCount(video.likeCount)} 赞</Text>
                </View>
              ))}
              {users.map((item) => (
                <View key={item.id} className="user-row">
                  <Image className="user-avatar" src={item.avatar} />
                  <View className="user-meta">
                    <Text className="user-name">{item.nickname}</Text>
                    <Text className="user-desc">{formatCount(item.followers)} 粉丝</Text>
                  </View>
                  <View className="user-follow" onClick={() => handleFollow(item)}>
                    <Text className="user-follow-text">{item.followed ? '已关注' : '关注'}</Text>
                  </View>
                </View>
              ))}
            </View>
          ) : (
            <EmptyState title="这里还没有内容" description="换个标签看看或发布第一个作品" />
          )}
        </>
      )}
    </ScrollView>
  )
}
