import { useState } from 'react'
import Taro from '@tarojs/taro'
import { Input, Text, Video, View } from '@tarojs/components'
import { publishVideo, uploadVideo } from '../../api/video'
import { useAuth } from '../../hooks/useAuth'
import { MAX_VIDEO_DURATION } from '../../utils/constants'
import { formatDuration } from '../../utils/format'
import './index.scss'

interface LocalMedia {
  path: string
  duration: number
  size: number
}

/** 发布页：选择视频 -> 上传 -> 填写描述与话题 -> 发布 */
export default function PublishPage() {
  const { ensureLogin } = useAuth()
  const [media, setMedia] = useState<LocalMedia | null>(null)
  const [description, setDescription] = useState('')
  const [tagsText, setTagsText] = useState('')
  const [progress, setProgress] = useState(0)
  const [publishing, setPublishing] = useState(false)

  const chooseVideo = () => {
    Taro.chooseMedia({
      count: 1,
      mediaType: ['video'],
      sourceType: ['album', 'camera'],
      maxDuration: MAX_VIDEO_DURATION,
      camera: 'back',
      success: (res) => {
        const file = res.tempFiles[0]
        if (!file) return
        setMedia({
          path: file.tempFilePath,
          duration: file.duration || 0,
          size: file.size || 0
        })
        setProgress(0)
      },
      fail: (error) => console.warn('[publish] 取消选择', error)
    })
  }

  const handlePublish = async () => {
    if (!media) {
      Taro.showToast({ title: '请先选择视频', icon: 'none' })
      return
    }
    if (!description.trim()) {
      Taro.showToast({ title: '请填写视频描述', icon: 'none' })
      return
    }
    if (!ensureLogin()) return
    if (publishing) return

    setPublishing(true)
    try {
      // 1. 上传本地视频，拿到后端可播放 URL
      const videoUrl = await uploadVideo(media.path, setProgress)
      // 2. 提交元数据（封面由后端截帧生成）
      const tags = tagsText
        .split(/[,，\s#]+/)
        .map((tag) => tag.trim())
        .filter(Boolean)
        .slice(0, 5)
      await publishVideo({
        videoUrl,
        cover: '',
        description: description.trim(),
        tags
      })
      Taro.showToast({ title: '发布成功', icon: 'success' })
      setMedia(null)
      setDescription('')
      setTagsText('')
      setTimeout(() => Taro.switchTab({ url: '/pages/profile/index' }), 800)
    } catch (error) {
      console.error('[publish] 发布失败', error)
      Taro.showToast({ title: '发布失败，请重试', icon: 'none' })
    } finally {
      setPublishing(false)
    }
  }

  return (
    <View className="publish-page">
      {media ? (
        <View className="preview-block">
          <Video
            id="publish-preview"
            src={media.path}
            poster=""
            controls
            className="preview-video"
          />
          <Text className="video-info">
            时长 {formatDuration(media.duration)} · {(media.size / 1024 / 1024).toFixed(1)} MB
          </Text>
          <Text className="reselect" onClick={chooseVideo}>
            重新选择
          </Text>
          {publishing ? (
            <View className="progress-track">
              <View className="progress-bar" style={{ width: `${progress}%` }} />
              <Text className="progress-text">上传中 {progress}%</Text>
            </View>
          ) : null}
        </View>
      ) : (
        <View className="uploader" onClick={chooseVideo}>
          <View className="uploader-plus">
            <Text className="plus-icon">+</Text>
          </View>
          <Text className="uploader-title">选择要发布的视频</Text>
          <Text className="uploader-desc">支持相册或拍摄，最长 {MAX_VIDEO_DURATION} 秒</Text>
        </View>
      )}

      <View className="form-block">
        <Text className="form-label">视频描述</Text>
        <Input
          className="form-input"
          value={description}
          onInput={(e) => setDescription(e.detail.value)}
          placeholder="说说这个视频的看点..."
          placeholderStyle="color:#666"
          maxlength={200}
        />
        <Text className="form-label">话题标签</Text>
        <Input
          className="form-input"
          value={tagsText}
          onInput={(e) => setTagsText(e.detail.value)}
          placeholder="用空格分隔，如：生活 旅行"
          placeholderStyle="color:#666"
        />
      </View>

      <View
        className={`publish-btn ${publishing || !media || !description.trim() ? 'is-disabled' : ''}`}
        onClick={handlePublish}
      >
        <Text className="publish-btn-text">{publishing ? `上传中 ${progress}%` : '发布视频'}</Text>
      </View>

      <Text className="publish-tip">发布即表示同意平台内容规范，内容将经过安全审核</Text>
    </View>
  )
}
