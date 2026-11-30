import { Image, Text, View } from '@tarojs/components'
import type { VideoItem } from '../types/api'
import { formatCount } from '../utils/format'

interface InteractionBarProps {
  video: VideoItem
  onLike: (like: boolean) => void
  onCollect: (collect: boolean) => void
  onFollow: (follow: boolean) => void
  onComment: () => void
  onShare: () => void
}

const itemStyle = {
  display: 'flex',
  flexDirection: 'column' as const,
  alignItems: 'center',
  marginBottom: 20
}
const iconStyle = { fontSize: 26, color: '#fff', lineHeight: '30px' }
const countStyle = { fontSize: 11, color: '#fff', marginTop: 2 }

/** 视频右侧互动栏：头像关注、点赞、评论、收藏、分享 */
export default function InteractionBar({
  video,
  onLike,
  onCollect,
  onFollow,
  onComment,
  onShare
}: InteractionBarProps) {
  return (
    <View
      style={{
        position: 'absolute',
        right: 12,
        bottom: 40,
        zIndex: 3,
        display: 'flex',
        flexDirection: 'column',
        alignItems: 'center'
      }}
    >
      {/* 头像与关注 */}
      <View style={itemStyle}>
        <Image
          src={video.author.avatar}
          style={{ width: 48, height: 48, borderRadius: 24, border: '2px solid #fff' }}
        />
        <View
          onClick={() => onFollow(!video.author.followed)}
          style={{
            marginTop: -10,
            width: 22,
            height: 22,
            borderRadius: 11,
            backgroundColor: video.author.followed ? '#888' : '#fe2c55',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center'
          }}
        >
          <Text style={{ color: '#fff', fontSize: 16, lineHeight: '20px' }}>
            {video.author.followed ? '-' : '+'}
          </Text>
        </View>
      </View>

      {/* 点赞 */}
      <View style={itemStyle} onClick={() => onLike(!video.liked)}>
        <Text style={{ ...iconStyle, color: video.liked ? '#fe2c55' : '#fff' }}>赞</Text>
        <Text style={countStyle}>{formatCount(video.likeCount)}</Text>
      </View>

      {/* 评论 */}
      <View style={itemStyle} onClick={onComment}>
        <Text style={iconStyle}>评</Text>
        <Text style={countStyle}>{formatCount(video.commentCount)}</Text>
      </View>

      {/* 收藏 */}
      <View style={itemStyle} onClick={() => onCollect(!video.collected)}>
        <Text style={{ ...iconStyle, color: video.collected ? '#ffd54f' : '#fff' }}>藏</Text>
        <Text style={countStyle}>{formatCount(video.collectCount)}</Text>
      </View>

      {/* 分享 */}
      <View style={itemStyle} onClick={onShare}>
        <Text style={iconStyle}>享</Text>
        <Text style={countStyle}>{formatCount(video.shareCount)}</Text>
      </View>
    </View>
  )
}
