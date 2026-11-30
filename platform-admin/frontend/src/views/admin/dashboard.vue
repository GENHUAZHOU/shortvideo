<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import type { EChartsCoreOption } from 'echarts/core'
import StatCard from '@/components/StatCard.vue'
import ChartPanel from '@/components/ChartPanel.vue'
import { statsApi } from '@/api/stats'
import type { OverviewStats, TrendPoint } from '@/types'

const overview = ref<OverviewStats>({})
const trend = ref<TrendPoint[]>([])
const categories = ref<Array<{ name: string; value: number }>>([])
const topVideos = ref<Array<{ id: number; title: string; view_count: number; like_count: number; creator: string }>>([])

const trendOption = computed<EChartsCoreOption>(() => ({
  tooltip: { trigger: 'axis' },
  grid: { left: 40, right: 20, top: 30, bottom: 30 },
  xAxis: { type: 'category', data: trend.value.map((p) => p.date), boundaryGap: false },
  yAxis: { type: 'value', minInterval: 1 },
  series: [{
    name: '新增视频',
    type: 'line',
    smooth: true,
    areaStyle: { opacity: 0.15 },
    data: trend.value.map((p) => p.count),
    itemStyle: { color: '#409eff' }
  }]
}))

const categoryOption = computed<EChartsCoreOption>(() => ({
  tooltip: { trigger: 'item' },
  legend: { bottom: 0 },
  series: [{
    type: 'pie',
    radius: ['45%', '70%'],
    avoidLabelOverlap: true,
    data: categories.value
  }]
}))

const topOption = computed<EChartsCoreOption>(() => ({
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  grid: { left: 100, right: 30, top: 20, bottom: 20 },
  xAxis: { type: 'value' },
  yAxis: {
    type: 'category',
    data: topVideos.value.map((v) => v.title).reverse(),
    axisLabel: { width: 90, overflow: 'truncate' }
  },
  series: [{
    name: '播放量',
    type: 'bar',
    data: topVideos.value.map((v) => v.view_count).reverse(),
    itemStyle: { color: '#67c23a' },
    barMaxWidth: 18
  }]
}))

async function load() {
  const [o, t, c, top] = await Promise.all([
    statsApi.adminOverview(),
    statsApi.adminTrend(7),
    statsApi.categoryDistribution(),
    statsApi.topVideos(8)
  ])
  overview.value = o
  trend.value = t
  categories.value = c
  topVideos.value = top
}

onMounted(() => {
  load().catch(() => {})
})
</script>

<template>
  <div class="sv-page">
    <div class="sv-page-header">
      <h2>数据看板</h2>
      <el-tag type="info">实时聚合 · 最近 7 天</el-tag>
    </div>

    <div class="stat-grid">
      <StatCard label="平台用户" :value="overview.user_count || 0" icon="U" color="#409eff" :trend="12" />
      <StatCard label="视频总数" :value="overview.video_count || 0" icon="V" color="#67c23a" :trend="8" />
      <StatCard label="已发布" :value="overview.published_count || 0" icon="P" color="#909399" />
      <StatCard label="待审核" :value="overview.pending_count || 0" icon="A" color="#e6a23c" />
      <StatCard label="累计播放" :value="overview.total_views || 0" icon="W" color="#f56c6c" suffix="次" />
      <StatCard label="今日新增视频" :value="overview.today_videos || 0" icon="N" color="#9b59b6" />
    </div>

    <div class="chart-grid">
      <ChartPanel title="视频发布趋势" :option="trendOption" height="300px" />
      <ChartPanel title="分类分布" :option="categoryOption" height="300px" />
    </div>

    <ChartPanel title="热门视频 Top8" :option="topOption" height="320px" />
  </div>
</template>

<style scoped>
.stat-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 14px;
  margin-bottom: 16px;
}
.chart-grid {
  display: grid;
  grid-template-columns: 3fr 2fr;
  gap: 16px;
  margin-bottom: 16px;
}
@media (max-width: 1100px) {
  .chart-grid { grid-template-columns: 1fr; }
}
</style>
