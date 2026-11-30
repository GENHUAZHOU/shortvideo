<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref, watch, nextTick } from 'vue'
import * as echarts from 'echarts/core'
import { BarChart, LineChart, PieChart } from 'echarts/charts'
import {
  GridComponent,
  LegendComponent,
  TitleComponent,
  TooltipComponent,
  DatasetComponent
} from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import type { EChartsCoreOption } from 'echarts/core'

echarts.use([
  BarChart, LineChart, PieChart,
  GridComponent, LegendComponent, TitleComponent, TooltipComponent, DatasetComponent,
  CanvasRenderer
])

const props = withDefaults(defineProps<{
  title?: string
  option: EChartsCoreOption
  height?: string
}>(), { title: '', height: '300px' })

const chartEl = ref<HTMLDivElement | null>(null)
let chart: echarts.ECharts | null = null

function render() {
  if (!chartEl.value) return
  if (!chart) chart = echarts.init(chartEl.value)
  chart.setOption(props.option, true)
}

function resize() {
  chart?.resize()
}

onMounted(async () => {
  await nextTick()
  render()
  window.addEventListener('resize', resize)
})

watch(() => props.option, () => render(), { deep: true })

onBeforeUnmount(() => {
  window.removeEventListener('resize', resize)
  chart?.dispose()
  chart = null
})
</script>

<template>
  <div class="sv-card chart-panel">
    <div v-if="title" class="chart-title">{{ title }}</div>
    <div ref="chartEl" class="chart-body" :style="{ height }" />
  </div>
</template>

<style scoped>
.chart-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 12px;
}
.chart-body {
  width: 100%;
}
</style>
