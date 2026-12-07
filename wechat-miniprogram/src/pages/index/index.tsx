import { useEffect, useState } from 'react'
import Taro, { useShareAppMessage, useShareTimeline } from '@tarojs/taro'
import { ScrollView, Swiper, SwiperItem, Text, View } from '@tarojs/components'
import CommentSheet from '../../components/CommentSheet'
import EmptyState from '../../components/EmptyState'
import VideoCard from '../../components/VideoCard'
import { collectVideo, likeVideo } from '../../api/interaction'
import { followUser } from '../../api/user'
import { useShare } from '../../hooks/useShare'
import { useFeedStore } from '../../store/feed'
import { navigateTo, requireLogin } from '../../utils/auth'
import type { FeedTabOption } from '../../api/video'
import type { VideoItem } from '../../types/api'
import './index.scss'

/** 首页：Tab 由服务端一级分类动态下发，支持左右滚动的沉浸式视频流 */
export default function IndexPage() {
  const { tabs, list, tab, currentIndex, loading, loadTabs, setTab, setCurrentIndex, loadFeed, patchVideo } =
    useFeedStore()
  const [commentVideo, setCommentVideo] = useState<VideoItem | null>(null)
  const current = list[currentIndex]

  const share = useShare(
    current
      ? {
          id: current.id,
          title: current.description || current.title,
          cover: current.cover,
          authorName: current.author.nickname
        }
      : undefined
  )
  useShareAppMessage(() => share.onShareAppMessage())
  useShareTimeline(() => share.onShareTimeline())

  useEffect(() => {
    loadTabs().then(() => loadFeed(true))
  }, []) // eslint-disable-line react-hooks/exhaustive-deps

  const handleLike = async (video: VideoItem, like: boolean) => {
    if (!requireLogin('/pages/index/index')) return
    patchVideo(video.id, { liked: like, likeCount: video.likeCount + (like ? 1 : -1) })
    try {
      await likeVideo(video.id, like)
    } catch (error) {
      patchVideo(video.id, { liked: video.liked, likeCount: video.likeCount })
      console.error('[index] 点赞失败', error)
    }
  }

  const handleCollect = async (video: VideoItem, collect: boolean) => {
    if (!requireLogin('/pages/index/index')) return
    patchVideo(video.id, {
      collected: collect,
      collectCount: video.collectCount + (collect ? 1 : -1)
    })
    try {
      await collectVideo(video.id, collect)
    } catch (error) {
      patchVideo(video.id, { collected: video.collected, collectCount: video.collectCount })
      console.error('[index] 收藏失败', error)
    }
  }

  const handleFollow = async (video: VideoItem, follow: boolean) => {
    if (!requireLogin('/pages/index/index')) return
    patchVideo(video.id, {
      author: { ...video.author, followed: follow, followers: video.author.followers + (follow ? 1 : -1) }
    })
    try {
      await followUser(video.author.id, follow)
    } catch (error) {
      patchVideo(video.id, { author: video.author })
      console.error('[index] 关注失败', error)
    }
  }

  const handleCommentSuccess = () => {
    if (commentVideo) {
      patchVideo(commentVideo.id, { commentCount: commentVideo.commentCount + 1 })
    }
  }

  const handleShare = (video: VideoItem) => {
    share.shareWeb()
    Taro.showToast({ title: '长按视频可分享给好友', icon: 'none' })
  }

  return (
    <View className="feed-page">
      <ScrollView className="feed-tabs" scrollX enableFlex showScrollbar={false}>
        {tabs.map((item: FeedTabOption) => (
          <Text
            key={item.key}
            className={`feed-tab ${tab === item.key ? 'is-active' : ''}`}
            onClick={() => setTab(item.key)}
          >
            {item.name}
          </Text>
        ))}
      </ScrollView>

      {list.length === 0 && !loading ? (
        <EmptyState
          title="暂无视频"
          description="下拉或点击按钮刷新内容"
          actionText="重新加载"
          onAction={() => loadFeed(true)}
        />
      ) : (
        <Swiper
          className="feed-swiper"
          vertical
          current={currentIndex}
          onChange={(e) => setCurrentIndex(e.detail.current)}
          onAnimationFinish={(e) => {
            const index = e.detail.current
            setCurrentIndex(index)
            if (index >= list.length - 2) loadFeed()
          }}
        >
          {list.map((video: VideoItem, index: number) => (
            <SwiperItem key={video.id}>
              <VideoCard
                video={video}
                active={index === currentIndex}
                onLike={handleLike}
                onCollect={handleCollect}
                onFollow={handleFollow}
                onComment={setCommentVideo}
                onShare={handleShare}
                onOpenDetail={(item) => navigateTo(`/pages/video-detail/index?id=${item.id}`)}
                onAuthorClick={(item) => navigateTo(`/pages/profile/index?id=${item.author.id}`)}
              />
            </SwiperItem>
          ))}
        </Swiper>
      )}

      <CommentSheet
        visible={Boolean(commentVideo)}
        videoId={commentVideo?.id || ''}
        onClose={() => setCommentVideo(null)}
        onCommentSuccess={handleCommentSuccess}
      />
    </View>
  )
}
