<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import type { EChartsCoreOption } from 'echarts/core'
import ChartPanel from '@/components/ChartPanel.vue'
import StatCard from '@/components/StatCard.vue'
import { statsApi } from '@/api/stats'
import type { OverviewStats, TrendPoint } from '@/types'

const days = ref(7)
const stats = ref<OverviewStats>({})
const trend = ref<TrendPoint[]>([])
const loading = ref(false)

const trendOption = computed<EChartsCoreOption>(() => ({
  tooltip: { trigger: 'axis' },
  legend: { data: ['新增视频'], top: 0 },
  grid: { left: 40, right: 20, top: 40, bottom: 30 },
  xAxis: {
    type: 'category',
    boundaryGap: false,
    data: trend.value.map((p) => p.date)
  },
  yAxis: { type: 'value', minInterval: 1 },
  series: [{
    name: '新增视频',
    type: 'line',
    smooth: true,
    symbolSize: 6,
    areaStyle: { opacity: 0.15 },
    data: trend.value.map((p) => p.count)
  }]
}))

const interactionOption = computed<EChartsCoreOption>(() => ({
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  grid: { left: 50, right: 20, top: 30, bottom: 30 },
  xAxis: { type: 'category', data: ['播放', '点赞', '收藏', '评论'] },
  yAxis: { type: 'value' },
  series: [{
    name: '累计',
    type: 'bar',
    barWidth: 40,
    data: [
      stats.value.total_views || 0,
      stats.value.total_likes || 0,
      stats.value.total_favorites || 0,
      stats.value.total_comments || 0
    ],
    itemStyle: { color: '#409eff', borderRadius: [4, 4, 0, 0] }
  }]
}))

async function load() {
  loading.value = true
  try {
    const [s, t] = await Promise.all([
      statsApi.creatorOverview(),
      statsApi.creatorTrend(days.value)
    ])
    stats.value = s
    trend.value = t
  } finally {
    loading.value = false
  }
}

watch(days, () => load().catch(() => {}))
onMounted(() => load().catch(() => {}))
</script>

<template>
  <div class="sv-page" v-loading="loading">
    <div class="sv-page-header">
      <h2>数据分析</h2>
      <el-radio-group v-model="days">
        <el-radio-button :value="7">近 7 天</el-radio-button>
        <el-radio-button :value="14">近 14 天</el-radio-button>
        <el-radio-button :value="30">近 30 天</el-radio-button>
      </el-radio-group>
    </div>

    <div class="stat-grid">
      <StatCard label="总播放" :value="stats.total_views || 0" icon="W" color="#409eff" />
      <StatCard label="总点赞" :value="stats.total_likes || 0" icon="L" color="#f56c6c" />
      <StatCard label="总收藏" :value="stats.total_favorites || 0" icon="F" color="#e6a23c" />
      <StatCard label="总评论" :value="stats.total_comments || 0" icon="C" color="#67c23a" />
    </div>

    <div class="chart-grid">
      <ChartPanel title="发布趋势" :option="trendOption" height="320px" />
      <ChartPanel title="互动数据概览" :option="interactionOption" height="320px" />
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
.chart-grid {
  display: grid;
  grid-template-columns: 3fr 2fr;
  gap: 16px;
}
@media (max-width: 1100px) { .chart-grid { grid-template-columns: 1fr; } }
</style>
