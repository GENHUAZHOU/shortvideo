import { useEffect, useState } from 'react'
import { Image, Input, ScrollView, Text, View } from '@tarojs/components'
import EmptyState from '../../components/EmptyState'
import { getHotKeywords, searchVideos } from '../../api/video'
import { formatCount } from '../../utils/format'
import { navigateTo } from '../../utils/auth'
import type { VideoItem } from '../../types/api'
import './index.scss'

/** 发现页：搜索框 + 热搜词 + 搜索结果 */
export default function DiscoverPage() {
  const [keyword, setKeyword] = useState('')
  const [hotWords, setHotWords] = useState<string[]>([])
  const [results, setResults] = useState<VideoItem[]>([])
  const [searched, setSearched] = useState(false)
  const [loading, setLoading] = useState(false)

  useEffect(() => {
    getHotKeywords()
      .then(setHotWords)
      .catch((error) => console.error('[discover] 热搜加载失败', error))
  }, [])

  const handleSearch = async (word?: string) => {
    const target = (word ?? keyword).trim()
    if (!target || loading) return
    setKeyword(target)
    setLoading(true)
    setSearched(true)
    try {
      const result = await searchVideos(target)
      setResults(result.list)
    } catch (error) {
      setResults([])
      console.error('[discover] 搜索失败', error)
    } finally {
      setLoading(false)
    }
  }

  return (
    <ScrollView scrollY className="discover-page">
      <View className="search-bar">
        <Input
          className="search-input"
          value={keyword}
          onInput={(e) => setKeyword(e.detail.value)}
          onConfirm={() => handleSearch()}
          placeholder="搜索视频、用户或话题"
          placeholderStyle="color:#777"
          confirmType="search"
        />
        <Text className="search-btn" onClick={() => handleSearch()}>
          搜索
        </Text>
      </View>

      {!searched ? (
        <View className="discover-section">
          <Text className="section-title">大家都在搜</Text>
          <View className="hot-grid">
            {hotWords.map((word, index) => (
              <View key={word} className="hot-item" onClick={() => handleSearch(word)}>
                <Text className={`hot-rank ${index < 3 ? 'is-top' : ''}`}>{index + 1}</Text>
                <Text className="hot-word">{word}</Text>
              </View>
            ))}
          </View>
        </View>
      ) : (
        <View className="discover-section">
          <Text className="section-title">"{keyword}" 的搜索结果</Text>
          {results.length === 0 && !loading ? (
            <EmptyState
              icon="搜"
              title="没有找到相关内容"
              description="换个关键词试试"
              actionText="查看热搜"
              onAction={() => setSearched(false)}
            />
          ) : (
            <View className="result-grid">
              {results.map((video) => (
                <View
                  key={video.id}
                  className="result-item"
                  onClick={() => navigateTo(`/pages/video-detail/index?id=${video.id}`)}
                >
                  <Image src={video.cover} className="result-cover" mode="aspectFill" />
                  <Text className="result-title">{video.description || video.title}</Text>
                  <View className="result-meta">
                    <Text className="result-author">@{video.author.nickname}</Text>
                    <Text className="result-count">{formatCount(video.likeCount)}</Text>
                  </View>
                </View>
              ))}
            </View>
          )}
        </View>
      )}
    </ScrollView>
  )
}
