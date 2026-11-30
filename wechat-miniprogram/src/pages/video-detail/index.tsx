import { useEffect, useState } from 'react'
import Taro, { useRouter, useShareAppMessage, useShareTimeline } from '@tarojs/taro'
import { Image, Text, Video, View } from '@tarojs/components'
import CommentSheet from '../../components/CommentSheet'
import EmptyState from '../../components/EmptyState'
import { collectVideo, likeVideo, requestSubscribe } from '../../api/interaction'
import { followUser } from '../../api/user'
import { getVideoDetail } from '../../api/video'
import { useShare } from '../../hooks/useShare'
import { SUBSCRIBE_TEMPLATE_IDS } from '../../utils/constants'
import { formatCount, formatRelativeTime } from '../../utils/format'
import { navigateTo, requireLogin } from '../../utils/auth'
import type { VideoItem } from '../../types/api'
import './index.scss'

/** 视频详情页：播放 + 点赞/评论/收藏/分享 + 订阅消息 */
export default function VideoDetailPage() {
  const router = useRouter()
  const videoId = (router.params.id as string) || ''
  const [video, setVideo] = useState<VideoItem | null>(null)
  const [commentsOpen, setCommentsOpen] = useState(false)
  const [subscribed, setSubscribed] = useState(false)

  const share = useShare(
    video
      ? {
          id: video.id,
          title: video.description || video.title,
          cover: video.cover,
          authorName: video.author.nickname
        }
      : undefined
  )
  useShareAppMessage(() => share.onShareAppMessage())
  useShareTimeline(() => share.onShareTimeline())

  useEffect(() => {
    if (!videoId) return
    getVideoDetail(videoId)
      .then(setVideo)
      .catch((error) => console.error('[detail] 加载失败', error))
  }, [videoId])

  const patch = (next: Partial<VideoItem>) => setVideo((prev) => (prev ? { ...prev, ...next } : prev))

  const handleLike = async () => {
    if (!video || !requireLogin(`/pages/video-detail/index?id=${video.id}`)) return
    const like = !video.liked
    patch({ liked: like, likeCount: video.likeCount + (like ? 1 : -1) })
    try {
      await likeVideo(video.id, like)
    } catch (error) {
      patch({ liked: video.liked, likeCount: video.likeCount })
      console.error('[detail] 点赞失败', error)
    }
  }

  const handleCollect = async () => {
    if (!video || !requireLogin(`/pages/video-detail/index?id=${video.id}`)) return
    const collect = !video.collected
    patch({ collected: collect, collectCount: video.collectCount + (collect ? 1 : -1) })
    try {
      await collectVideo(video.id, collect)
    } catch (error) {
      patch({ collected: video.collected, collectCount: video.collectCount })
      console.error('[detail] 收藏失败', error)
    }
  }

  const handleFollow = async () => {
    if (!video || !requireLogin()) return
    const follow = !video.author.followed
    patch({
      author: {
        ...video.author,
        followed: follow,
        followers: video.author.followers + (follow ? 1 : -1)
      }
    })
    try {
      await followUser(video.author.id, follow)
    } catch (error) {
      patch({ author: video.author })
      console.error('[detail] 关注失败', error)
    }
  }

  const handleSubscribe = async () => {
    const ok = await requestSubscribe(SUBSCRIBE_TEMPLATE_IDS)
    setSubscribed(ok)
    Taro.showToast({ title: ok ? '订阅成功' : '已取消或未授权', icon: 'none' })
  }

  if (!video) {
    return (
      <View className="detail-page">
        <EmptyState
          title={videoId ? '视频加载中或已下架' : '缺少视频参数'}
          description="返回首页查看更多精彩内容"
          actionText="返回首页"
          onAction={() => Taro.switchTab({ url: '/pages/index/index' })}
        />
      </View>
    )
  }

  return (
    <View className="detail-page">
      <Video
        id="detail-video"
        src={video.playUrl}
        poster={video.cover}
        autoplay
        loop
        controls
        className="detail-video"
      />

      <View className="detail-back" onClick={() => Taro.navigateBack()}>
        <Text className="back-icon">‹</Text>
      </View>

      <View className="detail-panel">
        <View className="author-row">
          <Image
            className="author-avatar"
            src={video.author.avatar}
            onClick={() => navigateTo(`/pages/profile/index?id=${video.author.id}`)}
          />
          <View className="author-info">
            <Text className="author-name">{video.author.nickname}</Text>
            <Text className="author-time">{formatRelativeTime(video.createdAt)}</Text>
          </View>
          <View className="follow-btn" onClick={handleFollow}>
            <Text className="follow-text">{video.author.followed ? '已关注' : '+ 关注'}</Text>
          </View>
        </View>

        <Text className="video-desc">{video.description || video.title}</Text>
        <View className="tag-row">
          {video.tags.map((tag) => (
            <Text key={tag} className="tag">
              #{tag}
            </Text>
          ))}
        </View>

        <View className="detail-actions">
          <View className="detail-action" onClick={handleLike}>
            <Text className={video.liked ? 'action-icon is-liked' : 'action-icon'}>赞</Text>
            <Text className="action-label">{formatCount(video.likeCount)}</Text>
          </View>
          <View className="detail-action" onClick={() => setCommentsOpen(true)}>
            <Text className="action-icon">评</Text>
            <Text className="action-label">{formatCount(video.commentCount)}</Text>
          </View>
          <View className="detail-action" onClick={handleCollect}>
            <Text className={video.collected ? 'action-icon is-collected' : 'action-icon'}>藏</Text>
            <Text className="action-label">{formatCount(video.collectCount)}</Text>
          </View>
          <View className="detail-action" onClick={share.shareWeb}>
            <Text className="action-icon">享</Text>
            <Text className="action-label">{formatCount(video.shareCount)}</Text>
          </View>
        </View>

        <View className="subscribe-row" onClick={handleSubscribe}>
          <Text className="subscribe-text">
            {subscribed ? '已订阅更新通知' : '订阅作者更新通知'}
          </Text>
        </View>
      </View>

      <CommentSheet
        visible={commentsOpen}
        videoId={video.id}
        onClose={() => setCommentsOpen(false)}
        onCommentSuccess={() => patch({ commentCount: video.commentCount + 1 })}
      />
    </View>
  )
}
