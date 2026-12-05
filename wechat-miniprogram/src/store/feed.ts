import Taro from '@tarojs/taro'
import { create } from 'zustand'
import {
  DEFAULT_FEED_TABS,
  getFeed,
  getFeedTabs,
  type FeedTab,
  type FeedTabOption
} from '../api/video'
import { FEED_PAGE_SIZE } from '../utils/constants'
import type { VideoItem } from '../types/api'

interface FeedState {
  tabs: FeedTabOption[]
  tab: FeedTab
  list: VideoItem[]
  page: number
  hasMore: boolean
  loading: boolean
  currentIndex: number
  loadTabs: () => Promise<void>
  setTab: (tab: FeedTab) => void
  setCurrentIndex: (index: number) => void
  loadFeed: (reset?: boolean) => Promise<void>
  patchVideo: (id: string, patch: Partial<VideoItem>) => void
  prependVideo: (video: VideoItem) => void
  reset: () => void
}

export const useFeedStore = create<FeedState>((set, get) => ({
  tabs: DEFAULT_FEED_TABS,
  tab: 'recommend',
  list: [],
  page: 1,
  hasMore: true,
  loading: false,
  currentIndex: 0,

  /** 从服务端加载首页 Tab，并默认选中第一个分类（通常为「推荐」） */
  loadTabs: async () => {
    const tabs = await getFeedTabs()
    const defaultTab =
      tabs.find((item) => item.categoryId !== undefined)?.key ??
      tabs.find((item) => item.key === 'recommend')?.key ??
      tabs[0]?.key ??
      'recommend'
    set({ tabs, tab: defaultTab })
  },

  setTab: (tab) => {
    if (get().tab === tab) return
    set({ tab, list: [], page: 1, hasMore: true, currentIndex: 0 })
    get().loadFeed(true)
  },

  setCurrentIndex: (index) => set({ currentIndex: index }),

  loadFeed: async (reset = false) => {
    const state = get()
    if (state.loading || (!reset && !state.hasMore)) return
    set({ loading: true })
    try {
      const categoryId = state.tabs.find((item) => item.key === state.tab)?.categoryId
      const nextPage = reset ? 1 : state.page + 1
      const result = await getFeed(categoryId, nextPage, FEED_PAGE_SIZE)
      const list = reset ? result.list : [...state.list, ...result.list]
      set({
        list,
        page: result.page,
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

  reset: () =>
    set({
      list: [],
      page: 1,
      hasMore: true,
      currentIndex: 0,
      tabs: DEFAULT_FEED_TABS,
      tab: 'recommend'
    })
}))
