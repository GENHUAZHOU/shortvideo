import { useCallback, useEffect, useState } from 'react'
import Taro from '@tarojs/taro'
import { Image, Input, ScrollView, Text, View } from '@tarojs/components'
import { getComments, likeComment, postComment } from '../api/comment'
import type { CommentItem } from '../types/api'
import { formatCount, formatRelativeTime } from '../utils/format'
import EmptyState from './EmptyState'

interface CommentSheetProps {
  visible: boolean
  videoId: string
  onClose: () => void
  onCommentSuccess?: () => void
}

/** 底部评论抽屉：列表 + 点赞 + 发表评论 */
export default function CommentSheet({
  visible,
  videoId,
  onClose,
  onCommentSuccess
}: CommentSheetProps) {
  const [list, setList] = useState<CommentItem[]>([])
  const [cursor, setCursor] = useState('')
  const [hasMore, setHasMore] = useState(true)
  const [content, setContent] = useState('')
  const [replyTo, setReplyTo] = useState<string | undefined>()
  const [sending, setSending] = useState(false)

  const load = useCallback(
    async (reset = true) => {
      if (!videoId) return
      try {
        const result = await getComments(videoId, reset ? '' : cursor)
        setList(reset ? result.list : [...list, ...result.list])
        setCursor(result.cursor)
        setHasMore(result.hasMore)
      } catch (error) {
        console.error('[CommentSheet] 加载失败', error)
      }
    },
    [videoId, cursor, list]
  )

  useEffect(() => {
    if (visible) load(true)
  }, [visible, videoId]) // eslint-disable-line react-hooks/exhaustive-deps

  const handleLike = async (item: CommentItem) => {
    const liked = !item.liked
    setList((prev) =>
      prev.map((c) =>
        c.id === item.id ? { ...c, liked, likeCount: c.likeCount + (liked ? 1 : -1) } : c
      )
    )
    try {
      await likeComment(item.id, liked)
    } catch (error) {
      console.error('[CommentSheet] 点赞失败', error)
    }
  }

  const handleSend = async () => {
    const text = content.trim()
    if (!text || sending) return
    setSending(true)
    try {
      const created = await postComment(videoId, text, replyTo)
      setList((prev) => [created, ...prev])
      setContent('')
      setReplyTo(undefined)
      onCommentSuccess?.()
      Taro.showToast({ title: '评论成功', icon: 'success' })
    } catch (error) {
      console.error('[CommentSheet] 发表失败', error)
    } finally {
      setSending(false)
    }
  }

  if (!visible) return null

  return (
    <View
      style={{
        position: 'fixed',
        top: 0,
        left: 0,
        right: 0,
        bottom: 0,
        zIndex: 100,
        backgroundColor: 'rgba(0,0,0,0.5)'
      }}
      onClick={onClose}
    >
      <View
        style={{
          position: 'absolute',
          left: 0,
          right: 0,
          bottom: 0,
          height: '65%',
          backgroundColor: '#1c1c22',
          borderRadius: '16px 16px 0 0',
          display: 'flex',
          flexDirection: 'column'
        }}
        onClick={(e) => e.stopPropagation()}
      >
        <View
          style={{
            height: 48,
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            borderBottom: '1px solid rgba(255,255,255,0.08)'
          }}
        >
          <Text style={{ color: '#fff', fontSize: 15 }}>
            {list.length} 条评论
          </Text>
          <Text
            onClick={onClose}
            style={{ position: 'absolute', right: 16, color: '#aaa', fontSize: 20 }}
          >
            x
          </Text>
        </View>

        <ScrollView
          scrollY
          style={{ flex: 1, minHeight: 0 }}
          onScrollToLower={() => hasMore && load(false)}
          lowerThreshold={100}
        >
          {list.length === 0 ? (
            <EmptyState title="还没有评论" description="快来抢沙发吧" />
          ) : (
            list.map((item) => (
              <View
                key={item.id}
                style={{
                  display: 'flex',
                  padding: '12px 16px',
                  borderBottom: '1px solid rgba(255,255,255,0.05)'
                }}
              >
                <Image
                  src={item.user.avatar}
                  style={{ width: 36, height: 36, borderRadius: 18, backgroundColor: '#333' }}
                />
                <View style={{ flex: 1, marginLeft: 10 }}>
                  <Text style={{ color: '#aaa', fontSize: 12 }}>{item.user.nickname}</Text>
                  <Text style={{ display: 'block', color: '#fff', fontSize: 14, marginTop: 4 }}>
                    {item.replyTo ? `回复 ${item.replyTo}：` : ''}{item.content}
                  </Text>
                  <Text style={{ color: '#777', fontSize: 11, marginTop: 4 }}>
                    {formatRelativeTime(item.createdAt)}
                  </Text>
                </View>
                <View
                  onClick={() => handleLike(item)}
                  style={{ display: 'flex', flexDirection: 'column', alignItems: 'center' }}
                >
                  <Text style={{ color: item.liked ? '#fe2c55' : '#888', fontSize: 16 }}>赞</Text>
                  <Text style={{ color: '#888', fontSize: 10 }}>{formatCount(item.likeCount)}</Text>
                </View>
              </View>
            ))
          )}
        </ScrollView>

        <View
          style={{
            display: 'flex',
            alignItems: 'center',
            padding: '10px 12px',
            borderTop: '1px solid rgba(255,255,255,0.08)'
          }}
        >
          {replyTo ? (
            <Text
              onClick={() => setReplyTo(undefined)}
              style={{ color: '#fe2c55', fontSize: 12, marginRight: 8 }}
            >
              取消回复
            </Text>
          ) : null}
          <Input
            value={content}
            onInput={(e) => setContent(e.detail.value)}
            onConfirm={handleSend}
            placeholder={replyTo ? `回复 ${replyTo}` : '说点什么...'}
            placeholderStyle="color:#666"
            confirmType="send"
            style={{
              flex: 1,
              height: 36,
              padding: '0 12px',
              borderRadius: 18,
              backgroundColor: '#2c2c34',
              color: '#fff',
              fontSize: 13
            }}
          />
          <Text
            onClick={handleSend}
            style={{
              marginLeft: 10,
              color: sending || !content.trim() ? '#666' : '#fe2c55',
              fontSize: 15
            }}
          >
            发送
          </Text>
        </View>
      </View>
    </View>
  )
}
