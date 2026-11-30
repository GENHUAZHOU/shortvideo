import { useCallback } from 'react'
import Taro from '@tarojs/taro'
import { reportShare } from '../api/interaction'
import { createLocalId } from '../utils/format'

export interface ShareData {
  id: string
  title: string
  cover?: string
  authorName?: string
}

/** 视频分享：同时生成 onShareAppMessage / onShareTimeline 所需配置 */
export function useShare(video?: ShareData) {
  const onShareAppMessage = useCallback(() => {
    if (video) reportShare(video.id)
    const shareId = video?.id || createLocalId()
    return {
      title: video?.title || '发现一个有意思的短视频',
      path: `/pages/video-detail/index?id=${shareId}`,
      imageUrl: video?.cover || ''
    }
  }, [video])

  const onShareTimeline = useCallback(() => {
    if (video) reportShare(video.id)
    return {
      title: `${video?.authorName || '我'}的视频：${video?.title || '短视频'}`,
      query: `id=${video?.id || createLocalId()}`,
      imageUrl: video?.cover || ''
    }
  }, [video])

  /** H5 环境使用 navigator.share 原生分享 */
  const shareWeb = useCallback(async () => {
    if (process.env.TARO_ENV !== 'h5') return
    const data = {
      title: video?.title || '短视频',
      text: video?.authorName,
      url: window.location.href
    }
    if (navigator.share) {
      await navigator.share(data).catch(() => undefined)
    } else {
      Taro.showToast({ title: '当前环境不支持分享', icon: 'none' })
    }
  }, [video])

  return { onShareAppMessage, onShareTimeline, shareWeb }
}

export default useShare
