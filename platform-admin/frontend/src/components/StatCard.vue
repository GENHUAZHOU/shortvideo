<script setup lang="ts">
import { computed } from 'vue'

const props = withDefaults(defineProps<{
  label: string
  value: number | string
  icon?: string
  trend?: number
  color?: string
  suffix?: string
}>(), {
  icon: '',
  trend: 0,
  color: '#409eff',
  suffix: ''
})

const trendText = computed(() => {
  if (!props.trend) return ''
  return `${props.trend > 0 ? '+' : ''}${props.trend}%`
})
</script>

<template>
  <div class="stat-card">
    <div class="stat-icon" :style="{ background: color + '18', color }">
      {{ icon || label.slice(0, 1) }}
    </div>
    <div class="stat-body">
      <div class="stat-label">{{ label }}</div>
      <div class="stat-value">
        {{ value }}<span class="stat-suffix">{{ suffix }}</span>
      </div>
      <div v-if="trendText" class="stat-trend" :class="trend > 0 ? 'up' : 'down'">
        {{ trendText }} <span class="sv-muted">较昨日</span>
      </div>
    </div>
  </div>
</template>

<style scoped>
.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  background: #fff;
  border-radius: 10px;
  padding: 20px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
}
.stat-icon {
  width: 52px;
  height: 52px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  font-weight: 700;
  flex-shrink: 0;
}
.stat-body {
  min-width: 0;
}
.stat-label {
  color: var(--sv-text-secondary);
  font-size: 13px;
}
.stat-value {
  font-size: 26px;
  font-weight: 700;
  line-height: 1.4;
}
.stat-suffix {
  font-size: 13px;
  margin-left: 2px;
  color: var(--sv-text-secondary);
}
.stat-trend {
  font-size: 12px;
}
.stat-trend.up { color: var(--sv-success); }
.stat-trend.down { color: var(--sv-danger); }
</style>
