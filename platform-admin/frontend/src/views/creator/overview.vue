<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import type { EChartsCoreOption } from 'echarts/core'
import StatCard from '@/components/StatCard.vue'
import ChartPanel from '@/components/ChartPanel.vue'
import { statsApi } from '@/api/stats'
import { videoApi } from '@/api/video'
import { VIDEO_STATUS, type OverviewStats, type TrendPoint, type Video } from '@/types'

const router = useRouter()
const stats = ref<OverviewStats>({})
const trend = ref<TrendPoint[]>([])
const recent = ref<Video[]>([])

const trendOption = computed<EChartsCoreOption>(() => ({
  tooltip: { trigger: 'axis' },
  grid: { left: 40, right: 20, top: 20, bottom: 30 },
  xAxis: { type: 'category', data: trend.value.map((p) => p.date), boundaryGap: false },
  yAxis: { type: 'value', minInterval: 1 },
  series: [{
    type: 'line', smooth: true, areaStyle: { opacity: 0.2 },
    data: trend.value.map((p) => p.count), itemStyle: { color: '#409eff' }
  }]
}))

async function load() {
  const [s, t, videos] = await Promise.all([
    statsApi.creatorOverview(),
    statsApi.creatorTrend(7),
    videoApi.creatorPage({ current: 1, size: 5 })
  ])
  stats.value = s
  trend.value = t
  recent.value = videos.records
}

onMounted(() => load().catch(() => {}))
</script>

<template>
  <div class="sv-page">
    <div class="sv-page-header">
      <h2>创作概览</h2>
      <el-button type="primary" @click="router.push('/creator/publish')">发布新视频</el-button>
    </div>

    <div class="stat-grid">
      <StatCard label="我的视频" :value="stats.video_count || 0" icon="V" color="#409eff" />
      <StatCard label="累计播放" :value="stats.total_views || 0" icon="W" color="#67c23a" suffix="次" />
      <StatCard label="获赞" :value="stats.total_likes || 0" icon="L" color="#f56c6c" />
      <StatCard label="收藏" :value="stats.total_favorites || 0" icon="F" color="#e6a23c" />
      <StatCard label="粉丝" :value="stats.follower_count || 0" icon="U" color="#9b59b6" />
    </div>

    <div class="overview-grid">
      <ChartPanel title="近 7 天发布趋势" :option="trendOption" height="300px" />
      <div class="sv-card">
        <div class="card-title">
          <span>最近发布</span>
          <el-button link type="primary" @click="router.push('/creator/my-videos')">查看全部</el-button>
        </div>
        <el-table :data="recent" size="small" stripe>
          <el-table-column prop="title" label="标题" min-width="140" show-overflow-tooltip />
          <el-table-column label="状态" width="90">
            <template #default="{ row }">
              <el-tag size="small">{{ VIDEO_STATUS[row.status]?.label || '未知' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="viewCount" label="播放" width="80" />
          <el-table-column prop="createdAt" label="时间" min-width="150" />
        </el-table>
      </div>
    </div>
  </div>
</template>

<style scoped>
.stat-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(170px, 1fr));
  gap: 14px;
  margin-bottom: 16px;
}
.overview-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}
.card-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 12px;
}
@media (max-width: 1100px) {
  .overview-grid { grid-template-columns: 1fr; }
}
</style>
