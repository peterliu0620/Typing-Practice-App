<template>
  <div>
    <h1 class="page-title">📈 练习历史</h1>
    <p class="page-desc">回顾每一次练习的成绩，见证速度与正确率的成长曲线。</p>

    <div class="tabs">
      <div class="tab" :class="{ active: type === '' }" @click="switchType('')">全部</div>
      <div class="tab" :class="{ active: type === 'code' }" @click="switchType('code')">☕🐍 代码练习</div>
      <div class="tab" :class="{ active: type === 'word' }" @click="switchType('word')">📖 词汇练习</div>
      <div class="tab" :class="{ active: type === 'chinese' }" @click="switchType('chinese')">📜 中文练习</div>
      <div class="tab" :class="{ active: type === 'chinese_char' }" @click="switchType('chinese_char')">🔤 常用字</div>
    </div>

    <div class="card" style="margin-bottom:16px">
      <div ref="chartEl" style="height:280px"></div>
    </div>

    <div class="card">
      <div v-if="loading" class="loading">加载中…</div>
      <div v-else-if="list.length === 0" class="empty">还没有练习记录，快去练第一组吧！</div>
      <table v-else class="table">
        <thead>
          <tr>
            <th>时间</th>
            <th>类型</th>
            <th>内容</th>
            <th>{{ isCpmFilter ? 'CPM' : 'WPM' }}</th>
            <th>正确率</th>
            <th>用时</th>
            <th>等级</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="r in list" :key="r.id">
            <td>{{ formatTime(r.createdAt) }}</td>
            <td>
              <span class="tag">{{ typeName(r.type) }}</span>
            </td>
            <td style="max-width:260px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap">
              {{ r.title }}
            </td>
            <td style="font-weight:600">{{ CPM_TYPES.includes(r.type) ? r.cpm : r.wpm }}</td>
            <td>{{ r.accuracy }}%</td>
            <td>{{ r.durationSec }}s</td>
            <td>
              <span class="result-grade" :class="r.grade" style="font-size:18px">{{ r.grade }}</span>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup>
import { onMounted, onBeforeUnmount, ref, watch, nextTick, computed } from 'vue'
import { api } from '../api'
import * as echarts from 'echarts'

const type = ref('')
const loading = ref(true)
const list = ref([])
const chartEl = ref(null)
let chart = null

const GRADE_COLORS = { S: '#f5a623', A: '#22a06b', B: '#4f6ef7', C: '#8b5cf6', D: '#94a3b8' }

// 中文文章与常用字按 CPM（字/分）计分，其余按 WPM
const CPM_TYPES = ['chinese', 'chinese_char']
const isCpmFilter = computed(() => CPM_TYPES.includes(type.value))

const TYPE_NAMES = { code: '代码', word: '词汇', chinese: '中文', chinese_char: '常用字' }
function typeName(t) {
  return TYPE_NAMES[t] || t
}

function formatTime(iso) {
  if (!iso) return ''
  const d = new Date(iso)
  const pad = (n) => String(n).padStart(2, '0')
  return `${d.getMonth() + 1}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
}

async function loadList() {
  loading.value = true
  const res = await api.records(type.value, 0, 30)
  if (res.ok) list.value = res.data.list || []
  loading.value = false
}

async function loadChart() {
  const res = await api.recordsChart(type.value || 'code')
  if (!res.ok) return
  const data = res.data
  if (!chart) {
    chart = echarts.init(chartEl.value)
  }
  chart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: [isCpmFilter.value ? 'CPM' : 'WPM', '正确率'], top: 0 },
    grid: { left: 40, right: 40, top: 36, bottom: 28 },
    xAxis: { type: 'category', data: data.labels || [], axisLabel: { fontSize: 11 } },
    yAxis: [
      { type: 'value', name: isCpmFilter.value ? 'CPM' : 'WPM', minInterval: 10 },
      { type: 'value', name: '%', min: 0, max: 100 }
    ],
    series: [
      {
        name: isCpmFilter.value ? 'CPM' : 'WPM',
        type: 'line',
        smooth: true,
        data: (isCpmFilter.value ? data.cpm : data.wpm) || [],
        itemStyle: { color: '#4f6ef7' },
        areaStyle: { color: 'rgba(79,110,247,0.08)' },
        lineStyle: { width: 2.5 }
      },
      {
        name: '正确率',
        type: 'line',
        smooth: true,
        yAxisIndex: 1,
        data: data.accuracy || [],
        itemStyle: { color: '#22a06b' },
        lineStyle: { width: 2 }
      }
    ]
  }, true)
}

function switchType(t) {
  type.value = t
  loadList()
  loadChart()
}

watch(type, () => {
  loadList()
  loadChart()
})

onMounted(async () => {
  await loadList()
  await nextTick()
  await loadChart()
  window.addEventListener('resize', () => chart && chart.resize())
})

onBeforeUnmount(() => {
  if (chart) chart.dispose()
})
</script>
