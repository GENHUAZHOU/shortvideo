import { useEffect, useState } from 'react'
import Taro from '@tarojs/taro'
import { Image, Text, Video, View } from '@tarojs/components'
import type { VideoItem } from '../types/api'
import { formatCount } from '../utils/format'
import InteractionBar from './InteractionBar'

interface VideoCardProps {
  video: VideoItem
  active?: boolean
  showInteraction?: boolean
  onLike?: (video: VideoItem, like: boolean) => void
  onCollect?: (video: VideoItem, collect: boolean) => void
  onFollow?: (video: VideoItem, follow: boolean) => void
  onComment?: (video: VideoItem) => void
  onShare?: (video: VideoItem) => void
  onOpenDetail?: (video: VideoItem) => void
  onAuthorClick?: (video: VideoItem) => void
}

/** 单条沉浸式视频卡片：播放控制 + 作者信息 + 右侧互动栏 */
export default function VideoCard({
  video,
  active = false,
  showInteraction = true,
  onLike,
  onCollect,
  onFollow,
  onComment,
  onShare,
  onOpenDetail,
  onAuthorClick
}: VideoCardProps) {
  const [playing, setPlaying] = useState(active)

  useEffect(() => {
    setPlaying(active)
  }, [active])

  const togglePlay = () => {
    try {
      const context = Taro.createVideoContext(`video-${video.id}`)
      if (playing) context.pause()
      else context.play()
    } catch (error) {
      console.warn('[VideoCard] 播放控制不可用', error)
    }
    setPlaying(!playing)
  }

  return (
    <View
      style={{
        position: 'relative',
        width: '100%',
        height: '100vh',
        backgroundColor: '#000',
        overflow: 'hidden'
      }}
    >
      <Video
        id={`video-${video.id}`}
        src={video.playUrl}
        poster={video.cover}
        autoplay={active}
        loop
        controls={false}
        showFullscreenButton={false}
        playsinline
        objectFit="cover"
        onClick={togglePlay}
        style={{ width: '100%', height: '100%' }}
      />

      {!playing && (
        <View
          onClick={togglePlay}
          style={{
            position: 'absolute',
            top: '45%',
            left: '50%',
            width: 64,
            height: 64,
            marginLeft: -32,
            marginTop: -32,
            borderRadius: 32,
            backgroundColor: 'rgba(0,0,0,0.45)'
          }}
        >
          <Text
            style={{
              display: 'block',
              textAlign: 'center',
              lineHeight: '64px',
              color: '#fff',
              fontSize: 24
            }}
          >
            播
          </Text>
        </View>
      )}

      {/* 左下角作者与描述 */}
      <View
        style={{
          position: 'absolute',
          left: 16,
          bottom: 32,
          width: '72%',
          zIndex: 2
        }}
      >
        <View
          onClick={() => onAuthorClick?.(video)}
          style={{ display: 'flex', alignItems: 'center', marginBottom: 10 }}
        >
          <Image
            src={video.author.avatar}
            style={{ width: 40, height: 40, borderRadius: 20, backgroundColor: '#333' }}
          />
          <Text style={{ color: '#fff', fontSize: 15, fontWeight: 'bold', marginLeft: 8 }}>
            @{video.author.nickname}
          </Text>
          {video.author.followed ? (
            <Text style={{ color: '#aaa', fontSize: 11, marginLeft: 8 }}>已关注</Text>
          ) : null}
        </View>
        <Text
          onClick={() => onOpenDetail?.(video)}
          style={{ display: 'block', color: '#fff', fontSize: 14, lineHeight: '20px' }}
        >
          {video.description || video.title}
        </Text>
        <View style={{ display: 'flex', flexWrap: 'wrap', marginTop: 6 }}>
          {video.tags.slice(0, 3).map((tag) => (
            <Text key={tag} style={{ color: '#87cefa', fontSize: 12, marginRight: 8 }}>
              #{tag}
            </Text>
          ))}
        </View>
        <Text style={{ display: 'block', color: 'rgba(255,255,255,0.7)', fontSize: 11, marginTop: 6 }}>
          {video.location ? `${video.location} · ` : ''}{formatCount(video.likeCount)} 人喜欢
        </Text>
      </View>

      {showInteraction && (
        <InteractionBar
          video={video}
          onLike={(like) => onLike?.(video, like)}
          onCollect={(collect) => onCollect?.(video, collect)}
          onFollow={(follow) => onFollow?.(video, follow)}
          onComment={() => onComment?.(video)}
          onShare={() => onShare?.(video)}
        />
      )}
    </View>
  )
}
