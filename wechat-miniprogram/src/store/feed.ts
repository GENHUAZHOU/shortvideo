import Taro from '@tarojs/taro'
import { create } from 'zustand'
import { getFeed, type FeedTab } from '../api/video'
import { FEED_PAGE_SIZE } from '../utils/constants'
import type { VideoItem } from '../types/api'

interface FeedState {
  tab: FeedTab
  list: VideoItem[]
  cursor: string
  hasMore: boolean
  loading: boolean
  currentIndex: number
  setTab: (tab: FeedTab) => void
  setCurrentIndex: (index: number) => void
  loadFeed: (reset?: boolean) => Promise<void>
  patchVideo: (id: string, patch: Partial<VideoItem>) => void
  prependVideo: (video: VideoItem) => void
  reset: () => void
}

export const useFeedStore = create<FeedState>((set, get) => ({
  tab: 'recommend',
  list: [],
  cursor: '',
  hasMore: true,
  loading: false,
  currentIndex: 0,

  setTab: (tab) => {
    if (get().tab === tab) return
    set({ tab, list: [], cursor: '', hasMore: true, currentIndex: 0 })
    get().loadFeed(true)
  },

  setCurrentIndex: (index) => set({ currentIndex: index }),

  loadFeed: async (reset = false) => {
    const state = get()
    if (state.loading || (!reset && !state.hasMore)) return
    set({ loading: true })
    try {
      const result = await getFeed(state.tab, reset ? '' : state.cursor, FEED_PAGE_SIZE)
      const list = reset ? result.list : [...state.list, ...result.list]
      set({
        list,
        cursor: result.cursor,
        hasMore: result.hasMore,
        loading: false
      })
    } catch (error) {
      set({ loading: false })
      Taro.showToast({ title: '加载失败，请重试', icon: 'none' })
      console.error('[feed] 加载失败', error)
    }
  },

  patchVideo: (id, patch) =>
    set({ list: get().list.map((item) => (item.id === id ? { ...item, ...patch } : item)) }),

  prependVideo: (video) => set({ list: [video, ...get().list] }),

  reset: () => set({ list: [], cursor: '', hasMore: true, currentIndex: 0, tab: 'recommend' })
}))
